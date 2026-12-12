import sys
sys.path.insert(0, r"D:\TUGAS-KULIAH\AplikasiMobile\KopiAIYee\tools")
from figcraft import Doc, font_for

path = sys.argv[1]
margin = float(sys.argv[2]) if len(sys.argv) > 2 else 1.06
doc = Doc(path)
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
    n = doc.get(nid); x, y = pos[str(nid)]
    return x, y, n.get("width") or 0, n.get("height") or 0

def card(text):
    anc = text.get("parent")
    while anc is not None:
        a = doc.get(anc)
        if a["type"] == "page":
            break
        w = a.get("width") or 0
        if 200 <= w <= 372 or (w >= 380 and a.get("height")):
            return rect(anc)
        anc = a.get("parent")
    return (0.0, 0.0, 390.0, 844.0)

clipped = inside_card = 0
out = []
for s in doc.screens():
    for t in doc.texts(str(s["id"])):
        chars = t.get("characters") or ""
        if not chars.strip():
            continue
        st = t["style"]
        f = font_for(st.get("font_style", "Regular"), st["font_size"])
        raw = max(f.getlength(l) for l in chars.split("\n")) * margin
        tx, ty, tw, th = rect(t["id"])
        cx, cy, cw, ch = card(t)
        if raw > tw + 2:
            clipped += 1
            out.append(("TRUNC", round(raw - tw), s["name"][:38], t.get("name"), repr(chars[:34])))
        if tx + min(raw, tw) > cx + cw - 4:
            inside_card += 1
            out.append(("SPILL", round(tx + max(raw, tw) - (cx + cw)), s["name"][:38], t.get("name"), repr(chars[:34])))

print("truncated:", clipped, "spill:", inside_card)
seen = set()
for o in out[:40]:
    key = (o[0], o[2], o[3])
    if key in seen:
        continue
    seen.add(key)
    print(o)
