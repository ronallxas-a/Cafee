"""Two new documentation pages for the Kopi A/I design file.

Page 7  - Komponen & State  (buttons, inputs, chips, status pills, nav, dialogs, states, specs)
Page 8  - Alur, Status & Peran (auth flow, order lifecycle, opname, daily closing, role matrix)
"""
from __future__ import annotations

import sys

sys.path.insert(0, r"D:\TUGAS-KULIAH\AplikasiMobile\KopiAIYee\tools")
from figcraft import Doc, font_for  # noqa: E402

SRC = sys.argv[1]
OUT = sys.argv[2]
doc = Doc(SRC)

INK = {"r": 0.1294, "g": 0.0941, "b": 0.0706, "a": 1.0}
BROWN = {"r": 0.3490, "g": 0.2078, "b": 0.1216, "a": 1.0}
CARAMEL = {"r": 0.6588, "g": 0.4745, "b": 0.3059, "a": 1.0}
GOLD = {"r": 0.7686, "g": 0.5725, "b": 0.3686, "a": 1.0}
CREAM = {"r": 1.0, "g": 0.9765, "b": 0.9490, "a": 1.0}
WHITE = {"r": 1.0, "g": 1.0, "b": 1.0, "a": 1.0}
WARM = {"r": 0.9451, "g": 0.8941, "b": 0.8235, "a": 1.0}
SAND = {"r": 0.9176, "g": 0.8588, "b": 0.7961, "a": 1.0}
LINE = {"r": 0.8941, "g": 0.8353, "b": 0.7725, "a": 1.0}
MUTED = {"r": 0.502, "g": 0.420, "b": 0.353, "a": 1.0}
GREEN = {"r": 0.1804, "g": 0.4902, "b": 0.1961, "a": 1.0}
GREEN_SOFT = {"r": 0.9098, "g": 0.9608, "b": 0.9137, "a": 1.0}
RED = {"r": 0.7765, "g": 0.1569, "b": 0.1569, "a": 1.0}
RED_SOFT = {"r": 1.0, "g": 0.9216, "b": 0.9333, "a": 1.0}
ORANGE = {"r": 0.9020, "g": 0.3176, "b": 0.0, "a": 1.0}
ORANGE_SOFT = {"r": 1.0, "g": 0.9529, "b": 0.8784, "a": 1.0}
D_BG = {"r": 0.1020, "g": 0.0706, "b": 0.0510, "a": 1.0}
D_CARD = {"r": 0.1686, "g": 0.1098, "b": 0.0745, "a": 1.0}
D_CARD2 = {"r": 0.2196, "g": 0.1490, "b": 0.1020, "a": 1.0}
D_INK = {"r": 1.0, "g": 0.9765, "b": 0.9490, "a": 1.0}
D_MUTED = {"r": 0.8392, "g": 0.7608, "b": 0.6863, "a": 1.0}
D_LINE = {"r": 0.2902, "g": 0.2039, "b": 0.1490, "a": 1.0}
D_GREEN_BG = {"r": 0.1137, "g": 0.2275, "b": 0.1294, "a": 1.0}
D_ORANGE_BG = {"r": 0.2902, "g": 0.1725, "b": 0.0627, "a": 1.0}
D_RED_BG = {"r": 0.2902, "g": 0.1098, "b": 0.1098, "a": 1.0}


def solid(c):
    return [{"type": "solid", "color": c, "opacity": 1.0, "visible": True, "blend": "normal"}]


def frame(parent, name, x, y, w, h, fill, radius=0.0, clip=False, stroke=None, sw=1.0):
    n = {
        "id": doc.new_id(), "name": name, "type": "frame", "parent": parent,
        "transform": [1.0, 0.0, 0.0, 1.0, float(x), float(y)],
        "width": float(w), "height": float(h), "children": [],
    }
    if fill:
        n["fills"] = solid(fill)
    if stroke:
        n["strokes"] = solid(stroke)
        n["stroke"] = {"weight": sw, "align": "inside", "sides": None, "cap_start": "none",
                       "cap_end": "none", "join": "miter", "miter_limit": 4.0, "dashes": []}
    if radius:
        n["corners"] = {"radii": [float(radius)] * 4, "smoothing": 0.0}
    if clip:
        n["clip"] = True
    return doc.add(n)


