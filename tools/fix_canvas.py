"""Widen poster texts on the design-system canvas so nothing is clipped."""
import sys

sys.path.insert(0, r"D:\TUGAS-KULIAH\AplikasiMobile\KopiAIYee\tools")
from figcraft import Doc, font_for  # noqa: E402

SRC = sys.argv[1]
OUT = sys.argv[2]
doc = Doc(SRC)

pos = {}


def walk(nid, ox, oy):
    n = doc.get(nid)
    t = n.get("transform") or [1, 0, 0, 1, 0, 0]
    x, y = ox + t[4], oy + t[5]
    pos[str(nid)] = (x, y)
    for c in n.get("children", []):
        walk(c, x, y)


for p in doc.data["pages"]:
    walk(p, 0, 0)


def rect(nid):
    n = doc.get(nid)
    x, y = pos[str(nid)]
    return x, y, n.get("width") or 0, n.get("height") or 0


changed = 0
for page in doc.pages:
    for c in page.get("children", []):
        canvas = doc.get(c)
        if canvas["type"] != "frame" or canvas.get("width", 0) < 400:
            continue
        cx, cy, cw, ch = rect(canvas["id"])
        for t in doc.texts(str(canvas["id"])):
            chars = (t.get("characters") or "").strip()
            if not chars or len([x for x in chars if x.isalnum()]) <= 1:
                continue
            st = t["style"]
            f = font_for(st.get("font_style", "Regular"), st["font_size"])
            raw = max(f.getlength(line) for line in chars.split("\n")) * 1.06
            tx, ty, tw, th = rect(t["id"])
            if raw <= tw + 2:
                continue
            limit = cx + cw - 40
            parent = doc.get(t["parent"])
            if parent:
                for sib in parent.get("children", []):
                    if sib == t["id"]:
                        continue
                    sx, sy, sw, sh = rect(sib)
                    if sx > tx + tw and not (sy + sh <= ty or sy >= ty + th):
                        limit = min(limit, sx - 8)
            new_w = min(raw + 6, max(60.0, limit - tx))
            if new_w > tw + 1:
                t["width"] = new_w
                changed += 1

print("canvas texts widened:", changed)
doc.save(OUT)
print("saved", OUT)
