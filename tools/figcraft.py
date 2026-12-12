"""Minimal reader/editor/renderer for the FigCraft (KopiAI) design document.

The .figcraft container is a ZIP with:
    document.json         node tree, ids as string keys
    thumbnail.png         page-1 preview
    versions/<id>.json    autosave snapshot
    versions/index.json   version metadata

Node schema (as observed):
    frame     {id,name,type,parent,transform:[a,b,c,d,x,y],width,height,fills,strokes,corners,clip,children,layout}
    text      {id,name,type,characters,style:{font_family,font_style,font_size,...},fills,...}
    rectangle {id,name,type,width,height,fills,corners}
    ellipse   {id,...}
    vector    {id,...,network:{vertices:[{x,y}],segments:[...]}}
"""
from __future__ import annotations

import json
import os
import shutil
import zipfile
from dataclasses import dataclass

from PIL import Image, ImageDraw, ImageFont

FONT_FILES = {
    "Regular": r"C:\Windows\Fonts\segoeui.ttf",
    "Medium": r"C:\Windows\Fonts\segoeui.ttf",
    "SemiBold": r"C:\Windows\Fonts\seguisb.ttf",
    "Bold": r"C:\Windows\Fonts\segoeuib.ttf",
}
_FONT_CACHE: dict[tuple, ImageFont.FreeTypeFont] = {}


def font_for(style: str, size: float) -> ImageFont.FreeTypeFont:
    key = (style, round(size, 1))
    if key not in _FONT_CACHE:
        _FONT_CACHE[key] = ImageFont.truetype(FONT_FILES.get(style, FONT_FILES["Regular"]), max(1, int(round(size))))
    return _FONT_CACHE[key]


def solid(color: dict | None) -> tuple[int, int, int, int] | None:
    if not color:
        return None
    return (
        int(round(color["r"] * 255)),
        int(round(color["g"] * 255)),
        int(round(color["b"] * 255)),
        int(round(color.get("a", 1) * 255)),
    )


def fill_color(node: dict) -> tuple[int, int, int, int] | None:
    for f in node.get("fills") or []:
        if f.get("type") == "solid" and f.get("visible", True):
            return solid(f["color"])
    return None


class Doc:
    def __init__(self, path: str):
        self.path = path
        self.data = json.load(open(path, encoding="utf-8"))
        self.nodes: dict[str, dict] = {str(k): v for k, v in self.data["nodes"].items()}
        self.next_id = int(self.data.get("next_id") or max(int(k) for k in self.nodes) + 1)

    # ---------- lookup ----------
    def get(self, nid) -> dict:
        return self.nodes[str(nid)]

    @property
    def pages(self) -> list[dict]:
        return [self.nodes[str(p)] for p in self.data["pages"]]

    def screens(self, page_id=None) -> list[dict]:
        out = []
        for p in self.pages:
            if page_id is not None and p["id"] != page_id:
                continue
            for c in p.get("children", []):
                n = self.nodes[str(c)]
                if n["type"] == "frame" and n.get("width") == 390:
                    out.append(n)
        return out

    def screen_by_name(self, needle: str) -> dict:
        for s in self.screens():
            if needle.lower() in (s.get("name") or "").lower():
                return s
        raise KeyError(needle)

    def walk(self, nid, depth=0):
        n = self.get(nid)
        yield n, depth
        for c in n.get("children", []):
            yield from self.walk(c, depth + 1)

    def texts(self, nid) -> list[dict]:
        return [n for n, _ in self.walk(nid) if n["type"] == "text"]

    def find(self, needle: str, nid=None) -> list[dict]:
        out = []
        for n, _ in self.walk(nid if nid is not None else self.data["pages"][0]):
            if needle.lower() in (n.get("name") or "").lower():
                out.append(n)
        return out

    # ---------- mutation ----------
    def new_id(self) -> int:
        self.next_id += 1
        self.data["next_id"] = self.next_id
        return self.next_id

    def add(self, node: dict) -> int:
        nid = int(node["id"])
        self.nodes[str(nid)] = node
        parent = node.get("parent")
        if parent is not None:
            self.get(parent).setdefault("children", []).append(nid)
        self.next_id = max(self.next_id, nid)
        self.data["next_id"] = self.next_id
        return nid

    def remove(self, nid) -> None:
        n = self.get(nid)
        parent = n.get("parent")
        if parent is not None:
            ch = self.get(parent).get("children", [])
            if int(nid) in ch:
                ch.remove(int(nid))
        for c in list(n.get("children", [])):
            self.remove(c)
        self.nodes.pop(str(nid), None)

    # ---------- save ----------
    def save(self, out_path: str) -> str:
        workdir = out_path + ".work"
        if os.path.isdir(workdir):
            shutil.rmtree(workdir)
        shutil.copytree(os.path.dirname(self.path), workdir)
        doc_path = os.path.join(workdir, "document.json")
        self.data["nodes"] = {k: v for k, v in self.nodes.items()}
        with open(doc_path, "w", encoding="utf-8") as fh:
            json.dump(self.data, fh, ensure_ascii=False, separators=(",", ":"))
        if os.path.exists(out_path):
            os.remove(out_path)
        with zipfile.ZipFile(out_path, "w", zipfile.ZIP_DEFLATED) as z:
            for root, _, files in os.walk(workdir):
                for f in sorted(files):
                    full = os.path.join(root, f)
                    rel = os.path.relpath(full, workdir).replace("\\", "/")
                    z.write(full, rel)
        shutil.rmtree(workdir)
        return out_path


