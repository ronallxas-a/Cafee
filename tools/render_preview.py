import os
import sys
import tempfile
import zipfile

sys.path.insert(0, r"D:\TUGAS-KULIAH\AplikasiMobile\KopiAIYee\tools")
from figcraft import Doc, render_page, render_screen  # noqa: E402


def load(figcraft_path: str) -> Doc:
    tmp = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".design-work", "_load")
    os.makedirs(tmp, exist_ok=True)
    with zipfile.ZipFile(figcraft_path) as z:
        z.extract("document.json", tmp)
    return Doc(os.path.join(tmp, "document.json"))


def main(figcraft_path: str, outdir: str, page_scale: float = 0.75, screen_scale: float = 1.0):
    doc = load(figcraft_path)
    os.makedirs(outdir, exist_ok=True)
    for page in doc.pages:
        name = "".join(ch if ch.isalnum() else "_" for ch in page["name"])[:40]
        out = os.path.join(outdir, f"page_{page['id']}_{name}.png")
        render_page(doc, page["id"], page_scale, out)
        print("page", page["name"], "->", os.path.basename(out))
    if screen_scale:
        sdir = os.path.join(outdir, "screens")
        os.makedirs(sdir, exist_ok=True)
        for s in doc.screens():
            safe = "".join(ch if ch.isalnum() else "_" for ch in s["name"])[:60]
            render_screen(doc, s, screen_scale).convert("RGB").save(os.path.join(sdir, safe + ".png"))
        print("screens:", len(doc.screens()), "->", sdir)


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2],
         float(sys.argv[3]) if len(sys.argv) > 3 else 0.75,
         float(sys.argv[4]) if len(sys.argv) > 4 else 1.0)
