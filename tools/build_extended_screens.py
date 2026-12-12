"""Extended design pass: screens that exist in the app code but not in the design.

Adds
  Customer 20 Menu Options Sheet · 21 Pesanan Dibatalkan
  Admin 11 Tutup Hari & Kas · 12 Catat Pengeluaran · 13 Laporan Stok
  Admin 14 Ambil Stok Gudang · 15 Editor Resep & HPP · 16 Hitung Stock Opname
  Admin 17 Buat Akun Staf
  Kasir 10 Batalkan Pesanan
"""
from __future__ import annotations

import sys

sys.path.insert(0, r"D:\TUGAS-KULIAH\AplikasiMobile\KopiAIYee\tools")
from figcraft import Doc, font_for  # noqa: E402

SRC = sys.argv[1]
OUT = sys.argv[2]
doc = Doc(SRC)

# ------------------------------------------------------------------ palette
INK = {"r": 0.1294, "g": 0.0941, "b": 0.0706, "a": 1.0}
BROWN = {"r": 0.3490, "g": 0.2078, "b": 0.1216, "a": 1.0}
CARAMEL = {"r": 0.6588, "g": 0.4745, "b": 0.3059, "a": 1.0}
GOLD = {"r": 0.7686, "g": 0.5725, "b": 0.3686, "a": 1.0}
CREAM = {"r": 1.0, "g": 0.9765, "b": 0.9490, "a": 1.0}
PAPER = {"r": 1.0, "g": 0.9686, "b": 0.9294, "a": 1.0}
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

# dark theme
D_BG = {"r": 0.1020, "g": 0.0706, "b": 0.0510, "a": 1.0}
D_CARD = {"r": 0.1686, "g": 0.1098, "b": 0.0745, "a": 1.0}
D_CARD2 = {"r": 0.2196, "g": 0.1490, "b": 0.1020, "a": 1.0}
D_INK = {"r": 1.0, "g": 0.9765, "b": 0.9490, "a": 1.0}
D_MUTED = {"r": 0.8392, "g": 0.7608, "b": 0.6863, "a": 1.0}
D_LINE = {"r": 0.2902, "g": 0.2039, "b": 0.1490, "a": 1.0}
D_GREEN_BG = {"r": 0.1137, "g": 0.2275, "b": 0.1294, "a": 1.0}
D_RED_BG = {"r": 0.2902, "g": 0.1098, "b": 0.1098, "a": 1.0}
D_ORANGE_BG = {"r": 0.2902, "g": 0.1725, "b": 0.0627, "a": 1.0}

HOME, HEART, CART, ORDERS, PERSON = "\u2302", "\u2661", "\U0001F6D2", "\u25A4", "\u2659"
BULLET = "\u2022"
MIDDOT = "\u00b7"


def solid(c):
    return [{"type": "solid", "color": c, "opacity": 1.0, "visible": True, "blend": "normal"}]


def node_base(nid, name, ntype, parent, x, y, w, h, fill, radius=0.0, clip=False):
    n = {
        "id": nid, "name": name, "type": ntype, "parent": parent,
        "transform": [1.0, 0.0, 0.0, 1.0, float(x), float(y)],
        "width": float(w), "height": float(h), "children": [],
    }
    if fill:
        n["fills"] = solid(fill)
    if radius:
        n["corners"] = {"radii": [float(radius)] * 4, "smoothing": 0.0}
    if clip:
        n["clip"] = True
    return n


def frame(parent, name, x, y, w, h, fill, radius=0.0, clip=False):
    return doc.add(node_base(doc.new_id(), name, "frame", parent, x, y, w, h, fill, radius, clip))


def box(parent, name, x, y, w, h, fill, radius=0.0):
    return doc.add(node_base(doc.new_id(), name, "rectangle", parent, x, y, w, h, fill, radius))


def circle(parent, name, x, y, d, fill):
    return doc.add(node_base(doc.new_id(), name, "ellipse", parent, x, y, d, d, fill))


def text(parent, name, chars, x, y, size, color, weight="Regular", width=None, height=None, align="left", box_w=None):
    f = font_for(weight, size)
    if width is None:
        width = f.getlength(chars) * 1.06 + 4
    if align == "center" and box_w:
        width = box_w
        x = x + (box_w - f.getlength(chars) * 1.06) / 2
    n = node_base(doc.new_id(), name, "text", parent, x, y, width, height or size * 1.4, None)
    n["characters"] = chars
    n["blend"] = "normal"
    n["fills"] = solid(color)
    n["style"] = {
        "font_family": "Inter", "font_style": weight, "font_size": float(size),
        "line_height": {"unit": "auto"}, "letter_spacing": {"unit": "percent", "value": 0.0},
        "decoration": "none", "case": "original", "fills": None, "link": None,
    }
    n["child_layout"] = {
        "sizing_h": "hug", "sizing_v": "hug", "absolute": False,
        "min_w": None, "max_w": None, "min_h": None, "max_h": None,
        "grid_column": None, "grid_row": None, "grid_column_span": 0, "grid_row_span": 0,
    }
    doc.add(n)
    return n