def text(parent, name, chars, x, y, size, color, weight="Regular", width=None, height=None):
    f = font_for(weight, size)
    w = width if width is not None else f.getlength(chars) * 1.06 + 4
    n = {
        "id": doc.new_id(), "name": name, "type": "text", "parent": parent, "blend": "normal",
        "transform": [1.0, 0.0, 0.0, 1.0, float(x), float(y)],
        "width": float(w), "height": float(height or size * 1.4), "children": [],
        "characters": chars,
        "style": {
            "font_family": "Inter", "font_style": weight, "font_size": float(size),
            "line_height": {"unit": "auto"}, "letter_spacing": {"unit": "percent", "value": 0.0},
            "decoration": "none", "case": "original", "fills": None, "link": None,
        },
        "fills": solid(color),
        "child_layout": {
            "sizing_h": "hug", "sizing_v": "hug", "absolute": False,
            "min_w": None, "max_w": None, "min_h": None, "max_h": None,
            "grid_column": None, "grid_row": None, "grid_column_span": 0, "grid_row_span": 0,
        },
    }
    return doc.add(n)


def centered(parent, name, chars, cx, y, size, color, weight="Regular"):
    f = font_for(weight, size)
    w = f.getlength(chars) * 1.06
    return text(parent, name, chars, cx - w / 2, y, size, color, weight, w + 4)


def button(parent, name, x, y, w, h, fill, label, color, size=13, stroke=None, radius=12):
    frame(parent, name, x, y, w, h, fill, radius, True, stroke)
    centered(parent, f"{name} Lbl", label, x + w / 2, y + (h - size * 1.4) / 2, size, color, "Bold")


def pill(parent, name, x, y, w, h, fill, label, color, size=9.5):
    frame(parent, name, x, y, w, h, fill, h / 2, True)
    centered(parent, f"{name} Txt", label, x + w / 2, y + (h - size * 1.4) / 2, size, color, "Bold")


def canvas(page_name, height):
    page = {
        "id": doc.new_id(), "name": page_name, "type": "page", "children": [],
        "background": {"r": 1.0, "g": 1.0, "b": 1.0, "a": 1.0},
        "flows": [], "prototype": {"device": "None", "background": {"r": 1.0, "g": 1.0, "b": 1.0, "a": 1.0},
                                   "rotation": "portrait"},
        "width": 0.0, "height": 0.0,
    }
    doc.add(page)
    doc.data["pages"].append(page["id"])
    c = frame(page["id"], "Canvas", 0, 0, 1440, height, WHITE, 0, True)
    return page["id"], c


def title(c, kicker, main, sub):
    text(c, "Kicker", kicker, 60, 50, 12, CARAMEL, "Bold")
    text(c, "Title", main, 60, 70, 28, INK, "Bold")
    text(c, "Sub", sub, 60, 108, 13, MUTED, "Regular", 1200)


def section(c, num, label, sub, y):
    text(c, f"S{num} Num", f"{num}.", 60, y, 13, CARAMEL, "Bold", 24)
    text(c, f"S{num} Title", label, 84, y, 16, INK, "Bold")
    text(c, f"S{num} Sub", sub, 84, y + 24, 10.5, MUTED, "Regular", 1150)
    return y + 52


# =============================================================== PAGE 7
pid, c = canvas("\U0001F9E9 Komponen & State", 1560)
title(c, "DESIGN SYSTEM \u00b7 PART 2",
      "KOMPONEN, STATE & SPESIFIKASI",
      "Semua komponen di bawah ini dipakai ulang di 56 layar. Warna dan radius mengikuti token halaman 1.")