# ---------------- geometry ----------------
def absolute_positions(doc: Doc) -> dict[str, tuple[float, float]]:
    pos: dict[str, tuple[float, float]] = {}

    def walk(nid, ox, oy):
        n = doc.get(nid)
        t = n.get("transform") or [1, 0, 0, 1, 0, 0]
        x, y = ox + t[4], oy + t[5]
        pos[str(nid)] = (x, y)
        for c in n.get("children", []):
            walk(c, x, y)

    for p in doc.data["pages"]:
        walk(p, 0, 0)
    return pos


# ---------------- text layout ----------------
def wrap_lines(text: str, font: ImageFont.FreeTypeFont, width: float) -> list[str]:
    lines: list[str] = []
    for raw in text.split("\n"):
        if not raw:
            lines.append("")
            continue
        words = raw.split(" ")
        cur = ""
        for w in words:
            cand = (cur + " " + w).strip() if cur else w
            if font.getlength(cand) <= width or not cur:
                cur = cand
            else:
                lines.append(cur)
                cur = w
        lines.append(cur)
    return lines


def text_layout(node: dict) -> tuple[list[str], float, float]:
    st = node["style"]
    size = st["font_size"]
    font = font_for(st.get("font_style", "Regular"), size)
    width = node.get("width") or 1000
    lines = wrap_lines(node.get("characters") or "", font, max(width, 4))
    line_h = size * 1.28
    widest = max((font.getlength(l) for l in lines), default=0)
    return lines, widest, line_h * len(lines)


# ---------------- renderer ----------------
def _rounded(draw, box, radius, fill, outline=None, width=1):
    r = min(radius, (box[2] - box[0]) / 2, (box[3] - box[1]) / 2)
    if r > 0:
        draw.rounded_rectangle(box, radius=r, fill=fill, outline=outline, width=width)
    else:
        draw.rectangle(box, fill=fill, outline=outline, width=width)


def render_node(doc: Doc, nid, scale: float = 1.0) -> Image.Image:
    """Render a node (and subtree) to an RGBA layer sized to the node."""
    n = doc.get(nid)
    w = max(1, int(round((n.get("width") or 1) * scale)))
    h = max(1, int(round((n.get("height") or 1) * scale)))
    layer = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(layer)
    ntype = n["type"]
    fill = fill_color(n)

    if ntype in ("frame", "rectangle", "ellipse"):
        radii = (n.get("corners") or {}).get("radii") or [0]
        radius = max(radii) if ntype != "ellipse" else max(w, h)
        if fill:
            if ntype == "ellipse":
                draw.ellipse([0, 0, w - 1, h - 1], fill=fill)
            else:
                _rounded(draw, [0, 0, w - 1, h - 1], radius * scale, fill)
        stroke = None
        for s in n.get("strokes") or []:
            if s.get("type") == "solid" and s.get("visible", True):
                stroke = solid(s["color"])
                break
        if stroke:
            weight = max(1, int(round((n.get("stroke") or {}).get("weight", 1) * scale)))
            if ntype == "ellipse":
                draw.ellipse([0, 0, w - 1, h - 1], outline=stroke, width=weight)
            else:
                _rounded(draw, [0, 0, w - 1, h - 1], radius * scale, None, stroke, weight)

    elif ntype == "vector" and n.get("network"):
        verts = [(v["x"] * scale, v["y"] * scale) for v in n["network"].get("vertices", [])]
        if len(verts) >= 3 and fill:
            draw.polygon(verts, fill=fill)
        elif len(verts) >= 2:
            draw.line(verts, fill=fill or (0, 0, 0, 255), width=max(1, int(scale)))

    elif ntype == "text":
        color = fill or (0, 0, 0, 255)
        lines, _, _ = text_layout(n)
        size = n["style"]["font_size"]
        font = font_for(n["style"].get("font_style", "Regular"), size * scale)
        line_h = size * 1.28 * scale
        y = 0.0
        for ln in lines:
            draw.text((0, y), ln, font=font, fill=color)
            y += line_h

    # children (coordinates are relative to this node)
    if n.get("children"):
        for c in n["children"]:
            child = doc.get(c)
            t = child.get("transform") or [1, 0, 0, 1, 0, 0]
            sub = render_node(doc, c, scale)
            layer.alpha_composite(sub, (int(round(t[4] * scale)), int(round(t[5] * scale))))

    if n.get("clip") and ntype == "frame":
        mask = Image.new("L", (w, h), 0)
        md = ImageDraw.Draw(mask)
        radii = (n.get("corners") or {}).get("radii") or [0]
        _rounded(md, [0, 0, w - 1, h - 1], max(radii) * scale, 255)
        layer.putalpha(Image.composite(layer.getchannel("A"), Image.new("L", (w, h), 0), mask))

    return layer


