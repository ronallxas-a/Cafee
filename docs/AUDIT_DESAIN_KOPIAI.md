# Audit Desain — KopiAI (`Desaint_FigCraft_Aplikasi.figcraft`)

Tanggal audit: 29 Nov 2026 · File: `D:\TUGAS-KULIAH\AplikasiMobile\Desaint_FigCraft_Aplikasi.figcraft` (198.437 byte, format FigCraft v1, isi `document.json` + `thumbnail.png`)

> **Status 29 Nov 2026 — sudah dikerjakan sampai versi v3.**
> File final: `docs/KopiAI_Redesign_v3.figcraft` (234.172 byte, **8 halaman, 56 layar**) dan disalin ke
> `D:\TUGAS-KULIAH\AplikasiMobile\Desaint_FigCraft_Aplikasi.figcraft` (backup asli:
> `Desaint_FigCraft_Aplikasi.backup.figcraft`). Preview: `docs/preview_v3/` (8 halaman + 18 layar detail).
> Rincian ada di bagian **“Perbaikan yang sudah dikerjakan”** (tahap 1) dan **“Tahap 2 — desain dari kode aplikasi”**.
> Temuan audit di bawah tetap dipertahankan sebagai catatan agar sisa pekerjaan masih terlacak.

## Ringkasan isi file

| Item | Jumlah (audit awal) | v2 | v3 (final) |
|---|---|---|---|
| Halaman | 6 | 6 | **8** (+Komponen & State, +Alur & Peran) |
| Layar (frame 390×844) | 38 | 46 | **56** |
| Node total | 1.925 | 2.246 | **3.029** |
| Komponen / varian / style / variabel | 0 / 0 / 0 / 0 | 0 / 0 / 0 / 0 | 0 / 0 / 0 / 0 (spesifikasi kini terdokumentasi, belum jadi komponen) |
| Prototype link (flow) | 0 | 0 | 0 (peta alur digambar manual di halaman 8) |
| Gambar (image fill) | 0 | 0 | 0 |
| Warna unik dipakai | 90 | 96 | 112 |
| Ukuran font dipakai | 27 (8–80 px) | 30 | 32 |
| Teks < 10 px | 162 node | 170 node | 214 node |
| Node teks berisi emoji sebagai ikon | 185 | 300 | 386 |

Yang sudah bagus: cakupan 7 peran lengkap (Pelanggan, Kasir, Waiters, Barista, Koki, Supervisor, Admin), ada halaman token, palet kopi konsisten, dan layar-layar baru (notifikasi, live alert, menu lainnya) sudah memakai pola app bar + bell + role pill yang rapi.

---

## Perbaikan yang sudah dikerjakan

**1. Semua teks yang terpotong / meluber sudah dirapikan.**
Setiap blok teks di 46 layar kini diukur lalu disesuaikan otomatis: kotak dilebarkan bila ada ruang, teks panjang di-*wrap*, nilai rata kanan digeser tanpa mengubah ukuran font, dan tidak ada kotak teks yang keluar dari kartunya. Contoh yang tadinya rusak: bar “2 menu · Rp 41.000” di Katalog, rincian item di Cart/Checkout, 3 kartu riwayat pesanan, stepper status, log gudang di Admin 03, dan catatan dapur di Koki 06.

**2. Brand diseragamkan.**
Lima ejaan (`KopiAI`, `KOPIAI`, `Kopi A/I`, `Coffee A/I`, `KOPIAI ADMIN`) kini satu: **Kopi A/I** — termasuk judul halaman design system (`KOPI A/I DESIGN SYSTEM & TOKENS`) dan teks rekening (`a/n Kopi A/I Official`).

**3. Navigasi pelanggan jadi satu pola.**
Semua layar pelanggan memakai 5 tab yang sama — **Beranda · Favorit · Keranjang · Pesanan · Akun** — dengan indikator aktif. Layar Favorit tidak lagi “yatim” karena punya tab sendiri.

**4. Navigasi admin diringkas 6 → 5 tab.**
**Dasbor · Menu · Pesanan · Gudang · Lainnya**. Tab Opname dipindah ke menu Lainnya (yang memang sudah memuat 8 modul), sesuai batas 5 destinasi Material.

**5. Angka & nomor pesanan konsisten.**
Baris voucher yang membuat checkout terhitung Rp 54.000 dihapus, jadi seluruh alur memakai **Rp 59.000** (keranjang → checkout → pembayaran → notifikasi → detail → kasir). Nomor pesanan satu format: **#ORD-20261128-042**, tanggal aktif 28 Nov 2026.