def wrap(value, size, weight, width):
    f = font_for(weight, size)
    lines = []
    for raw in value.split("\n"):
        cur = ""
        for w in raw.split(" "):
            cand = (cur + " " + w) if cur else w
            if f.getlength(cand) * 1.06 <= width:
                cur = cand
            else:
                if cur:
                    lines.append(cur)
                cur = w
        lines.append(cur)
    return lines


def para(parent, name, chars, x, y, size, color, weight="Regular", max_w=326):
    lines = wrap(chars, size, weight, max_w)
    return text(parent, name, "\n".join(lines), x, y, size, color, weight, max_w, len(lines) * size * 1.4)


def button(parent, name, x, y, w, h, fill, label, color, size=13.5, radius=14, border=None):
    frame(parent, name, x, y, w, h, fill, radius, True)
    if border:
        n = doc.get(doc.get(parent).get("children", [])[-1])
    f = font_for("Bold", size)
    tw = f.getlength(label) * 1.06
    text(parent, f"{name} Label", label, x + (w - tw) / 2, y + (h - size * 1.35) / 2 - 1, size, color, "Bold", tw + 4)


def chip(parent, name, x, y, w, label, fill, color, size=10, h=28, active=False):
    frame(parent, name, x, y, w, h, fill, h / 2, True)
    f = font_for("Bold" if active else "SemiBold", size)
    tw = f.getlength(label) * 1.06
    text(parent, f"{name} Txt", label, x + (w - tw) / 2, y + (h - size * 1.35) / 2 - 0.5, size, color, "Bold" if active else "SemiBold", tw + 4)


def screen(page_index, name, x, y, dark):
    return frame(doc.data["pages"][page_index], name, x, y, 390, 844, D_BG if dark else CREAM, 28, True)


def header(s, title, sub, dark, back=False):
    ink = D_INK if dark else INK
    muted = D_MUTED if dark else MUTED
    x = 24
    if back:
        text(s, "Back", "\u2190", 24, 44, 18, ink, "Bold", 22)
        x = 54
    text(s, "Header Title", title, x, 46, 18, ink, "Bold")
    text(s, "Header Sub", sub, 24, 72, 10.5, muted, "Regular")


def admin_nav(s, active):
    n = frame(s, "Bottom Nav", 0, 770, 390, 74, {"r": 0.0863, "g": 0.0549, "b": 0.0353, "a": 1.0}, 0, True)
    box(n, "Nav Divider", 0, 0, 390, 1, D_LINE)
    tabs = [("⌂", "Dasbor"), ("☕", "Menu"), ("▤", "Pesanan"), ("▦", "Gudang"), ("⋯", "Lainnya")]
    ai = next(i for i, (_, label) in enumerate(tabs) if label == active)
    frame(n, "Nav Active Pill", 39 + 78 * ai - 37, 17, 74, 40, D_CARD2, 20, True)
    for i, (icon, label) in enumerate(tabs):
        on = i == ai
        weight = "Bold" if on else "Regular"
        color = D_INK if on else {"r": 0.62, "g": 0.55, "b": 0.48, "a": 1.0}
        f = font_for(weight, 10)
        chars = f"{icon} {label}"
        w = f.getlength(chars)
        text(n, f"Nav {label}", chars, 39 + 78 * i - w / 2, 28, 10, color, weight, w + 4)


def customer_nav(s, active):
    n = frame(s, "Bottom Nav", 0, 770, 390, 74, CREAM, 0, True)
    box(n, "Nav Divider", 0, 0, 390, 1, LINE)
    tabs = [(HOME, "Beranda"), (HEART, "Favorit"), (CART, "Keranjang"), (ORDERS, "Pesanan"), (PERSON, "Akun")]
    ai = next(i for i, (_, label) in enumerate(tabs) if label == active)
    frame(n, "Nav Active Pill", 39 + 78 * ai - 37, 17, 74, 40, WARM, 20, True)
    for i, (icon, label) in enumerate(tabs):
        on = i == ai
        weight = "Bold" if on else "Regular"
        color = BROWN if on else {"r": 0.55, "g": 0.46, "b": 0.40, "a": 1.0}
        f = font_for(weight, 10)
        chars = f"{icon} {label}"
        w = f.getlength(chars)
        text(n, f"Nav {label}", chars, 39 + 78 * i - w / 2, 28, 10, color, weight, w + 4)


