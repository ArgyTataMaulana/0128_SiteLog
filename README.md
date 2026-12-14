# 0128_SiteLog — SiteLog v1.0

**SiteLog: Sistem Manajemen Progres dan Dokumentasi Lapangan Proyek Konstruksi**

Aplikasi mobile Android native untuk koordinasi proyek konstruksi sipil, pengelolaan item pekerjaan (Work Breakdown Structure / WBS), penugasan PIC lapangan, dokumentasi foto ber-watermark (waktu, nama proyek, koordinat GPS), verifikasi mutu oleh Supervisor, serta ekspor rekap laporan CSV ke penyimpanan lokal perangkat.

Dokumen acuan tunggal (*single source of truth*): `SiteLog_SRS_0128` (v1.2) — Project Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM) 2026, Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

---

## Arsitektur & Tech Stack

- **Android Client (`app/`):**
  - Bahasa: Kotlin Native (`minSdk = 26` / Android 8.0 Oreo ke atas)
  - UI: 100% **Jetpack Compose (Material 3)** — tanpa layout XML
  - Navigasi: **Navigation Compose** (multi-page, role-based UI)
  - State Management: **MVVM** (pola `apiservice/`, `modeldata/`, `repositori/`, `uicontroller/`, `view/`, `viewmodel/`, `util/`)
  - Penyimpanan Sesi: **Jetpack DataStore Preferences** (Access Token JWT & Refresh Token)
  - Networking & Media: **Retrofit 2**, **OkHttp 3** (timeout 30 detik & *single-flight* refresh 401), **Gson**, **Coil Compose**
  - Lokasi & Storage Lokal: **Google Play Services Location** & penyimpanan internal `cache`/`files` + ekspor CSV via SAF
  - **Tanpa Database Room** (sesuai Pedoman Project Akhir PAM 2026)
- **Backend REST API (`backend/`):**
  - **PHP 8.0+ / 8.2+** (PDO MySQL *prepared statements*, `password_hash` bcrypt, `firebase/php-jwt`)
  - 20 endpoint REST API di bawah prefix `/api` dengan RBAC (`SUPERVISOR` / `CREW`)
- **Database:**
  - **MySQL 8.0+ / MariaDB** (engine InnoDB, charset `utf8mb4`), 4 entitas utama (`Users`, `Projects`, `ProjectTasks`, `Documentations`)

---

## Status Progress Fitur (Gate 0 – Gate 9)

| Gate | Fokus & Modul | Target Commit | Status |
|---|---|---|---|
| **Gate 0** | Setup Repo, Gradle (`minSdk 26`), Manifest & Kerangka Backend PHP | 4 | Done (4/51 commit) |
| **Gate 1** | Database MySQL (`schema.sql`, `seed.sql`, PDO `database.php`) | 4 | Done (8/51 commit) |
| **Gate 2** | Backend AUTH (JWT 15m, Refresh 7d, Single-Session) & RBAC Middleware | 5 | Planned |
| **Gate 3** | Backend CRUDS 1–3 (`Projects`, `ProjectTasks`, `Crew/PIC`) & `ProgressService` | 6 | Planned |
| **Gate 4** | Backend CRUDS 4–5 (`Documentations` Multipart/UUID, Verifikasi & Report) | 5 | Planned |
| **Gate 5** | Fondasi Android MVVM, DataStore, Auto-Refresh 401 & UI AUTH (`UI-A1`, `UI-A2`) | 6 | Planned |
| **Gate 6** | Android Modul Proyek & WBS (`UI-P1`–`UI-P3`, `UI-T1`–`UI-T2`) | 6 | Planned |
| **Gate 7** | Android Modul Tim Lapangan & PIC (`UI-C1`) | 4 | Planned |
| **Gate 8** | Android Dokumentasi Foto, Watermark, GPS & Storage Lokal (`UI-D1`–`UI-D3`) | 6 | Planned |
| **Gate 9** | Android Verifikasi Mutu, Ekspor CSV Lokal (`UI-V1`–`UI-V2`) & Audit Final | 5 | Planned |

### Log Update Mingguan
- **Minggu 1 (14 Desember 2026):**
  - **Gate 0:** Inisialisasi repository `0128_SiteLog`, konfigurasi `.gitignore`, penyusunan `README.md` & tracker progress, konfigurasi Android Gradle (`minSdk 26`, dependensi SRS, izin manifest, `FileProvider`), serta pembuatan kerangka awal REST API PHP (`firebase/php-jwt` + endpoint `/api/health`).
  - **Gate 1:** Pembuatan dan import skema MySQL 4 tabel utama InnoDB `utf8mb4` (`Users`, `Projects`, `ProjectTasks`, `Documentations`), skrip seeding akun uji & proyek/task contoh, serta koneksi PDO MySQL yang terverifikasi pada `/api/health`.

---

## Panduan Menjalankan Backend Lokal (PHP + MySQL XAMPP)

1. Nyalakan layanan **MySQL** di **XAMPP Control Panel** (port default `3306`).
2. Import skema database (`sitelog_db`) dan data awal (seeding) melalui terminal (atau lewat menu *Import* di `http://localhost/phpmyadmin`):
   ```powershell
   Get-Content -Raw -Encoding UTF8 "backend\database\schema.sql" | & "C:\xampp\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4
   Get-Content -Raw -Encoding UTF8 "backend\database\seed.sql" | & "C:\xampp\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4
   ```
3. Salin `backend/.env.example` menjadi `backend/.env`, lalu sesuaikan kredensial database dan `JWT_SECRET`.
4. Install dependensi PHP (`firebase/php-jwt`) di folder `backend/`:
   ```powershell
   composer install --working-dir=backend
   ```
5. Jalankan PHP Built-in Server dari root repository:
   ```powershell
   C:\xampp\php\php.exe -S 0.0.0.0:8000 -t backend\public
   ```
6. Uji endpoint kesehatan server:
   - Browser / curl: `http://127.0.0.1:8000/api/health` (pastikan `"database": "connected"`)
   - Emulator Android: `http://10.0.2.2:8000/api/`
   - Perangkat fisik via USB: jalankan `adb reverse tcp:8000 tcp:8000`, lalu akses `http://127.0.0.1:8000/api/`

---

## Akun Uji Coba (Seeding)

Seluruh kata sandi disimpan dalam bentuk hash **bcrypt** (`password_hash`) di tabel `Users`:

| Peran | Nama | Email | Kata Sandi | Spesialisasi |
|---|---|---|---|---|
| **SUPERVISOR** | Budi Santoso | `supervisor@sitelog.id` | `Supervisor123!` | Struktur Fisik |
| **CREW** | Andi Pratama | `andi.crew@sitelog.id` | `Crew123!` | Struktur Fisik |
| **CREW** | Rina Kusuma | `rina.k3@sitelog.id` | `Crew123!` | K3 Safety |
| **CREW** | Dedi Wijaya | `dedi.logistik@sitelog.id` | `Crew123!` | Umum/Logistik |

Data proyek contoh: **Pembangunan Gedung Laboratorium Teknik UMY** (status `Ongoing`, progres awal `0.00%`) beserta 3 item pekerjaan (WBS) yang mewakili kategori `Struktur Fisik`, `K3 Safety`, dan `Umum/Logistik`.