**6. Tombol bayar tidak lagi bertentangan dengan aturan bisnis.**
“Saya Sudah Melakukan Pembayaran” → **“Cek Status Pembayaran”**, sejalan dengan `KONSEP_APLIKASI.md` §4 (status bayar tidak boleh dipercaya dari sisi pelanggan).

**7. Layar status pesanan dirapikan.**
Ruang kosong ±60 px di kartu status diisi **estimasi siap (15:05 WIB)** dan **barista (Doni · Meja 04)**, sehingga kartu tidak lagi terlihat menggantung.

**8. Delapan layar state baru (Customer 12–19).**

| Layar | Isi |
|---|---|
| 12 Keranjang Kosong | ikon, judul, penjelasan, CTA “Jelajahi Menu”, 2 kartu “Sering dipesan” |
| 13 Favorit Kosong | plus panduan 3 langkah cara menyimpan favorit |
| 14 Riwayat Kosong | filter tab (0 pesanan) + CTA “Pesan Sekarang” |
| 15 Hasil Pencarian | query, jumlah hasil, 3 kartu hasil + tombol tambah |
| 16 Pencarian Kosong | saran kata kunci + chip kategori |
| 17 Memuat Katalog | skeleton search, filter, dan 6 kartu menu |
| 18 Pembayaran Kedaluwarsa | ikon gagal, ringkasan pesanan, status “Dibatalkan · stok kembali” |
| 19 Koneksi Terputus | status “Menunggu koneksi”, CTA “Coba Lagi”, catatan offline |

**Yang belum dikerjakan (sisa pekerjaan):** token warna/tipe nyata di halaman design system, komponen + varian, penggantian emoji menjadi ikon vektor, penaikan teks 8–9 px, target sentuh 48 dp, perbaikan 4 pasangan warna kontras rendah, prototype link antar layar, layout tablet, serta penyatuan header lama (33 layar) ke pola `AppHeader`.

---

## Tahap 2 — desain dari kode aplikasi

Setelah membaca `MainActivity.kt` (8.307 baris), `ApiClient.kt` (73 endpoint), `OrderNotificationCenter.kt`, `routes/api.php` (100+ route) dan `schema_mysql.sql`, ada 10 layar yang fiturnya sudah jalan di aplikasi tetapi belum punya desain. Semuanya sudah dibuat dan memakai data nyata dari API.

| Layar | Sumber fitur di kode | Isi desain |
|---|---|---|
| Customer 20 Opsi Menu (Sheet) | `MenuOptionsDialog` (suhu, cup, catatan, qty) | bottom sheet dengan 2 pilihan suhu, 2 jenis cup, counter, subtotal langsung berubah |
| Customer 21 Pesanan Dibatalkan | `OrderCancelRequest(note)` + status `cancelled` | banner merah, alasan, rincian nota, catatan “dana belum terpotong” |
| Admin 11 Tutup Hari & Kas | `POST /admin/daily-closing` | ringkasan penjualan/HPP/laba bersih, peringatan baris tanpa HPP, rincian pengeluaran, tombol simpan |
| Admin 12 Catat Pengeluaran | `ExpenseCreateRequest(title, amount, category, note)` | form nama, nominal, 6 kategori biaya, catatan |
| Admin 13 Laporan Stok & Snapshot | `GET /admin/inventory-report` + snapshots | nilai stok, pemakaian/terbuang/penyesuaian, 3 snapshot tersimpan |
| Admin 14 Ambil Stok Gudang | `POST /admin/warehouse-items/{id}/withdraw` | pilih bahan, stok gudang, qty + satuan, pratinjau stok setelah ambil |
| Admin 15 Editor Resep & HPP | `PUT /admin/menu-items/{id}/recipe` | HPP per cup, margin, 4 baris bahan, peringatan harga belum diverifikasi, validasi resep |
| Admin 16 Hitung Stock Opname | `PATCH /stock-opnames/{id}/details/{id}` | progres sesi, 3 baris hitung (sistem vs fisik), selisih berwarna, catatan, ajukan |
| Admin 17 Buat Akun Staf | `StaffCreateRequest(name, email, phone, password, role)` | form lengkap, indikator kekuatan sandi, pemilih peran, toggle on-duty |
| Kasir 10 Batalkan Pesanan | `POST /cashier/orders/{n}/cancel` | ringkasan pesanan, peringatan stok dikembalikan, alasan wajib, catatan audit |