def render_screen(doc: Doc, screen: dict, scale: float = 1.0, bg=None) -> Image.Image:
    img = Image.new("RGBA", (int(screen["width"] * scale), int(screen["height"] * scale)),
                    bg or (30, 30, 30, 255))
    # draw own background then children relative to 0,0
    tmp = Image.new("RGBA", img.size, (0, 0, 0, 0))
    own = fill_color(screen)
    if own:
        ImageDraw.Draw(tmp).rounded_rectangle(
            [0, 0, img.size[0] - 1, img.size[1] - 1],
            radius=max((screen.get("corners") or {}).get("radii") or [0]) * scale, fill=own)
    for c in screen.get("children", []):
        child = doc.get(c)
        t = child.get("transform") or [1, 0, 0, 1, 0, 0]
        layer = render_node(doc, c, scale)
        tmp.alpha_composite(layer, (int(round(t[4] * scale)), int(round(t[5] * scale))))
    mask = Image.new("L", img.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        [0, 0, img.size[0] - 1, img.size[1] - 1],
        radius=max((screen.get("corners") or {}).get("radii") or [0]) * scale, fill=255)
    img.paste(tmp, (0, 0), mask)
    return img


def render_page(doc: Doc, page_id, scale: float = 1.0, out: str | None = None) -> Image.Image:
    page = doc.get(page_id)
    screens = [doc.get(c) for c in page.get("children", [])]
    if not screens:
        raise ValueError("empty page")
    xs = [(s.get("transform") or [0, 0, 0, 0, 0, 0])[4] for s in screens]
    ys = [(s.get("transform") or [0, 0, 0, 0, 0, 0])[5] for s in screens]
    minx, miny = min(xs), min(ys)
    maxx = max(x + s["width"] for x, s in zip(xs, screens))
    maxy = max(y + s["height"] for y, s in zip(ys, screens))
    pad = 20
    W = int((maxx - minx + pad * 2) * scale)
    H = int((maxy - miny + pad * 2) * scale)
    img = Image.new("RGBA", (W, H), (24, 24, 26, 255))
    for s, x, y in zip(screens, xs, ys):
        layer = render_screen(doc, s, scale)
        img.alpha_composite(layer, (int((x - minx + pad) * scale), int((y - miny + pad) * scale)))
    if out:
        img.convert("RGB").save(out)
    return img


# ---------------- overflow diagnostics ----------------
def overflow_report(doc: Doc, screen: dict) -> list[tuple]:
    out = []
    for t in doc.texts(str(screen["id"])):
        chars = t.get("characters") or ""
        if not chars.strip():
            continue
        lines, widest, total_h = text_layout(t)
        box_w = t.get("width") or 0
        box_h = t.get("height") or 0
        font = font_for(t["style"].get("font_style", "Regular"), t["style"]["font_size"])
        too_wide = [l for l in lines if font.getlength(l) > box_w + 0.5 and " " not in l]
        if widest > box_w * 1.02 or len(lines) * t["style"]["font_size"] * 1.28 > box_h * 1.35:
            out.append((round(widest / box_w, 2) if box_w else 9, screen["name"], chars[:50].replace("\n", " "), round(box_w), round(widest), t["style"]["font_size"]))
    return out