def field(s, name, x, y, w, label, value, dark, h=44, hint=None, error=None):
    ink = D_INK if dark else INK
    muted = D_MUTED if dark else MUTED
    card = D_CARD if dark else WHITE
    line = D_LINE if dark else LINE
    text(s, f"{name} Label", label, x, y - 18, 10, muted, "SemiBold")
    frame(s, f"{name} Box", x, y, w, h, card, 12, True)
    if error:
        box(s, f"{name} Border", x, y, w, h, None)
    text(s, f"{name} Value", value, x + 14, y + (h - 13) / 2 - 1, 12, ink, "Medium")
    if hint:
        text(s, f"{name} Hint", hint, x, y + h + 6, 9.5, error or muted, "Regular")


def card(s, name, x, y, w, h, dark, radius=16):
    return frame(s, name, x, y, w, h, D_CARD if dark else WHITE, radius, True)


def kv(s, dark, name, x, y, label, value, bold=False, color=None):
    ink = D_INK if dark else INK
    muted = D_MUTED if dark else MUTED
    text(s, f"{name} L", label, x, y, 11, muted, "Regular")
    f = font_for("Bold" if bold else "SemiBold", 11)
    vw = f.getlength(value) * 1.06
    text(s, f"{name} V", value, x + 334 - vw, y, 11, color or ink, "Bold" if bold else "SemiBold", vw + 4)


# ================================================================== CUSTOMER
# 20 Menu Options Sheet
s = screen(1, "Customer - 20 Opsi Menu (Sheet)", 1770, 1850, dark=False)
header(s, "Detail Produk", "Kopi Susu Aren Spesial", dark=False, back=True)
frame(s, "Dim", 0, 0, 390, 844, {"r": 0.1294, "g": 0.0941, "b": 0.0706, "a": 1.0}, 0, True)
sheet = frame(s, "Options Sheet", 0, 352, 390, 492, CREAM, 26, True)
box(sheet, "Grabber", 171, 10, 48, 4, SAND, 2)
text(sheet, "Sheet Title", "Atur Pesanan", 24, 26, 17, INK, "Bold")
text(sheet, "Sheet Sub", "Kopi Susu Aren Spesial " + MIDDOT + " Rp 18.000", 24, 50, 10.5, MUTED, "Regular")
text(sheet, "Temp Label", "SUHU MINUMAN", 24, 86, 9.5, MUTED, "Bold")
chip(sheet, "Temp Hot", 24, 104, 108, "☕ Panas", WHITE, BROWN, 10.5, 34)
chip(sheet, "Temp Cold", 140, 104, 118, "❄ Dingin (Es)", BROWN, WHITE, 10.5, 34, active=True)
text(sheet, "Cup Label", "KEMASAN CUP", 24, 156, 9.5, MUTED, "Bold")
cup1 = frame(sheet, "Cup Normal", 24, 174, 342, 46, WHITE, 12, True)
text(sheet, "Cup Normal Txt", "Cup Biasa (Normal)", 38, 190, 11.5, INK, "SemiBold")
text(sheet, "Cup Normal Val", "Gratis", 300, 190, 11, GREEN, "Bold")
cup2 = frame(sheet, "Cup Premium", 24, 226, 342, 46, WARM, 12, True)
text(sheet, "Cup Prem Txt", "Cup Premium (Tebal, Reusable)", 38, 242, 11.5, BROWN, "SemiBold")
text(sheet, "Cup Prem Val", "+Rp 2.500", 288, 242, 11, BROWN, "Bold")
text(sheet, "Qty Label", "JUMLAH", 24, 290, 9.5, MUTED, "Bold")
frame(sheet, "Qty Box", 24, 308, 120, 44, WHITE, 12, True)
text(sheet, "Qty Minus", "\u2212", 44, 316, 16, BROWN, "Bold", 16)
text(sheet, "Qty Val", "1", 80, 316, 15, INK, "Bold", 14)
text(sheet, "Qty Plus", "+", 112, 316, 16, BROWN, "Bold", 14)
text(sheet, "Subtotal Lbl", "Subtotal", 220, 318, 11, MUTED, "Regular")
text(sheet, "Subtotal Val", "Rp 20.500", 292, 316, 15, INK, "Bold")
text(sheet, "Note Label", "CATATAN", 24, 364, 9.5, MUTED, "Bold")
frame(sheet, "Note Box", 24, 382, 342, 42, WHITE, 12, True)
text(sheet, "Note Val", "Less ice, tanpa gula", 38, 396, 11, MUTED, "Regular")
button(sheet, "Add To Cart", 24, 436, 342, 50, BROWN, "Tambah ke Keranjang " + MIDDOT + " Rp 20.500", WHITE, 13)