Dua halaman baru juga ditambahkan:

**Halaman 7 — 🧩 Komponen & State.** Enam bagian: tombol (primary, secondary, ghost, danger, disabled, loading), input (default, fokus, error, disabled), chip & tab, delapan status pesanan dari API (`unpaid → paid → received → cooking → ready → completed`, plus `cancelled` & `refunded`), navigasi dengan badge, overlay (dialog, sheet, toast sukses/gagal/peringatan), state kosong/memuat/error, dan kartu spesifikasi cepat (radius, spacing, skala tipe, target sentuh, kontras).

**Halaman 8 — 🔁 Alur, Status & Peran.** Lima jalur alur (auth & peran, pesanan pelanggan, batal/refund, stock opname, tutup hari) plus matriks 7 peran × 5 tab yang diambil langsung dari `navItems` di `MainActivity`.

---

## P0 — Yang paling kurang (menghambat demo & penilaian)

### 1. Hanya ada "happy path", tidak ada state alternatif
Tidak ada satu pun layar untuk kondisi kosong, memuat, gagal, atau offline. Padahal state inilah yang membedakan mockup "gambar" dengan desain aplikasi.

Minimal yang perlu dibuat:
- Keranjang kosong, Favorit kosong, Riwayat pesanan kosong, Pencarian tanpa hasil.
- Loading/skeleton untuk katalog, riwayat, dan dashboard (sekarang grafik & kartu langsung terisi).
- Gagal bayar, pembayaran kedaluwarsa (countdown di layar 07 sudah ada, layar hasilnya belum), pesanan dibatalkan/refund.
- Error koneksi + tombol "Coba lagi" (konsep aplikasi di `KONSEP_APLIKASI.md` §7 sudah menyebut pengujian koneksi putus, tapi desainnya belum ada).
- Dialog konfirmasi untuk aksi destruktif (batal pesanan, tolak opname, hapus menu) — sekarang hanya tombol.

### 2. Alur Cart → Checkout → Pembayaran tumpang tindih dan saling bertentangan
- `Customer - 05 Cart / Keranjang` sudah memuat metode pembayaran, nomor meja, ringkasan biaya, dan CTA "Konfirmasi & Buat Pesanan" — isinya 80% sama dengan `06 Checkout`.
- `06 Checkout` mengulang ringkasan + metode bayar, lalu `07 Pembayaran` mengulang total lagi.
- Layar 07 memakai tombol **"Saya Sudah Melakukan Pembayaran"**, padahal `KONSEP_APLIKASI.md` §4 secara eksplisit melarang: *"Jangan mempercayai tombol 'saya sudah bayar' dari aplikasi pelanggan sebagai bukti pembayaran."* Desain dan dokumen konsep bertabrakan.
- Belum ada layar QR QRIS (07 hanya menampilkan pilihan metode + instruksi transfer manual), padahal QRIS disebut di konsep.

Rekomendasi: 1 layar Keranjang (hanya item + subtotal) → 1 layar Checkout (dine-in/takeaway, meja, voucher, metode bayar, ringkasan) → 1 layar Pembayaran (QR/instruksi + countdown) → 1 layar Hasil (sukses/gagal/kedaluwarsa).

### 3. Layar yang belum ada (padahal UI-nya sudah "menjanjikan")
Banyak elemen di desain mengarah ke layar yang tidak pernah digambar:

| Pemicu di desain | Layar yang belum ada |
|---|---|
| Search bar Home & Katalog | Hasil pencarian + filter lanjutan + "tanpa hasil" |
| Baris "Pusat Bantuan", "Syarat Layanan & Kebijakan Privasi" di Profil | Layar bantuan/FAQ, kebijakan privasi |
| 185 Poin + "15 poin lagi untuk 1 cup" | Tukar poin / katalog reward |
| Tombol "Tutup Hari Operasi" di dashboard | Layar tutup shift + rekonsiliasi kas |
| Kartu grafik di dashboard | Laporan penjualan detail per periode/metode bayar |
| "Voucher Kedai −Rp 5.000" di checkout | Input/pilih voucher, detail promo |
| Restok & opname | Layar detail persetujuan (per item, alasan, selisih) — sekarang hanya kartu daftar |
| Kasir "SUDAH BAYAR" | Struk/nota + preview cetak + uang diterima/kembalian |
| Notifikasi (bell) | Preferensi notifikasi (suara/TTS per kategori) |
| Dine-in "Meja 04" | Scan QR meja (opsional, tapi umum di aplikasi kafe) |
| Login/Daftar | Lupa kata sandi, verifikasi OTP/email, edit profil |

