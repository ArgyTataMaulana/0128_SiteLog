# 0128_SiteLog

Aplikasi Android untuk manajemen progres dan dokumentasi lapangan proyek konstruksi. Dibuat sebagai Project Akhir mata kuliah Pengembangan Aplikasi Mobile (PAM) 2026, Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

Fitur utamanya mencakup pengelolaan proyek konstruksi, item pekerjaan (WBS), penugasan PIC lapangan, pengambilan foto bukti kerja dengan watermark (waktu, nama proyek, koordinat GPS), verifikasi mutu oleh Supervisor, serta ekspor rekap laporan CSV ke penyimpanan lokal perangkat.

## Tech Stack

- **Android (`app/`):** Kotlin, Jetpack Compose (Material 3), Navigation Compose, MVVM, Jetpack DataStore Preferences, Retrofit 2, OkHttp 3, Gson, Coil Compose, Google Play Services Location (`minSdk = 26`, tanpa Room).
- **Backend (`backend/`):** PHP 8.0+ REST API, PDO MySQL, bcrypt (`password_hash`), dan JWT (`firebase/php-jwt`).
- **Database:** MySQL / MariaDB (InnoDB, `utf8mb4`) dengan 4 tabel utama: `Users`, `Projects`, `ProjectTasks`, dan `Documentations`.

## Status Pengerjaan Fitur

| Tahap | Modul / Pekerjaan | Status |
|---|---|---|
| Gate 0 | Setup repo, konfigurasi Gradle (`minSdk 26`), manifest, dan kerangka backend PHP | Selesai |
| Gate 1 | Skema database MySQL (`schema.sql`), seeding (`seed.sql`), dan koneksi PDO | Selesai |
| Gate 2 | Backend autentikasi (JWT, Refresh Token, single-session) dan middleware RBAC | Selesai |
| Gate 3 | Backend CRUDS Proyek, Task/WBS, Crew/PIC, dan kalkulasi progres | Belum |
| Gate 4 | Backend CRUDS Dokumentasi foto (multipart), Verifikasi mutu, dan Rekap laporan | Belum |
| Gate 5 | Fondasi Android (MVVM, DataStore, auto-refresh 401) dan halaman Login/Register | Belum |
| Gate 6 | Android fitur Proyek dan Task/WBS | Belum |
| Gate 7 | Android fitur daftar Crew dan penugasan PIC | Belum |
| Gate 8 | Android dokumentasi foto, watermark, GPS, kompresi, dan penyimpanan lokal | Belum |
| Gate 9 | Android verifikasi mutu, ekspor CSV lokal, dan pengecekan akhir | Belum |

## Catatan Progress Mingguan

- **Minggu 1 (14 Desember 2026):**
  - Setup repository `0128_SiteLog`, `.gitignore`, dependensi Android (`minSdk 26`, tanpa Room), izin kamera/lokasi, `FileProvider`, dan kerangka backend PHP (`firebase/php-jwt` + endpoint `/api/health`).
  - Pembuatan dan import 4 tabel MySQL InnoDB (`Users`, `Projects`, `ProjectTasks`, `Documentations`), data seeding awal, dan koneksi PDO MySQL.
  - Implementasi backend autentikasi (`JwtHelper`, `AuthMiddleware` RBAC 403, dan 4 endpoint `/api/auth/register`, `/login`, `/refresh`, `/logout` dengan single-session serta validasi Crew).

## Cara Menjalankan Backend Lokal

1. Jalankan layanan **MySQL** di XAMPP Control Panel.
2. Import file skema dan seeding ke MySQL (bisa lewat terminal atau tab Import di `http://localhost/phpmyadmin`):
   ```powershell
   Get-Content -Raw -Encoding UTF8 "backend\database\schema.sql" | & "C:\xampp\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4
   Get-Content -Raw -Encoding UTF8 "backend\database\seed.sql" | & "C:\xampp\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4
   ```
3. Salin `backend/.env.example` menjadi `backend/.env`, lalu isi konfigurasi database dan `JWT_SECRET`.
4. Pasang dependensi PHP (`firebase/php-jwt`):
   ```powershell
   composer install --working-dir=backend
   ```
5. Jalankan server lokal PHP dari root project:
   ```powershell
   C:\xampp\php\php.exe -S 0.0.0.0:8000 -t backend\public
   ```
6. Cek endpoint `http://127.0.0.1:8000/api/health` untuk memastikan server dan koneksi database aktif.
   - Base URL emulator Android: `http://10.0.2.2:8000/api/`
   - Base URL HP fisik via USB: jalankan `adb reverse tcp:8000 tcp:8000`, lalu gunakan `http://127.0.0.1:8000/api/`

## Akun Uji Coba

| Peran | Nama | Email | Password | Spesialisasi |
|---|---|---|---|---|
| SUPERVISOR | Budi Santoso | `supervisor@sitelog.id` | `Supervisor123!` | Struktur Fisik |
| CREW | Andi Pratama | `andi.crew@sitelog.id` | `Crew123!` | Struktur Fisik |
| CREW | Rina Kusuma | `rina.k3@sitelog.id` | `Crew123!` | K3 Safety |
| CREW | Dedi Wijaya | `dedi.logistik@sitelog.id` | `Crew123!` | Umum/Logistik |

Proyek contoh bawaan: **Pembangunan Gedung Laboratorium Teknik UMY** (status `Ongoing`, progres `0.00%`) dengan 3 item pekerjaan untuk kategori `Struktur Fisik`, `K3 Safety`, dan `Umum/Logistik`.

## Endpoint AUTH Tersedia

- `POST /api/auth/register`: registrasi akun baru (otomatis peran `CREW`, validasi input 422, password bcrypt).
- `POST /api/auth/login`: verifikasi kredensial, menerbitkan Access Token JWT (15 menit) dan Refresh Token (7 hari), serta membatalkan sesi lama (single-session).
- `POST /api/auth/refresh`: memperbarui Access Token dan merotasi Refresh Token menggunakan hash yang tersimpan di database.
- `POST /api/auth/logout`: membutuhkan Bearer Access Token valid, lalu mengosongkan `Users.refresh_token`.