# 21 Pesanan Dibatalkan
s = screen(1, "Customer - 21 Pesanan Dibatalkan", 2200, 1850, dark=False)
header(s, "Detail Pesanan", "#ORD-20261128-041", dark=False, back=True)
frame(s, "Cancel Banner", 24, 96, 342, 76, RED_SOFT, 16, True)
circle(s, "Cancel Icon", 38, 114, 40, RED)
text(s, "Cancel X", "\u2715", 50, 120, 18, WHITE, "Bold", 18)
text(s, "Cancel Title", "Pesanan dibatalkan", 90, 110, 13.5, RED, "Bold")
text(s, "Cancel Sub", "Dibatalkan kasir 14:52 WIB " + MIDDOT + " stok dikembalikan", 90, 130, 10, RED, "Regular")
card(s, "Detail Card", 24, 186, 342, 210, dark=False)
text(s, "Detail Title", "Rincian Pesanan", 38, 200, 13, INK, "Bold")
kv(s, False, "Order", 38, 226, "Nomor pesanan", "#ORD-20261128-041")
kv(s, False, "Status", 38, 248, "Status", "Dibatalkan", color=RED)
kv(s, False, "Reason", 38, 270, "Alasan", "Pelanggan batal")
kv(s, False, "Pay", 38, 292, "Pembayaran", "Bayar di Kasir")
box(s, "Detail Divider", 38, 316, 314, 1, LINE)
text(s, "Item 1", "2x Kopi Susu Aren (Dingin)", 38, 330, 11, INK, "Regular")
text(s, "Item 1 Val", "Rp 41.000", 296, 330, 11, INK, "SemiBold")
text(s, "Item 2", "1x Croissant Butter", 38, 352, 11, INK, "Regular")
text(s, "Item 2 Val", "Rp 16.000", 306, 352, 11, INK, "SemiBold")
text(s, "Total Lbl", "Total", 38, 374, 12, INK, "Bold")
text(s, "Total Val", "Rp 59.000", 286, 372, 14, INK, "Bold")
frame(s, "Refund Note", 24, 412, 342, 66, ORANGE_SOFT, 14, True)
text(s, "Refund Title", "Dana belum terpotong", 38, 424, 11.5, ORANGE, "Bold")
text(s, "Refund Sub", "Pembayaran tunai di kasir, jadi tidak ada refund.", 38, 444, 10, ORANGE, "Regular")
button(s, "Reorder", 24, 502, 342, 50, BROWN, "Pesan Ulang", WHITE)
button(s, "Back Catalog", 24, 562, 342, 46, WHITE, "Kembali ke Katalog", BROWN, 12)
customer_nav(s, "Pesanan")

# ================================================================== ADMIN
# 11 Tutup Hari & Kas
s = screen(2, "Admin - 11 Tutup Hari & Kas", 1770, 50, dark=True)
header(s, "Tutup Hari Operasi", "Sabtu, 29 November 2026 " + MIDDOT + " shift tutup 22:00", dark=True)
card(s, "Sales Card", 24, 98, 342, 172, dark=True)
text(s, "Sales Title", "RINGKASAN PENJUALAN", 38, 112, 9.5, D_MUTED, "Bold")
text(s, "Sales Value", "Rp 3.450.000", 38, 130, 24, D_INK, "Bold")
kv(s, True, "Hpp", 38, 172, "HPP terjual", "Rp 1.240.000")
kv(s, True, "Gross", 38, 194, "Laba kotor", "Rp 2.210.000")
kv(s, True, "Expense", 38, 216, "Pengeluaran hari ini", "-Rp 320.000", color={"r": 1.0, "g": 0.5412, "b": 0.5020, "a": 1.0})
text(s, "Net Lbl", "Laba bersih", 38, 246, 11, D_MUTED, "Bold")
f = font_for("Bold", 14)
text(s, "Net Val", "Rp 1.890.000", 218, 243, 14, {"r": 0.5059, "g": 0.7804, "b": 0.5176, "a": 1.0}, "Bold", 148)

card(s, "Tx Card", 24, 284, 342, 70, dark=True)
text(s, "Tx Lbl", "Transaksi lunas", 38, 298, 10, D_MUTED, "Regular")
text(s, "Tx Val", "42 pembayaran", 38, 316, 13, D_INK, "Bold")
text(s, "Item Lbl", "Item terjual", 200, 298, 10, D_MUTED, "Regular")
text(s, "Item Val", "87 item", 200, 316, 13, D_INK, "Bold")

frame(s, "Warning", 24, 368, 342, 54, D_ORANGE_BG, 14, True)
text(s, "Warn Title", "3 baris belum punya HPP", 38, 378, 11, {"r": 1.0, "g": 0.7176, "b": 0.3020, "a": 1.0}, "Bold")
text(s, "Warn Sub", "Lengkapi resep sebelum menutup hari", 38, 398, 9.5, {"r": 1.0, "g": 0.8471, "b": 0.6941, "a": 1.0}, "Regular")

card(s, "Expense Card", 24, 432, 342, 158, dark=True)
text(s, "Exp Title", "RINCIAN PENGELUARAN", 38, 446, 9.5, D_MUTED, "Bold")
for i, (label, val) in enumerate([("Gaji shift sore", "Rp 200.000"), ("Listrik & air", "Rp 65.000"), ("Sewa harian", "Rp 55.000")]):
    y = 468 + i * 24
    text(s, f"Exp {i+1}", label, 38, y, 11, D_INK, "Regular")
    fv = font_for("SemiBold", 11)
    text(s, f"Exp {i+1} V", val, 372 - fv.getlength(val) * 1.06, y, 11, D_INK, "SemiBold")