Juga tidak ada **splash screen / onboarding**, padahal di kode aplikasi sudah ada `CoffeeSplashScreen.kt`.

### 4. Teks terpotong / bertabrakan (terlihat di render preview)
- `Customer - 01 Home`: judul promo "Waktunya Rehat Sejenak ☕" keluar dari banner.
- `Customer - 02 Katalog`: teks "2 Menu di Keranjang · Total Rp 41.000" menabrak tombol "Buka Keranjang".
- `Customer - 05 Cart` & `06 Checkout`: baris item terpotong ("… Pro 41.000 ▸ 1x Croiss…").
- `Customer - 08 Riwayat`: kartu melebar melewati tepi layar; badge status "MENUNGGU BAYAR" terdorong keluar.
- `Customer - 09 Detail Pesanan`: stepper status berdesakan ("Diterima ● Disiapkan ● Dalam Perjalanan ● Selesai" dalam satu baris), nomor order menabrak badge.
- `Admin - 01 Dashboard`: label grafik saling menumpuk ("Penjualan Rp 18.250.000 / HPP Rp 9.840.000 / Estimasi Laba…").
- `Admin - 06`: "Status Menunggu P…" terpotong; baris jadwal staf terpotong.
- `Kasir - 01`, `Koki - 06`, `Waiters - 05`: baris item terpotong "… ▸ 1x Croissant".

Ini keluhan pertama yang akan dilihat dosen/user saat dibuka: teks yang dipotong terlihat seperti bug.

### 5. Navigasi tidak konsisten, satu layar jadi yatim
- Pelanggan punya **dua model nav**: 5 tab (`Home / Favorite / Cart / Orders / Profile`) di layar lama, dan 4 tab (`Home / Keranjang / Pesanan / Akun`) di layar notifikasi yang baru.
- Akibatnya `Customer - 04 Favorite` tidak punya pintu masuk di model 4-tab — layar itu tidak bisa dijangkau.
- Admin memakai **6 tab** (`Dasbor, Menu, Pesanan, Gudang, Opname, Lainnya`) sekaligus punya drawer "Lainnya" berisi 8 modul → dua mekanisme navigasi untuk tujuan yang sama. Material menyarankan maksimal 5 destinasi.
- Tiap peran punya set tab berbeda tanpa dokumentasi arsitektur informasi: Kasir 5 tab, Supervisor 5 dengan label berbeda, Barista/Koki/Waiters 4 tab.
- Tidak ada layar "pilih peran"/switch peran setelah login staf (hanya ada daftar 7 peran di Auth 04).

---

## P1 — Inkonsistensi yang bikin desain terasa "gabungan beberapa versi"

1. **Dua sistem header.** Hanya 5 layar terbaru (`Customer 11`, `Admin 09`, `Admin 10`, `Kasir 09`, `Supervisor 04`) memakai `AppHeader` dengan bell + role pill. 33 layar lain memakai header buatan sendiri dengan nama berbeda-beda (`Kasir Header Box`, `Barista Header`, `A7 Header`, `Sup2 Header`, `Login Header`, …).
2. **Nama brand 5 ejaan:** `KopiAI`, `KOPIAI`, `Kopi A/I`, `Coffee A/I`, `KOPIAI ADMIN`. Di satu layar tertulis "Coffee A/I", di layar lain "KopiAI".
3. **Bahasa campur** dalam satu aplikasi: `Home/Favorite/Cart/Orders/Profile` vs `Beranda/Keranjang/Pesanan/Akun`; `Dasbor` vs `Dashboard`; `Add` vs `Tambah`.
4. **Angka tidak nyambung antar layar.** Pesanan yang sama tampil Rp 59.000 di keranjang, Rp 54.000 di checkout & pembayaran, lalu Rp 59.000 lagi di notifikasi sukses. Nomor order punya 3 format: `#ORD-20261105-042`, `#ORD-20261116-042`, `#ORD-20261128-042`.
5. **Data dummy janggal.** `Admin 07` menggabungkan dua orang dalam satu baris ("Bagas · Waiters & Chef Joko · Koki"), jumlah "6 AKUN STAF" tidak cocok dengan daftar yang ditampilkan, dan ada label "Pass: ••••••••" di daftar staf.
6. **Layar kembar/legacy.** `Admin - 05 Stock Opname (Legacy)` adalah duplikat alur `Supervisor - 01`, dan persetujuan restok muncul di dua tempat (`Admin 08` dan alur Supervisor) tanpa kejelasan siapa pemiliknya.
7. **Catatan implementasi bocor ke UI.** Teks "Matriks 7 Peran Kopi A/I (Sesuai Kode Aplikasi)" dan "Jendela navigasi operasional…" adalah catatan desainer, bukan copy untuk pengguna.

