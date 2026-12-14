# 0128_SiteLog

Aplikasi mobile Android native **SiteLog** untuk manajemen progres dan dokumentasi lapangan proyek konstruksi. Dibuat sebagai Project Akhir mata kuliah Pengembangan Aplikasi Mobile (PAM) 2026, Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta.

- **API Repository:** [0128_API_SiteLog](https://github.com/ArgyTataMaulana/0128_API_SiteLog)

## Tech Stack (Android)

- **Bahasa:** Kotlin Native (`minSdk = 26` / Android 8.0 Oreo ke atas)
- **Antarmuka:** 100% Jetpack Compose (Material 3)
- **Navigasi:** Navigation Compose (multi-page, role-based UI untuk Supervisor dan Crew)
- **Arsitektur:** MVVM (`apiservice/`, `modeldata/`, `repositori/`, `uicontroller/`, `view/`, `viewmodel/`, `util/`)
- **Penyimpanan Sesi & File Lokal:** Jetpack DataStore Preferences (Access Token JWT dan Refresh Token), penyimpanan internal `cache`/`files` (`FileProvider`), serta ekspor CSV lokal via SAF
- **Networking, Media & Lokasi:** Retrofit 2, OkHttp 3 (timeout 30 detik dan single-flight refresh 401), Gson, Coil Compose, dan Google Play Services Location
- **Database:** Tanpa Room (seluruh data terstruktur disimpan di MySQL melalui REST API pada repo `0128_API_SiteLog`)

## Status Pengerjaan Mobile

| Tahap | Modul / Pekerjaan | Status |
|---|---|---|
| Setup Awal | Inisialisasi repo Android, Gradle (`minSdk 26`), dependensi SRS, izin manifest, `FileProvider`, dan pemisahan repo API | Selesai |
| Gate 5 | Fondasi MVVM, DataStore, Auto-Refresh 401, dan halaman Login/Register (`UI-A1`, `UI-A2`) | Belum |
| Gate 6 | Fitur Proyek (`UI-P1`, `UI-P2`, `UI-P3`) dan Item Pekerjaan/WBS (`UI-T1`, `UI-T2`) | Belum |
| Gate 7 | Fitur Daftar Crew, Spesialisasi, dan Penugasan PIC (`UI-C1`) | Belum |
| Gate 8 | Dokumentasi Foto Kamera/Galeri, Watermark Canvas, GPS, Kompresi, dan Storage Lokal (`UI-D1`, `UI-D2`, `UI-D3`) | Belum |
| Gate 9 | Verifikasi Mutu (`UI-V1`), Rekap Laporan & Ekspor CSV Lokal (`UI-V2`), serta pengecekan akhir | Belum |

## Progress Mingguan (Pertemuan 9 - 16)

### Pertemuan 9
- Penentuan tema proyek akhir SiteLog (Manajemen Progres dan Dokumentasi Lapangan Proyek Konstruksi), perumusan ruang lingkup (*in-scope* dan *out-of-scope*), peran pengguna (Supervisor dan Crew), serta pemetaan 5 fitur CRUDS sesuai Pedoman PAM 2026.

### Pertemuan 10
- Penyusunan kebutuhan fungsional 6 modul (`AUTH`, `PRJ`, `WBS`, `ASG`, `DOC`, `APR`), kebutuhan antarmuka 13 layar Android (`UI-A1` s.d. `UI-V2`), kebutuhan perangkat keras (kamera belakang, GPS dengan fallback, storage lokal, SAF CSV), dan kebutuhan non-fungsional.

### Pertemuan 11
- Pembuatan dan revisi Use Case Diagram bertingkat (`UC-01` s.d. `UC-39` beserta relasi `include`/`extend`) serta 32 Activity Diagram per use case (`AD-01` s.d. `AD-32`).

### Pertemuan 12
- Revisi dan finalisasi dokumen SRS SiteLog meliputi ERD, Diagram Relasi Antar Tabel, glosarium, prototype visual 13 layar Android Jetpack Compose (termasuk navigasi berbasis peran Supervisor dan Crew), serta penyeragaman format dokumen akhir.

### Pertemuan 13 (14 Desember 2026)
- **Inisialisasi Proyek & Konfigurasi Android** (`93cb36a`, `10656cf`, `289876e`, `5be09bd`): Inisialisasi repository `0128_SiteLog`, pengaturan `minSdk = 26`, penambahan dependensi Jetpack Compose Material 3, Navigation Compose, Lifecycle ViewModel Compose, DataStore, Retrofit 2, OkHttp 3, Gson, Coil Compose, dan Play Services Location (tanpa Room), serta konfigurasi izin kamera/lokasi dan `FileProvider`.
- **Pemisahan Repository API** (`f6ed022`, `6b15c23`): Pemisahan kode backend PHP & skema MySQL ke repository khusus [0128_API_SiteLog](https://github.com/ArgyTataMaulana/0128_API_SiteLog) sesuai ketentuan pengumpulan PAM 2026.

### Pertemuan 14 - 16 (Target Berikutnya)
- Implementasi Gate 5 s.d. Gate 9 pada aplikasi Android Jetpack Compose (fondasi MVVM, DataStore, single-flight refresh 401, Login/Register, CRUDS Proyek dan WBS, Crew & PIC, dokumentasi foto dengan watermark/GPS/kompresi/storage lokal, verifikasi mutu, serta ekspor CSV lokal via SAF).

## Cara Menjalankan Aplikasi

1. Pastikan backend REST API dari repository [0128_API_SiteLog](https://github.com/ArgyTataMaulana/0128_API_SiteLog) sudah berjalan di port `8000` dan MySQL XAMPP aktif.
2. Buka folder project ini di **Android Studio**, tunggu Gradle Sync selesai, lalu jalankan konfigurasi `app` ke emulator atau perangkat Android (minimal Android 8.0 / API 26).
3. Konfigurasi Base URL API:
   - **Emulator Android Studio:** `http://10.0.2.2:8000/api/`
   - **Perangkat fisik via USB:** jalankan `adb reverse tcp:8000 tcp:8000`, lalu gunakan `http://127.0.0.1:8000/api/`
4. Build debug lewat terminal:
   ```powershell
   .\gradlew.bat :app:assembleDebug
   ```