y = section(c, 5, "TOMBOL & AKSI", "Satu hierarki aksi: primary (gold/brown), secondary (outline), danger (merah), disabled, dan loading.", 190)
btn_y = y + 10
button(c, "B Primary", 60, btn_y, 170, 46, BROWN, "Pesan Sekarang", WHITE)
button(c, "B Secondary", 246, btn_y, 170, 46, WHITE, "Simpan Draf", BROWN, stroke=LINE)
button(c, "B Ghost", 432, btn_y, 150, 46, None, "Batalkan", MUTED)
button(c, "B Danger", 598, btn_y, 170, 46, RED, "Tolak Opname", WHITE)
button(c, "B Disabled", 784, btn_y, 170, 46, {"r": 0.90, "g": 0.86, "b": 0.82, "a": 1.0}, "Belum Tersedia", {"r": 0.62, "g": 0.57, "b": 0.52, "a": 1.0})
frame(c, "B Loading", 970, btn_y, 170, 46, BROWN, 12, True)
frame(c, "Spinner", 1026, btn_y + 14, 18, 18, {"r": 0.36, "g": 0.22, "b": 0.13, "a": 1.0}, 9)
text(c, "B Loading Lbl", "Memproses\u2026", 1054, btn_y + 14, 13, WHITE, "Bold")
for i, label in enumerate(["Primary  \u00b7  radius 14  \u00b7  tinggi 50", "Secondary  \u00b7  border 1 px",
                           "Ghost  \u00b7  tanpa fill", "Danger  \u00b7  #C62828",
                           "Disabled  \u00b7  opacity 60%", "Loading  \u00b7  spinner 18 px"]):
    text(c, f"B note {i}", label, [60, 246, 432, 598, 784, 970][i], btn_y + 58, 9.5, MUTED, "Regular", 175)

y = section(c, 6, "INPUT & FORM", "Empat state wajib: default, fokus, error, dan disabled. Label selalu di atas, helper di bawah.", 360)
fy = y + 10
for i, (label, value, state) in enumerate([
        ("NAMA PELANGGAN", "Ahmad Fauzi", "default"),
        ("NOMOR MEJA", "04", "focus"),
        ("NOMINAL", "Rp 1.800.000", "error"),
        ("CATATAN", "Tidak bisa diubah", "disabled")]):
    x = 60 + i * 250
    text(c, f"F{i} Label", label, x, fy, 9.5, MUTED, "Bold")
    fill = {"r": 0.96, "g": 0.94, "b": 0.91, "a": 1.0} if state == "disabled" else WHITE
    stroke = LINE if state == "default" else (CARAMEL if state == "focus" else (RED if state == "error" else LINE))
    frame(c, f"F{i} Box", x, fy + 18, 224, 46, fill, 12, True, stroke, 1.5)
    text(c, f"F{i} Value", value, x + 14, fy + 34, 12, MUTED if state == "disabled" else INK, "Medium")
    if state == "focus":
        frame(c, f"F{i} Caret", x + 62, fy + 26, 2, 26, INK, 1)
    helper = {"default": "Sesuai struk atau nama tamu", "focus": "Nomor meja 01\u201320",
              "error": "Nominal harus angka & lebih dari 0", "disabled": "Hanya admin yang bisa ubah"}[state]
    text(c, f"F{i} Helper", helper, x, fy + 72, 9, RED if state == "error" else MUTED, "Regular", 224)

y = section(c, 7, "CHIP, FILTER & TAB", "Chip hanya untuk pilihan cepat; tab untuk memindahkan konten, bukan aksi.", 540)
cy = y + 10
x = 60
for label, w, active in [("Semua (24)", 106, True), ("\u2615 Kopi (12)", 104, False), ("\U0001F964 Non-Kopi (6)", 118, False),
                         ("\U0001F950 Pastry (6)", 104, False), ("Snack", 78, False)]:
    frame(c, f"Chip {label}", x, cy, w, 32, BROWN if active else WHITE, 16, True, None if active else LINE)
    centered(c, f"Chip {label} T", label, x + w / 2, cy + 8, 10, WHITE if active else BROWN, "Bold" if active else "SemiBold")
    x += w + 10
frame(c, "Tab Group", 700, cy, 320, 36, WARM, 12, True)
frame(c, "Tab Active", 704, cy + 3, 116, 30, WHITE, 9, True)
centered(c, "Tab Active T", "Sedang Aktif (1)", 762, cy + 11, 10, BROWN, "Bold")
centered(c, "Tab 2", "Selesai (18)", 878, cy + 11, 10, MUTED, "Regular")
centered(c, "Tab 3", "Dibatalkan (1)", 976, cy + 11, 10, MUTED, "Regular")