box(s, "Exp Divider", 38, 542, 314, 1, D_LINE)
text(s, "Exp Total", "Total pengeluaran", 38, 554, 11, D_MUTED, "Bold")
text(s, "Exp Total V", "Rp 320.000", 284, 552, 12, D_INK, "Bold")

frame(s, "Lock Note", 24, 602, 342, 38, D_CARD2, 12, True)
text(s, "Lock Txt", "Penutupan tidak bisa diubah setelah disimpan", 38, 613, 9.5, D_MUTED, "Regular", 310)

button(s, "Save Closing", 24, 654, 342, 48, GOLD, "Simpan Penutupan", D_BG)
button(s, "Cancel Closing", 24, 710, 342, 42, D_CARD, "Batal", D_MUTED, 12)
admin_nav(s, "Dasbor")

# 12 Catat Pengeluaran
s = screen(2, "Admin - 12 Catat Pengeluaran", 2200, 50, dark=True)
header(s, "Catat Pengeluaran", "Masuk ke kas hari ini " + MIDDOT + " 29 Nov 2026", dark=True, back=True)
field(s, "Exp Name", 24, 122, 342, "NAMA PENGELUARAN", "Beli susu UHT 12 pcs", dark=True)
field(s, "Exp Amount", 24, 196, 342, "NOMINAL", "Rp 180.000", dark=True)
text(s, "Cat Lbl", "KATEGORI BIAYA", 24, 262, 9.5, D_MUTED, "Bold")
chips = [("Operasional", 92), ("Bahan Baku", 96), ("Gaji", 62), ("Sewa", 64), ("Utilitas", 76)]
x = 24
for i, (label, w) in enumerate(chips):
    if x + w > 372:
        x = 24
    chip(s, f"Cat {i+1}", x, 280 if i < 3 else 316, w, label, GOLD if i == 1 else D_CARD, D_BG if i == 1 else D_INK, 10, 30, active=(i == 1))
    x += w + 8
field(s, "Exp Note", 24, 372, 342, "CATATAN", "Pembelian susu untuk stok bar minggu ini", dark=True, h=64)
frame(s, "Info Box", 24, 456, 342, 44, D_CARD2, 12, True)
text(s, "Info Txt", "Pengeluaran mengurangi laba bersih hari ini", 38, 470, 9.5, D_MUTED, "Regular", 310)
button(s, "Save Expense", 24, 524, 342, 50, GOLD, "Simpan Pengeluaran", D_BG)
admin_nav(s, "Lainnya")

# 13 Laporan Stok & Snapshot
s = screen(2, "Admin - 13 Laporan Stok", 2630, 50, dark=True)
header(s, "Laporan Stok & Snapshot", "01\u201329 November 2026", dark=True, back=True)
frame(s, "Period Box", 24, 100, 342, 44, D_CARD, 12, True)
text(s, "Period Txt", "01 Nov 2026 \u2192 29 Nov 2026", 38, 114, 11, D_INK, "SemiBold")
chip(s, "Load Report", 276, 108, 78, "Muat", GOLD, D_BG, 10, 28, active=True)
card(s, "Stock Value Card", 24, 158, 342, 86, dark=True)
text(s, "SV Lbl", "NILAI STOK AKHIR", 38, 172, 9.5, D_MUTED, "Bold")
text(s, "SV Val", "Rp 4.820.000", 38, 190, 20, D_INK, "Bold")
text(s, "SV Sub", "18 bahan aktif " + MIDDOT + " 6 kategori", 38, 218, 9.5, D_MUTED, "Regular")
for i, (label, val, color) in enumerate([
        ("Pemakaian", "Rp 1.980.000", D_INK),
        ("Terbuang", "Rp 120.000", {"r": 1.0, "g": 0.5412, "b": 0.5020, "a": 1.0}),
        ("Penyesuaian", "Rp 60.000", {"r": 1.0, "g": 0.7176, "b": 0.3020, "a": 1.0})]):
    x = 24 + i * 114
    card(s, f"Metric {i+1}", x, 256, 106, 70, dark=True)
    text(s, f"Metric {i+1} Lbl", label, x + 12, 268, 9, D_MUTED, "Regular")
    text(s, f"Metric {i+1} Val", val, x + 12, 286, 11.5, color, "Bold")