---

## P2 — "Design system" belum jadi sistem

Halaman 1 baru berupa **poster token**, bukan design system yang bisa dipakai:

| Yang diklaim di halaman token | Kenyataan di 38 layar |
|---|---|
| 8 warna | 90 warna unik dipakai |
| 4 ukuran teks (24/18/14/12) | 27 ukuran (8–80 px), body nyata 9–11 px |
| Tidak ada token radius | 20+ nilai radius berbeda (2, 3, 6, 8, 9, 10, 11, 12, 14, 16, 18, 19, 20, 22, 24, 26, 28) |
| Tidak ada spacing/grid/elevation | Padding dan gap bervariasi tanpa skala |

Selain itu:
- **0 komponen, 0 varian, 0 style, 0 variabel.** Semua 1.925 node digambar ulang per layar. Konsekuensinya sudah terlihat: header 2 versi, nav 3+ versi, tombol beda radius/tinggi.
- **Tidak ada state komponen**: hanya 3 tombol + 4 chip dalam kondisi default. Belum ada pressed, disabled, loading, focus, error field, selected/unselected yang konsisten.
- **Dark theme tidak terdokumentasi.** Admin/staf memakai tema gelap (card `#2B1C13`, `#1D3A21`, `#4A2C10`) yang tidak ada di palet halaman token.
- **Tidak ada spesifikasi ikon**: hanya daftar nama ikon, tanpa ukuran, stroke, atau aturan warna.
- **Tidak ada panduan gambar/foto**: 0 image fill, semua produk memakai emoji ☕ 🍵 🥐 — tidak ada rasio foto, placeholder, atau state gambar gagal dimuat.

---

## P3 — Aksesibilitas & kekhasan Android

- **162 teks berukuran 8–9 px** (setara ~8–9 sp). Di layar 390 dp itu terlalu kecil; batas nyaman Android 12 sp, dan caption sekunder minimal 11–12 sp.
- **Target sentuh di bawah 44–48 dp**, misalnya chip 30–32 dp, badge 16–26 dp, input 28–32 dp, counter jumlah 30 dp, tombol restok 30 dp. Di preview sudah terlihat ada tombol yang lebih kecil dari jempol.
- **185 node memakai karakter/emoji sebagai ikon**: `♙` untuk Akun, `▤` Pesanan, `▦` Gudang, `⌂` Dasbor, `⋯` Lainnya. Ini bukan ikon vektor: tidak bisa di-tint, rendering beda antar perangkat, dan TalkBack akan membacanya "pion catur"/"kotak" — bukan "Akun".
- **Kontras di bawah WCAG AA** pada beberapa pasangan yang dipakai untuk teks kecil:
  - `#E65100` di atas `#FFF3E0` = **3,46:1** (badge "MENUNGGU")
  - `#A8794E` di atas `#FFF9F2` = **3,65:1**
  - Putih di atas `#A8794E` = **3,81:1** (tombol "+ Tambah")
  - `#BDBDBD` di atas `#FFF9F2` = **1,8:1** (label stepper non-aktif)
- **Tidak ada penanganan font scale / dynamic type.** Semua chip dan pill tinggi tetap (22–32 dp) dengan teks 10–11 px; saat ukuran font sistem diperbesar 1,3×, teks akan terpotong.
- **Tidak ada status bar / navigation bar sistem** di frame 390×844, jadi belum ada spesifikasi safe area, edge-to-edge, atau perilaku keyboard saat form dibuka (login, daftar, checkout).

---

## P4 — Handoff & kesiapan produksi