y = section(c, 8, "STATUS PESANAN & PEMBAYARAN", "Delapan status dari API: unpaid \u2192 paid \u2192 received \u2192 cooking \u2192 ready \u2192 completed, plus cancelled & refunded.", 680)
py = y + 10
states = [
    ("BELUM BAYAR", ORANGE_SOFT, ORANGE, 106), ("LUNAS", GREEN_SOFT, GREEN, 74),
    ("DITERIMA", WARM, BROWN, 90), ("DIRACIK", WARM, BROWN, 84),
    ("SIAP", GREEN_SOFT, GREEN, 62), ("SELESAI", {"r": 0.91, "g": 0.93, "b": 0.91, "a": 1.0}, {"r": 0.30, "g": 0.42, "b": 0.31, "a": 1.0}, 82),
    ("DIBATALKAN", RED_SOFT, RED, 104), ("REFUND", {"r": 0.94, "g": 0.91, "b": 0.96, "a": 1.0}, {"r": 0.42, "g": 0.29, "b": 0.55, "a": 1.0}, 78),
]
x = 60
for i, (label, bg, fg, w) in enumerate(states):
    if i == 4:
        x = 60
    pill(c, f"Pill {label}", x, py if i < 4 else py + 44, w, 26, bg, label, fg)
    x += w + 12
frame(c, "Pill Dark", 760, py, 150, 26, D_ORANGE_BG, 13, True)
centered(c, "Pill Dark T", "TEMA GELAP", 835, py + 7, 9.5, {"r": 1.0, "g": 0.8471, "b": 0.6941, "a": 1.0}, "Bold")
text(c, "Pill Note", "Di tema gelap, isi pill memakai background gelap + teks terang (bukan versi transparan).", 760, py + 40, 10, MUTED, "Regular", 560)

y = section(c, 9, "NAVIGASI + BADGE", "Badge menghitung item yang butuh tindakan: antrean, opname menunggu, stok kritis, modul Lainnya.", 810)
ny = y + 10


def nav_preview(parent, name, x, y, dark, active, badge_index, badge_text):
    bg = {"r": 0.0863, "g": 0.0549, "b": 0.0353, "a": 1.0} if dark else CREAM
    ink = D_INK if dark else BROWN
    off = {"r": 0.62, "g": 0.55, "b": 0.48, "a": 1.0} if dark else MUTED
    f = frame(parent, name, x, y, 390, 74, bg, 18, True, D_LINE if dark else LINE)
    tabs = [("\u2302", "Dasbor" if dark else "Beranda"), ("\u2615" if dark else "\u2661", "Menu" if dark else "Favorit"),
            ("\U0001F6D2" if not dark else "\u25A4", "Keranjang" if not dark else "Pesanan"),
            ("\u25A4" if not dark else "\u25A6", "Pesanan" if not dark else "Gudang"),
            ("\u22EF" if dark else "\u2659", "Lainnya" if dark else "Akun")]
    ai = active
    pill = frame(f, f"{name} Active", 39 + 78 * ai - 37, 8, 74, 40, D_CARD2 if dark else WARM, 20, True)
    for i, (icon, label) in enumerate(tabs):
        on = i == ai
        color = ink if on else off
        weight = "Bold" if on else "Regular"
        centered(f, f"{name} {label} I", icon, 39 + 78 * i, 14, 15, color, weight)
        centered(f, f"{name} {label} L", label, 39 + 78 * i, 34, 9, color, weight)
        if i == badge_index and badge_text:
            frame(f, f"{name} Badge", 39 + 78 * i + 10, 9, 16, 16, RED, 8, True)
            centered(f, f"{name} Badge T", badge_text, 39 + 78 * i + 18, 11, 8 if len(badge_text) == 1 else 7, WHITE, "Bold")


nav_preview(c, "Nav Light", 60, ny, False, 2, 2, "2")
nav_preview(c, "Nav Dark", 480, ny, True, 0, 2, "9+")
text(c, "Nav Note", "Badge merah = butuh tindakan. Angka di atas 9 ditulis \u201c9+\u201d. Tab aktif selalu memakai pill.",
     900, ny + 26, 10, MUTED, "Regular", 440)

