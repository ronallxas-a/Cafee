# Kopi A/I — Android Ordering App

Project Android Studio berbasis Kotlin + Jetpack Compose. Nama aplikasi: **Kopi A/I**.

## Konfigurasi
- Android Gradle Plugin: 8.13.2
- Gradle Wrapper: 8.13
- Kotlin: 2.2.20
- compileSdk: 36
- targetSdk: 35
- minSdk: 23
- Package: `com.kopiaiyee.app`

## Cara membuka
1. Ekstrak ZIP ke folder kerja yang mudah diakses.
2. Android Studio → **File → Open** → pilih folder `KopiAIYee` yang berisi `settings.gradle.kts`.
3. Tunggu Gradle Sync selesai, lalu jalankan konfigurasi `app` ke emulator atau HP Android.

## Fitur prototipe
- Beranda dengan pencarian dan kategori menu.
- Daftar menu, harga Rupiah, dan kontrol jumlah pesanan.
- Keranjang, subtotal, biaya layanan, dan total.
- Checkout: makan di tempat/bungkus, nomor meja, catatan, QRIS/tunai/transfer/e-wallet (simulasi).
- Nomor pesanan, status pembayaran demo, riwayat pesanan.
- Login demo dan lanjut sebagai tamu.

## Database
Skema MySQL berada pada `docs/schema_mysql.sql` dan `docs/db_kopia_i.sql`, menggunakan nama database `db_kopia_i`.

**Catatan:** prototipe UI ini belum terhubung ke backend/API/MySQL. Status pembayaran dan login masih simulasi. Untuk transaksi nyata, perlu backend dengan autentikasi, validasi pesanan, dan integrasi pembayaran yang aman.

## Build
Gunakan JDK 17 atau Gradle JDK 17 di Android Studio. Pilih **Build → Make Project** dan periksa output build. Versi SDK/system image emulator perlu terpasang pada mesin lokal.
