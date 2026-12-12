"""Place the new screens on free grid slots so nothing overlaps."""
import sys

sys.path.insert(0, r"D:\TUGAS-KULIAH\AplikasiMobile\KopiAIYee\tools")
from figcraft import Doc  # noqa: E402

SRC = sys.argv[1]
OUT = sys.argv[2]
doc = Doc(SRC)

NEW = ("Customer - 12", "Customer - 13", "Customer - 14", "Customer - 15", "Customer - 16",
       "Customer - 17", "Customer - 18", "Customer - 19", "Customer - 20", "Customer - 21",
       "Admin - 11", "Admin - 12", "Admin - 13", "Admin - 14", "Admin - 15", "Admin - 16",
       "Admin - 17", "Kasir - 10")

X0, Y0, DX, DY = 50.0, 50.0, 430.0, 900.0

for page in doc.pages:
    if page["name"].startswith(("🎨", "🧩", "🔁")):
        continue
    screens = [doc.get(c) for c in page.get("children", [])]
    occupied = set()
    movers = []
    for s in screens:
        t = s.get("transform") or [1, 0, 0, 1, 0, 0]
        is_new = s["name"].startswith(NEW)
        if is_new:
            movers.append(s)
        else:
            col = round((t[4] - X0) / DX)
            row = round((t[5] - Y0) / DY)
            occupied.add((row, col))
    movers.sort(key=lambda s: s["name"])
    start_row = (max((r for r, _ in occupied), default=-1) + 1) if occupied else 0
    cell = start_row * 8
    for s in movers:
        while True:
            row, col = divmod(cell, 8)
            cell += 1
            if (row, col) not in occupied:
                occupied.add((row, col))
                tr = s["transform"]
                s["transform"] = [tr[0], tr[1], tr[2], tr[3], X0 + col * DX, Y0 + row * DY]
                break

doc.save(OUT)
print("placed", OUT)