y = section(c, 10, "OVERLAY: DIALOG, SHEET, TOAST", "Satu pola overlay: scrim 40%, radius 20\u201326 px, aksi utama di bawah.", 960)
oy = y + 10
frame(c, "Dialog Demo", 60, oy, 320, 190, CREAM, 18, True, LINE)
text(c, "Dialog Title", "Hapus menu ini?", 80, oy + 20, 14, INK, "Bold")
text(c, "Dialog Body", "Menu akan diarsipkan dan hilang dari katalog pelanggan.", 80, oy + 44, 10.5, MUTED, "Regular", 270)
button(c, "Dialog Cancel", 80, oy + 118, 130, 42, WHITE, "Batal", BROWN, 12, LINE)
button(c, "Dialog Ok", 222, oy + 118, 130, 42, RED, "Hapus", WHITE, 12)

frame(c, "Sheet Demo", 420, oy, 320, 190, CREAM, 22, True, LINE)
frame(c, "Sheet Grab", 548, oy + 12, 44, 4, SAND, 2)
text(c, "Sheet Title", "Atur Pesanan", 440, oy + 28, 13, INK, "Bold")
pill(c, "Sheet Pill 1", 440, oy + 56, 84, 28, BROWN, "Dingin", WHITE, 9.5)
pill(c, "Sheet Pill 2", 532, oy + 56, 84, 28, WHITE, "Panas", BROWN, 9.5)
button(c, "Sheet Cta", 440, oy + 130, 280, 44, BROWN, "Tambah ke Keranjang", WHITE, 12)

frame(c, "Toast Demo", 780, oy, 300, 56, D_BG, 14, True)
text(c, "Toast Icon", "\u2713", 796, oy + 18, 14, GREEN_SOFT, "Bold", 18)
text(c, "Toast Txt", "Pesanan berhasil dibuat", 822, oy + 18, 11, WHITE, "SemiBold")
frame(c, "Toast Error", 780, oy + 70, 300, 56, {"r": 0.30, "g": 0.10, "b": 0.10, "a": 1.0}, 14, True)
text(c, "Toast Err Icon", "\u2715", 796, oy + 88, 12, {"r": 1.0, "g": 0.72, "b": 0.72, "a": 1.0}, "Bold", 18)
text(c, "Toast Err Txt", "Koneksi gagal \u00b7 coba lagi", 822, oy + 88, 11, WHITE, "SemiBold")
frame(c, "Toast Warn", 780, oy + 140, 300, 50, D_ORANGE_BG, 14, True)
text(c, "Toast Warn Txt", "Stok menipis: susu 1,2 L", 800, oy + 156, 10.5, {"r": 1.0, "g": 0.85, "b": 0.69, "a": 1.0}, "SemiBold")

y = section(c, 11, "STATE KOSONG, MEMUAT & ERROR", "Setiap daftar punya tiga state ini. Jangan hanya menampilkan halaman kosong.", 1244)
sy = y + 10
frame(c, "Empty Demo", 60, sy, 240, 210, CREAM, 16, True, LINE)
frame(c, "Empty Circle", 140, sy + 24, 80, 80, WARM, 40, True)
text(c, "Empty Glyph", "\U0001F6D2", 170, sy + 44, 26, BROWN, "Regular", 30)
centered(c, "Empty Title", "Keranjang kosong", 180, sy + 118, 11, INK, "Bold")
centered(c, "Empty Body", "Tambahkan menu favoritmu", 180, sy + 138, 9, MUTED, "Regular")
button(c, "Empty Cta", 80, sy + 160, 200, 36, BROWN, "Jelajahi Menu", WHITE, 10)

frame(c, "Skeleton Demo", 320, sy, 240, 210, CREAM, 16, True, LINE)
for i in range(2):
    yy = sy + 18 + i * 96
    frame(c, f"Sk Card {i}", 336, yy, 208, 84, WHITE, 12, True, LINE)
    frame(c, f"Sk Img {i}", 344, yy + 8, 68, 68, {"r": 0.94, "g": 0.91, "b": 0.87, "a": 1.0}, 10)
    frame(c, f"Sk L1 {i}", 420, yy + 12, 108, 9, {"r": 0.94, "g": 0.91, "b": 0.87, "a": 1.0}, 4)
    frame(c, f"Sk L2 {i}", 420, yy + 28, 76, 8, {"r": 0.94, "g": 0.91, "b": 0.87, "a": 1.0}, 4)
    frame(c, f"Sk L3 {i}", 420, yy + 52, 54, 10, {"r": 0.94, "g": 0.91, "b": 0.87, "a": 1.0}, 4)