text(s, "Snap Title", "Snapshot tersimpan", 24, 346, 12, D_INK, "Bold")
for i, (code, date, note) in enumerate([
        ("SN-20261129", "29 Nov", "18 bahan " + MIDDOT + " Rp 4.820.000"),
        ("SN-20261122", "22 Nov", "18 bahan " + MIDDOT + " Rp 4.640.000"),
        ("SN-20261115", "15 Nov", "17 bahan " + MIDDOT + " Rp 4.510.000")]):
    y = 370 + i * 66
    card(s, f"Snap {i+1}", 24, y, 342, 56, dark=True)
    text(s, f"Snap {i+1} Code", code, 38, y + 10, 11, D_INK, "Bold")
    text(s, f"Snap {i+1} Meta", f"{date} " + MIDDOT + f" {note}", 38, y + 30, 9.5, D_MUTED, "Regular")
    text(s, f"Snap {i+1} Link", "Lihat", 318, y + 19, 10.5, GOLD, "Bold", 40)
button(s, "Save Snapshot", 24, 586, 342, 48, GOLD, "Simpan Snapshot Baru", D_BG)
admin_nav(s, "Lainnya")

# 14 Ambil Stok Gudang
s = screen(2, "Admin - 14 Ambil Stok Gudang", 3060, 50, dark=True)
header(s, "Ambil Stok dari Gudang", "Gudang besar \u2192 persediaan bar/dapur", dark=True, back=True)
text(s, "Pick Lbl", "PILIH BAHAN", 24, 112, 9.5, D_MUTED, "Bold")
frame(s, "Pick Box", 24, 130, 342, 48, D_CARD, 12, True)
text(s, "Pick Val", "Biji Kopi Arabika House Blend", 38, 145, 11.5, D_INK, "SemiBold")
text(s, "Pick Chev", "\u25BE", 336, 145, 12, D_MUTED, "Bold", 16)
frame(s, "Stock Chip", 24, 192, 342, 40, D_CARD2, 10, True)
text(s, "Stock Txt", "Stok gudang 14 kg " + MIDDOT + " HPP Rp 180.000/kg", 38, 204, 10, D_MUTED, "Regular", 300)
text(s, "Qty Lbl", "JUMLAH DIAMBIL", 24, 258, 9.5, D_MUTED, "Bold")
frame(s, "Qty Box", 24, 276, 190, 46, D_CARD, 12, True)
text(s, "Qty Val", "2", 42, 288, 15, D_INK, "Bold", 20)
text(s, "Unit Kg", "kg", 172, 290, 11, D_MUTED, "SemiBold", 22)
chip(s, "Unit Kg Btn", 226, 284, 64, "kg", GOLD, D_BG, 10, 30, active=True)
chip(s, "Unit Gram Btn", 298, 284, 68, "gram", D_CARD, D_INK, 10, 30)
field(s, "W Note", 24, 360, 342, "CATATAN", "Untuk produksi shift siang", dark=True, h=56)
frame(s, "After Box", 24, 440, 342, 62, D_GREEN_BG, 12, True)
text(s, "After Title", "Setelah diambil", 38, 452, 9.5, {"r": 0.5059, "g": 0.7804, "b": 0.5176, "a": 1.0}, "Bold")
text(s, "After Txt", "Gudang 12 kg " + MIDDOT + " Bar 4.400 gram", 38, 470, 10.5, D_INK, "SemiBold")
button(s, "Confirm Withdraw", 24, 528, 342, 50, GOLD, "Konfirmasi Ambil Stok", D_BG)
admin_nav(s, "Gudang")

# 15 Editor Resep & HPP
s = screen(2, "Admin - 15 Editor Resep & HPP", 50, 950, dark=True)
header(s, "Resep & HPP", "Kopi Susu Aren " + MIDDOT + " harga jual Rp 18.000", dark=True, back=True)
card(s, "Margin Card", 24, 100, 342, 84, dark=True)
text(s, "Mc Lbl", "HPP PER CUP", 38, 114, 9, D_MUTED, "Bold")
text(s, "Mc Val", "Rp 7.210", 38, 130, 19, D_INK, "Bold")
text(s, "Margin Lbl", "Margin kotor", 214, 114, 9, D_MUTED, "Bold")
text(s, "Margin Val", "60,0%", 214, 130, 16, {"r": 0.5059, "g": 0.7804, "b": 0.5176, "a": 1.0}, "Bold")
text(s, "Margin Sub", "Laba Rp 10.790 / cup", 38, 160, 9, D_MUTED, "Regular")
text(s, "Ing Title", "Bahan resep", 24, 202, 12, D_INK, "Bold")
rows = [("Biji Kopi Espresso", "18 g", "Rp 3.240"), ("Susu Fresh Milk", "120 ml", "Rp 2.520"),
        ("Sirup Gula Aren", "25 ml", "Rp 1.000"), ("Cup + Sedotan", "1 set", "Rp 450")]
