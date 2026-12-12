# Konsep Aplikasi Pemesanan Cafe/Warkop — Kopi A/I

## 1. Tujuan

Membantu pelanggan melihat menu, membuat pesanan, memilih cara penyajian, membayar, dan melacak status pesanan dari ponsel Android. Pengguna dapat memesan sebagai tamu; login hanya diperlukan untuk fitur akun atau personalisasi lanjutan.

## 2. Peran pengguna

### Pelanggan
- Menelusuri, mencari, dan memfilter menu.
- Melihat harga, deskripsi, kategori, ketersediaan, dan menu favorit.
- Menambah/mengurangi jumlah item, menghapus item, dan menulis catatan pesanan.
- Memilih makan di tempat atau take away.
- Memilih metode pembayaran yang didukung.
- Melihat nomor pesanan, status pembayaran, dan riwayat.
- Login/daftar opsional untuk menyimpan profil, alamat/kontak, dan riwayat lintas perangkat.

### Kasir/barista/dapur (modul lanjutan)
- Menerima pesanan baru secara real-time.
- Mengubah status: diterima → diproses → siap diambil/diantar → selesai.
- Menandai menu habis atau tersedia.
- Memverifikasi pembayaran tunai/transfer jika sesuai alur operasional.

### Admin (modul lanjutan)
- Mengelola kategori, menu, harga, stok, promo, biaya layanan, dan jam operasional.
- Mengelola akun staf dan hak akses.
- Melihat transaksi, laporan penjualan, menu terlaris, dan metode pembayaran.

## 3. Struktur layar aplikasi Android

1. **Beranda** — merek, tombol masuk di kanan atas, pencarian, promo, kategori, dan kartu menu responsif.
2. **Detail menu (pengembangan)** — foto, komposisi/deskripsi, opsi ukuran/topping, catatan item, dan tombol tambah.
3. **Keranjang** — daftar item, kuantitas, subtotal, biaya layanan, total, dan checkout.
4. **Checkout** — pilihan makan di tempat/take away, nomor meja opsional, catatan, metode bayar, dan ringkasan biaya.
5. **Pembayaran** — QRIS/transfer/e-wallet melalui penyedia pembayaran resmi; aplikasi menerima callback/webhook untuk mengonfirmasi status.
6. **Pesanan** — nomor pesanan, daftar item, status pesanan dan pembayaran, estimasi waktu (modul lanjutan).
7. **Masuk/Daftar** — opsional; tamu bisa kembali ke beranda dan melakukan pemesanan tanpa akun.
8. **Akun** — profil, riwayat, bantuan, kebijakan privasi, dan keluar.

## 4. Alur utama pelanggan

Beranda → pilih menu → tambah ke keranjang → periksa kuantitas → checkout → pilih dine-in/take-away → pilih pembayaran → buat pesanan → tampilkan nomor pesanan → dapur memproses → status diperbarui → pesanan selesai.

Untuk pembayaran digital, pesanan idealnya berstatus `PENDING_PAYMENT` sampai penyedia pembayaran mengirim konfirmasi yang valid. Jangan mempercayai tombol “saya sudah bayar” dari aplikasi pelanggan sebagai bukti pembayaran.

## 5. Aturan bisnis yang disarankan

- Harga yang digunakan pada transaksi harus diambil ulang dan divalidasi dari server, bukan mempercayai harga dari aplikasi.
- Kuantitas minimal satu dan tidak boleh melebihi stok yang tersedia.
- Total = subtotal item + biaya layanan + biaya tambahan yang berlaku − diskon.
- Simpan snapshot nama item dan harga pada detail pesanan agar nota lama tidak berubah ketika menu diubah.
- Setiap pesanan memakai nomor unik dan status transaksi yang jelas.
- Pembayaran digital diverifikasi dengan tanda tangan/callback resmi provider.
- Login menggunakan HTTPS, hash kata sandi yang kuat, validasi server, dan token sesi yang aman.
- Perubahan harga, stok, dan status pembayaran perlu dicatat untuk audit.

## 6. Arsitektur implementasi yang direkomendasikan

- **Aplikasi Android:** Kotlin, Jetpack Compose, ViewModel, repository, dan coroutines.
- **API backend:** REST API menggunakan Laravel/Node.js/Spring Boot atau backend lain yang dikelola.
- **Database:** MySQL atau PostgreSQL pada server.
- **Pembayaran:** integrasi penyedia pembayaran yang mendukung QRIS/e-wallet/transfer di Indonesia, setelah akun merchant dan kredensial resmi tersedia.
- **Dashboard staf:** web/tablet untuk kasir dan dapur.
- **Notifikasi:** Firebase Cloud Messaging (opsional) untuk update status.

Prototype ZIP saat ini fokus pada UI dan alur utama di aplikasi Android. Backend, database online, dashboard staf, notifikasi, dan koneksi penyedia pembayaran belum diimplementasikan.

## 7. Prioritas pengembangan

1. Validasi UI di beberapa ukuran layar dan lengkapi detail menu.
2. Tambahkan ViewModel dan penyimpanan lokal Room agar keranjang tidak langsung hilang saat aplikasi ditutup.
3. Bangun API dan autentikasi; pindahkan menu, pesanan, dan status ke server.
4. Buat dashboard kasir/dapur untuk menerima dan memproses pesanan.
5. Integrasikan pembayaran dan webhook resmi pada lingkungan sandbox, kemudian lakukan pengujian keamanan.
6. Tambahkan pengujian unit, UI, transaksi gagal, stok habis, koneksi putus, dan pembayaran kedaluwarsa.