centered(c, "Sk Note", "Skeleton 6 kartu \u00b7 tanpa spinner penuh layar", 440, sy + 196, 8.5, MUTED, "Regular")

frame(c, "Error Demo", 580, sy, 240, 210, CREAM, 16, True, LINE)
frame(c, "Err Circle", 660, sy + 24, 80, 80, ORANGE_SOFT, 40, True)
centered(c, "Err Glyph", "!", 700, sy + 42, 28, ORANGE, "Bold")
centered(c, "Err Title", "Koneksi terputus", 700, sy + 118, 11, INK, "Bold")
centered(c, "Err Body", "Pesanan tetap tersimpan", 700, sy + 138, 9, MUTED, "Regular")
button(c, "Err Cta", 600, sy + 160, 200, 36, BROWN, "Coba Lagi", WHITE, 10)

frame(c, "Spec Card", 860, sy, 520, 210, {"r": 0.97, "g": 0.95, "b": 0.92, "a": 1.0}, 16, True, LINE)
text(c, "Spec Title", "SPESIFIKASI CEPAT", 880, sy + 16, 11, INK, "Bold")
specs = [
    ("Radius", "8 \u00b7 12 \u00b7 16 \u00b7 20 \u00b7 26"),
    ("Spacing", "4 \u00b7 8 \u00b7 12 \u00b7 16 \u00b7 24 \u00b7 32"),
    ("Tipe teks", "10 caption \u00b7 12 body \u00b7 14 body-bold \u00b7 18 H2 \u00b7 24 H1"),
    ("Target sentuh", "min 44\u00d744 (chip 32 \u00b7 tombol 46\u201350)"),
    ("Kontras", "teks kecil \u2265 4,5:1 \u00b7 ikon \u2265 3:1"),
]
for i, (k, v) in enumerate(specs):
    text(c, f"Spec {i} K", k, 880, sy + 44 + i * 30, 10, MUTED, "SemiBold", 90)
    text(c, f"Spec {i} V", v, 980, sy + 44 + i * 30, 10, INK, "Regular", 380)

# =============================================================== PAGE 8
pid2, c2 = canvas("\U0001F501 Alur, Status & Peran", 1180)
title(c2, "PETA APLIKASI", "ALUR, STATUS & MATRIKS PERAN",
      "Mengikuti navigasi di MainActivity: 5 tab per peran, status pesanan dari API, dan alur stok/tutup hari.")


def lane(canvas_frame, y, label, steps, note=None):
    text(canvas_frame, f"Lane {label}", label.upper(), 60, y, 10.5, CARAMEL, "Bold")
    if note:
        text(canvas_frame, f"Lane {label} Note", note, 60, y + 18, 9.5, MUTED, "Regular", 1320)
    yy = y + (46 if note else 28)
    x = 60
    for i, (step, kind) in enumerate(steps):
        f = font_for("Bold", 11)
        w = max(96, f.getlength(step) * 1.06 + 28)
        if kind == "start":
            fill, fg, stroke = BROWN, WHITE, None
        elif kind == "end":
            fill, fg, stroke = GREEN_SOFT, GREEN, GREEN
        elif kind == "alt":
            fill, fg, stroke = RED_SOFT, RED, RED
        else:
            fill, fg, stroke = WHITE, INK, LINE
        frame(canvas_frame, f"{label} {i}", x, yy, w, 36, fill, 10, True, stroke)
        centered(canvas_frame, f"{label} {i} T", step, x + w / 2, yy + 10, 10.5, fg, "Bold" if kind in ("start", "end", "alt") else "SemiBold")
        x += w
        if i < len(steps) - 1:
            centered(canvas_frame, f"{label} Arrow {i}", "\u2192", x + 14, yy + 9, 12, MUTED, "Regular")
            x += 28
    return yy + 36