- **0 prototype link.** Semua halaman `flows: []`, jadi desain tidak bisa diklik dari Welcome → pesan → bayar. Untuk tugas UI/UX, ini biasanya dinilai.
- **Tidak ada diagram alur / user journey** sebagai pelengkap 38 layar.
- **Hanya satu ukuran perangkat** (390×844). Kasir, dapur, dan dashboard admin realistis dipakai di tablet/landscape — belum ada satu pun layout alternatif.
- **Animasi tidak dispesifikasi** meski ada layar "Animasi Pembayaran" (durasi, easing, trigger tidak ditulis).
- **File ganda tanpa sumber kebenaran**: `Desaint_FigCraft_Aplikasi.figcraft`, `docs/KopiAI_Redesign.figcraft` (198.427 B), `docs/KopiAI_Redesign_Complete.figcraft` (198.430 B), dan `.bak` (116.439 B). Tiga versi "final" dengan ukuran berbeda.
- **Preview tidak sinkron dengan file**: `preview_02_customer.png` dan `preview_03_admin.png` dibuat 5 Nov, sedangkan file terakhir 28 Nov (ada 4 layar admin baru yang belum masuk preview).

---

## Urutan perbaikan yang disarankan

**Hari 1 — dampak terbesar, cepat**
1. Perbaiki 8 teks yang terpotong (P0 no. 4) — ini yang paling kelihatan.
2. Satukan brand jadi satu ejaan (`Kopi A/I` atau `KopiAI`) dan satu pola app bar.
3. Putuskan satu model nav pelanggan (4 atau 5 tab) lalu rapikan layar Favorit.
4. Perbaiki angka pesanan (59.000 vs 54.000) dan format nomor order/tanggal.

**Hari 2–3 — kelengkapan**
5. Buat 6 state kosong + 1 loading + 1 error koneksi + 2 hasil pembayaran (gagal/kedaluwarsa).
6. Sederhanakan alur cart → checkout → bayar → hasil; hapus tombol "Saya sudah bayar", ganti "Cek Status Pembayaran".
7. Tambah layar: hasil pencarian, detail persetujuan opname/restok, struk kasir, tutup shift, tukar poin.

**Minggu berikutnya — sistem**
8. Ubah token poster menjadi token nyata: 8–12 warna semantik, 6–7 ukuran teks, 4 radius, skala spacing 4/8/12/16/24, dan dokumentasikan tema gelap.
9. Buat 10–12 komponen dengan varian (default/pressed/disabled/loading/error) dan pakai di semua layar.
10. Naikkan teks minimum ke 11–12 sp, target sentuh ke 48 dp, ganti semua emoji ikon dengan ikon vektor, dan perbaiki 4 pasangan warna berkontras rendah.
11. Tambah prototype link antar layar utama + layout tablet untuk kasir/dapur.

---

## Lampiran — daftar layar

**Customer (21):** 01 Home, 02 Katalog, 03 Detail Produk, 04 Favorite, 05 Cart, 06 Checkout, 07 Pembayaran, 08 Riwayat Pesanan, 09 Detail Pesanan, 10 Profile, 11 Notifikasi & Animasi Pembayaran, 12 Keranjang Kosong, 13 Favorit Kosong, 14 Riwayat Kosong, 15 Hasil Pencarian, 16 Pencarian Kosong, 17 Memuat Katalog, 18 Pembayaran Kedaluwarsa, 19 Koneksi Terputus, 20 Opsi Menu (Sheet), 21 Pesanan Dibatalkan

**Admin (17):** 01 Dashboard & Finance, 02 Menu & Category, 03 Stok Gudang, 04 Resep & HPP, 05 Stock Opname (Legacy), 06 Daftar Pembelian & Transfer, 07 Staf & Jadwal Shift, 08 Pesanan & Review Restok, 09 Menu Lainnya, 10 Pusat Notifikasi, 11 Tutup Hari & Kas, 12 Catat Pengeluaran, 13 Laporan Stok, 14 Ambil Stok Gudang, 15 Editor Resep & HPP, 16 Hitung Stock Opname, 17 Buat Akun Staf

**Kasir & Staf (10):** 01 Antrean Transaksi, 02 POS Walk-in, 03 Pantau Stok & Restok, 04 Barista, 05 Waiters, 06 Koki, 07 Input Pesanan Meja, 08 Produksi Bahan, 09 Live Order Alert, 10 Batalkan Pesanan

**Auth (4):** 01 Welcome, 02 Masuk, 03 Daftar, 04 Profil & Portal 7 Peran

**Supervisor (4):** 01 Audit & Approval Opname, 02 Laporan & Ambil Gudang, 03 Riwayat Mutasi Stok, 04 Pusat Notifikasi

**Halaman dokumentasi:** 7 Komponen & State (tombol, input, chip, 8 status, nav+badge, overlay, state kosong/memuat/error, spesifikasi cepat) · 8 Alur, Status & Peran (5 jalur alur + matriks 7 peran).
