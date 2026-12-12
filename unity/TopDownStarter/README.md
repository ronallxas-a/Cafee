# TopDownStarter — Unity 2D (C#)

Starter game top-down shooter untuk belajar. Semua visual dibuat dari kode (tanpa aset), jadi tinggal buka dan Play.

## Cara pakai (pilih salah satu)

**A. Buka folder ini sebagai project**
1. Install **Unity Hub** → **Unity 6 LTS** (atau 2022.3 LTS).
2. Unity Hub → *Add* → pilih folder `TopDownStarter` ini.
3. Kalau muncul dialog versi, pilih **Continue / Upgrade**.
4. Buka scene kosong, buat *Empty GameObject*, tambahkan komponen **Bootstrap** (folder `Assets/Scripts`), tekan **Play**.
   *(Atau: menu **Tools → KopiAI → Buat Scene Starter** untuk membuat scene otomatis.)*

**B. Copy ke project baru**
1. Buat project **2D (Built-in Render Pipeline)** di Unity Hub.
2. Copy folder `Assets` dari sini ke project baru.
3. Sama seperti langkah 4 di atas.

## Kontrol
| Aksi | Tombol |
|---|---|
| Gerak | `W A S D` / panah |
| Bidik | Mouse |
| Tembak | Klik kiri (tahan = auto) |
| Reload | `R` |
| Ulang setelah mati | `Enter` |

## Yang dipelajari dari kode ini
1. **Game loop & delta time** — `PlayerController.Move`.
2. **Input & aiming** — `Camera.ScreenToWorldPoint` → vektor arah.
3. **Hitscan + spread** — `Weapon.Fire` (`Physics2D.RaycastAll`).
4. **Hitbox & multiplier** — `Hitbox` (badan ×1, kepala ×2).
5. **Fire rate, ammo, reload** — state sederhana di `Weapon`.
6. **Musuh & spawning** — `EnemyTarget`.
7. **Kamera follow** — `CameraFollow`.
8. **HUD tanpa setup** — `HUD` memakai `OnGUI`.
9. **Game over & restart** — `SceneManager`.

## Catatan
- Kalau `Input` error: *Project Settings → Player → Active Input Handling* = **Input Manager (Old)** atau **Both**.
- Script ada di `Assets/Scripts`, di-namespace `KopiAI.Starter`.
- Tidak ada package tambahan; cukup modul bawaan Unity.