y2 = 170
y2 = lane(c2, y2, "Auth & peran", [("Welcome", "start"), ("Masuk / Daftar", "mid"), ("Pilih peran", "mid"),
                                   ("Tab sesuai peran", "mid"), ("Mode tamu", "end")],
          "Satu layar login untuk pelanggan & staf; peran menentukan 5 tab yang tampil, tamu tetap bisa pesan.")
y2 = lane(c2, y2 + 20, "Pesanan pelanggan", [("Menu", "start"), ("Opsi menu", "mid"), ("Keranjang", "mid"),
                                            ("Checkout", "mid"), ("Pembayaran", "mid"), ("Status", "mid"),
                                            ("Selesai", "end")],
          "Status mengikuti API: unpaid \u2192 paid \u2192 received \u2192 cooking \u2192 ready \u2192 completed.")
y2 = lane(c2, y2 + 20, "Batal / refund", [("Kasir batalkan", "alt"), ("Stok dikembalikan", "mid"), ("Refund (jika transfer)", "mid"),
                                          ("Status dibatalkan", "alt")],
          "Pembatalan butuh alasan (note) dan tercatat dengan nama kasir + waktu.")
y2 = lane(c2, y2 + 20, "Stock opname", [("Mulai sesi", "start"), ("Hitung per bahan", "mid"), ("Ajukan", "mid"),
                                        ("Setujui / Tolak", "mid"), ("Stok sistem diperbarui", "end")],
          "Selama sesi aktif, transaksi stok dikunci; penolakan wajib menyertakan catatan.")
y2 = lane(c2, y2 + 20, "Tutup hari", [("Rekap penjualan", "start"), ("Cek HPP & pengeluaran", "mid"),
                                      ("Simpan penutupan", "mid"), ("Terkunci (tanpa edit)", "end")],
          "Penutupan ditolak bila masih ada sesi opname aktif atau resep tanpa HPP.")

# role matrix
my = y2 + 44
text(c2, "Matrix Title", "MATRIKS PERAN & TAB", 60, my, 12, INK, "Bold")
cols = [("Peran", 150), ("Tab 1", 150), ("Tab 2", 130), ("Tab 3", 150), ("Tab 4", 130), ("Tab 5", 130)]
x = 60
for i, (name, w) in enumerate(cols):
    frame(c2, f"MHead {i}", x, my + 26, w, 32, WARM, 6, True)
    text(c2, f"MHead {i} T", name, x + 12, my + 35, 10, BROWN, "Bold")
    x += w
rows = [
    ("Pelanggan", "Beranda", "Favorit", "Keranjang", "Pesanan", "Akun"),
    ("Kasir", "Antrean", "Buat", "Stok", "Opname", "Akun"),
    ("Waiters", "Antrean", "Buat", "Stok", "Opname", "Akun"),
    ("Barista", "Antrean", "Buat", "Stok", "Opname", "Akun"),
    ("Koki", "Antrean", "Buat", "Stok", "Opname", "Akun"),
    ("Supervisor", "Opname", "Gudang", "Resep", "Riwayat", "Akun"),
    ("Admin", "Dasbor", "Menu", "Pesanan", "Gudang", "Lainnya"),
]
for r, row in enumerate(rows):
    y = my + 58 + r * 34
    x = 60
    for i, (value, (_, w)) in enumerate(zip(row, cols)):
        frame(c2, f"MCell {r} {i}", x, y, w, 34, WHITE if r % 2 == 0 else {"r": 0.98, "g": 0.97, "b": 0.95, "a": 1.0}, 0, True, LINE)
        text(c2, f"MCell {r} {i} T", value, x + 12, y + 10, 10, INK if i else BROWN, "Bold" if i == 0 else "Regular")
        x += w

text(c2, "Matrix Note", "Admin memakai 5 tab; modul lain (resep, belanja, laporan, gudang) masuk ke Lainnya dengan badge tindakan.",
     60, my + 58 + len(rows) * 34 + 16, 9.5, MUTED, "Regular", 1200)

doc.save(OUT)
print("saved", OUT, "pages:", len(doc.data["pages"]), "screens:", len(doc.screens()))