for i, (nm, qty, cost) in enumerate(rows):
    y = 226 + i * 62
    card(s, f"R{i+1}", 24, y, 342, 54, dark=True)
    text(s, f"R{i+1} Name", nm, 38, y + 9, 11, D_INK, "SemiBold")
    text(s, f"R{i+1} Qty", f"{qty} " + MIDDOT + f" {cost}", 38, y + 28, 9.5, D_MUTED, "Regular")
    text(s, f"R{i+1} Edit", "Ubah", 312, y + 17, 10, GOLD, "Bold", 36)
frame(s, "Add Row", 24, 484, 342, 40, None, 12)
text(s, "Add Txt", "+ Tambah bahan", 140, 494, 11, GOLD, "Bold", 130)
frame(s, "Resep Warning", 24, 540, 342, 46, D_ORANGE_BG, 12, True)
text(s, "Resep Warn Txt", "2 bahan belum verifikasi harga " + MIDDOT + " cek mutasi pembelian", 38, 555, 9.5, {"r": 1.0, "g": 0.8471, "b": 0.6941, "a": 1.0}, "Regular", 310)
button(s, "Save Recipe", 24, 604, 342, 48, GOLD, "Simpan Resep", D_BG)
button(s, "Validate Recipe", 24, 662, 342, 44, D_CARD, "Validasi Resep", D_MUTED, 12)
admin_nav(s, "Lainnya")

# 16 Hitung Stock Opname
s = screen(2, "Admin - 16 Hitung Stock Opname", 480, 950, dark=True)
header(s, "Hitung Stok", "Sesi OPN-20261129-01 " + MIDDOT + " 6 dari 18 bahan", dark=True, back=True)
frame(s, "Progress Track", 24, 100, 342, 8, D_CARD2, 4)
box(s, "Progress Fill", 24, 100, 114, 8, GOLD, 4)
text(s, "Progress Txt", "Dihitung oleh Doni " + MIDDOT + " area bar", 24, 116, 9.5, D_MUTED, "Regular")
rows = [("Biji Kopi Arabika", "14 kg", "13,45", "-0,55 kg", RED_SOFT, {"r": 1.0, "g": 0.5412, "b": 0.5020, "a": 1.0}),
        ("Cup Premium 16oz", "120 pcs", "118", "-2 pcs", RED_SOFT, {"r": 1.0, "g": 0.5412, "b": 0.5020, "a": 1.0}),
        ("Susu Fresh Milk", "8.000 ml", "8.000", "0", D_GREEN_BG, {"r": 0.5059, "g": 0.7804, "b": 0.5176, "a": 1.0})]
for i, (nm, sysv, phys, diff, bg, fg) in enumerate(rows):
    y = 144 + i * 96
    card(s, f"Op{i+1}", 24, y, 342, 88, dark=True)
    text(s, f"Op{i+1} Name", nm, 38, y + 10, 11.5, D_INK, "SemiBold")
    text(s, f"Op{i+1} Sys", f"Sistem {sysv}", 38, y + 30, 9.5, D_MUTED, "Regular")
    frame(s, f"Op{i+1} Input", 38, y + 48, 120, 30, D_CARD2, 8, True)
    text(s, f"Op{i+1} Phys", phys, 50, y + 55, 11, D_INK, "Bold", 90)
    frame(s, f"Op{i+1} Diff", 252, y + 50, 86, 26, bg, 8, True)
    fw = font_for("Bold", 9.5)
    text(s, f"Op{i+1} Diff Txt", "Selisih " + diff, 258, y + 56, 9.5, fg, "Bold", 76)
    text(s, f"Op{i+1} Hpp", "HPP 2.520/kg", 172, y + 55, 9, D_MUTED, "Regular", 76)
field(s, "Opname Note", 24, 444, 342, "CATATAN SESI", "Selisih karena tumpahan saat kalibrasi grinder", dark=True, h=52)
frame(s, "Opname Lock", 24, 516, 342, 40, D_CARD2, 12, True)
text(s, "Opname Lock Txt", "Stok sistem tidak berubah sampai disetujui", 38, 529, 9.5, D_MUTED, "Regular", 310)
button(s, "Submit Opname", 24, 572, 342, 48, GOLD, "Simpan & Ajukan", D_BG)
button(s, "Cancel Opname", 24, 630, 342, 44, D_CARD, "Batalkan Sesi", D_MUTED, 12)
admin_nav(s, "Lainnya")

# 17 Buat Akun Staf
s = screen(2, "Admin - 17 Buat Akun Staf", 910, 950, dark=True)
header(s, "Buat Akun Karyawan", "Akun staf dibuat oleh Admin Utama", dark=True, back=True)
field(s, "Staff Name", 24, 122, 342, "NAMA LENGKAP", "Sari Wulandari", dark=True)
field(s, "Staff Email", 24, 196, 342, "EMAIL", "sari@kopiai.id", dark=True)
field(s, "Staff Phone", 24, 270, 342, "NOMOR HP", "0813-9900-1122", dark=True, hint="Email atau nomor HP wajib diisi salah satu")
field(s, "Staff Pass", 24, 368, 342, "KATA SANDI", "••••••••", dark=True)
box(s, "Pass Strength 1", 24, 420, 100, 4, {"r": 0.5059, "g": 0.7804, "b": 0.5176, "a": 1.0}, 2)
box(s, "Pass Strength 2", 130, 420, 100, 4, {"r": 0.5059, "g": 0.7804, "b": 0.5176, "a": 1.0}, 2)
box(s, "Pass Strength 3", 236, 420, 130, 4, D_CARD2, 2)
text(s, "Pass Hint", "Kuat " + MIDDOT + " minimal 8 karakter", 24, 428, 9, D_MUTED, "Regular")
text(s, "Role Lbl", "AKSES PERAN", 24, 460, 9.5, D_MUTED, "Bold")
roles = [("Kasir", 62), ("Waiters", 68), ("Barista", 70), ("Koki", 52), ("Supervisor", 82)]
x = 24
for i, (label, w) in enumerate(roles):
    if x + w > 372:
        x = 24
    chip(s, f"Role {i+1}", x, 478 if i < 4 else 514, w, label, GOLD if i == 0 else D_CARD, D_BG if i == 0 else D_INK, 10, 30, active=(i == 0))
    x += w + 8
frame(s, "Duty Row", 24, 570, 342, 50, D_CARD, 12, True)
text(s, "Duty Lbl", "Tandai bertugas hari ini", 38, 584, 10.5, D_INK, "SemiBold")
text(s, "Duty Sub", "Bisa diubah lagi di menu Tim & Karyawan", 38, 602, 9, D_MUTED, "Regular")
frame(s, "Duty Switch", 306, 582, 44, 26, GOLD, 13, True)
circle(s, "Duty Knob", 328, 585, 20, D_BG)
button(s, "Create Staff", 24, 640, 342, 50, GOLD, "Buat Akun Karyawan", D_BG)
admin_nav(s, "Lainnya")

# ================================================================== KASIR
# 10 Batalkan Pesanan
s = screen(3, "Kasir - 10 Batalkan Pesanan", 1770, 950, dark=True)
header(s, "Batalkan Pesanan", "#ORD-20261128-042 " + MIDDOT + " Meja 04", dark=True, back=True)
card(s, "Order Summary", 24, 100, 342, 118, dark=True)
text(s, "OS Title", "Ahmad Fauzi " + MIDDOT + " Dine-In Meja 04", 38, 114, 11.5, D_INK, "Bold")
frame(s, "OS Status", 268, 112, 84, 22, D_ORANGE_BG, 11, True)
text(s, "OS Status Txt", "BELUM BAYAR", 275, 117, 8, {"r": 1.0, "g": 0.7176, "b": 0.3020, "a": 1.0}, "Bold", 70)
text(s, "OS Items", "2x Kopi Susu Aren, 1x Croissant Butter", 38, 138, 10, D_MUTED, "Regular")
kv(s, True, "OS Total", 38, 162, "Total tagihan", "Rp 59.000", bold=True)
frame(s, "Warn Box", 24, 232, 342, 62, D_ORANGE_BG, 14, True)
text(s, "Warn Title", "Pesanan belum diproses", 38, 244, 10.5, {"r": 1.0, "g": 0.7176, "b": 0.3020, "a": 1.0}, "Bold")
text(s, "Warn Sub", "Stok dan bahan akan dikembalikan otomatis", 38, 262, 9.5, {"r": 1.0, "g": 0.8471, "b": 0.6941, "a": 1.0}, "Regular")
text(s, "Reason Lbl", "ALASAN PEMBATALAN", 24, 312, 9.5, D_MUTED, "Bold")
reasons = [("Salah input", 104), ("Pelanggan batal", 122), ("Stok habis", 94), ("Lainnya", 84)]
x = 24
for i, (label, w) in enumerate(reasons):
    if x + w > 372:
        x = 24
    chip(s, f"Reason {i+1}", x, 330 if i < 3 else 366, w, label, GOLD if i == 1 else D_CARD, D_BG if i == 1 else D_INK, 10, 30, active=(i == 1))
    x += w + 8
field(s, "Reason Note", 24, 424, 342, "CATATAN UNTUK AUDIT", "Pelanggan membatalkan sebelum dibayar", dark=True, h=56)
frame(s, "Audit Note", 24, 504, 342, 40, D_CARD2, 12, True)
text(s, "Audit Txt", "Pembatalan tercatat dengan nama kasir & waktu", 38, 517, 9.5, D_MUTED, "Regular", 310)
button(s, "Confirm Cancel", 24, 564, 342, 50, RED, "Batalkan Pesanan", WHITE)
button(s, "Keep Order", 24, 624, 342, 44, D_CARD, "Kembali", D_MUTED, 12)
admin_nav(s, "Pesanan")

doc.save(OUT)
print("saved", OUT, "screens:", len(doc.screens()))
