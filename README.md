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
| Gate 5 | Fondasi MVVM, DataStore, Auto-Refresh 401, dan halaman Login/Register (`UI-A1`, `UI-A2`) | Selesai |
| Gate 6 | Fitur Proyek (`UI-P1`, `UI-P2`, `UI-P3`) dan Item Pekerjaan/WBS (`UI-T1`, `UI-T2`) | Selesai |
| Gate 7 | Fitur Daftar Crew, Spesialisasi, dan Penugasan PIC (`UI-C1`) | Selesai |
| Gate 8 | Dokumentasi Foto Kamera/Galeri, Watermark Canvas, GPS, Kompresi, dan Storage Lokal (`UI-D1`, `UI-D2`, `UI-D3`) | Selesai |
| Gate 9 | Verifikasi Mutu (`UI-V1`), Rekap Laporan & Ekspor CSV Lokal (`UI-V2`), serta pengecekan akhir | Selesai |

## Progress Mingguan (Pertemuan 9 - 16)

### Pertemuan 9
- Penentuan tema proyek akhir SiteLog (Manajemen Progres dan Dokumentasi Lapangan Proyek Konstruksi), perumusan ruang lingkup (*in-scope* dan *out-of-scope*), peran pengguna (Supervisor dan Crew), serta pemetaan 5 fitur CRUDS sesuai Pedoman PAM 2026.

### Pertemuan 10
- Penyusunan kebutuhan fungsional 6 modul (`AUTH`, `PRJ`, `WBS`, `ASG`, `DOC`, `APR`), kebutuhan antarmuka 13 layar Android (`UI-A1` s.d. `UI-V2`), kebutuhan perangkat keras (kamera belakang, GPS dengan fallback, storage lokal, SAF CSV), dan kebutuhan non-fungsional.

### Pertemuan 11
- Pembuatan dan revisi Use Case Diagram bertingkat (`UC-01` s.d. `UC-39` beserta relasi `include`/`extend`) serta 32 Activity Diagram per use case (`AD-01` s.d. `AD-32`).

### Pertemuan 12
- Revisi dan finalisasi dokumen SRS SiteLog meliputi ERD, Diagram Relasi Antar Tabel, glosarium, serta prototype visual 13 layar Android Jetpack Compose (termasuk navigasi berbasis peran Supervisor dan Crew).

### Pertemuan 13 (14 Desember 2026)
- **Inisialisasi Proyek & Konfigurasi Android** (`93cb36a`, `10656cf`, `289876e`, `5be09bd`): Inisialisasi repository `0128_SiteLog`, pengaturan `minSdk = 26`, penambahan dependensi Jetpack Compose Material 3, Navigation Compose, Lifecycle ViewModel Compose, DataStore, Retrofit 2, OkHttp 3, Gson, Coil Compose, dan Play Services Location (tanpa Room), serta konfigurasi izin kamera/lokasi dan `FileProvider`.
- **Pemisahan Repository API** (`f6ed022`, `6b15c23`): Pemisahan kode backend PHP & skema MySQL ke repository khusus [0128_API_SiteLog](https://github.com/ArgyTataMaulana/0128_API_SiteLog) sesuai ketentuan pengumpulan PAM 2026.
- **Fondasi Android MVVM & Modul AUTH** (`699d4ec`, `832f722`, `b3d98f8`, `618c542`, `cb28253`, `fb1d954`, `68c6d82`, `b4dd89c`, `5c33132`, `63abddb`, `0b0997b`, `6f9aeab`): Penerapan tema soft modern Navy/Oranye SiteLog dan resource Android (`res/values/strings.xml`, `colors.xml`, `dimens.xml`, `res/drawable/ic_sitelog_logo.xml`, `bg_construction_skyline.xml`), `DateFormatter` WIB (`dd/MM/yyyy`), TopAppBar ringan, floating pill `SiteLogBottomBar` berbasis peran (Supervisor 4 tab, Crew 5 slot dengan tombol tengah Unggah oranye melayang + menu radial speed-dial saat tekan lama untuk 3 opsi cepat: Galeri, Kamera, Insidental), `TokenManager` berbasis Jetpack DataStore, `AuthInterceptor` & `TokenAuthenticator` single-flight 401 (timeout 30 detik), `RepositoryAuth` dengan batas waktu logout 5 detik, `ContainerApp`/`AplikasiSiteLog`, ViewModel AUTH, serta `HalamanLogin` (`UI-A2`), `HalamanRegister` (`UI-A1`), halaman Profil & Logout, dan `PetaNavigasi`.

### Pertemuan 14 (24 Desember 2026)
- **Modul Proyek & Item Pekerjaan / WBS (Gate 6)** (`7dd07a7`, `2632d78`, `e329836`, `3e730ea`, `6eda02f`, `fb26e01`, `08eff1e`, `9838983`): Implementasi CRUDS 1 (Proyek: `UI-P1` daftar & pencarian, `UI-P2` form tambah/ubah dengan `DatePickerDialog` dan validasi tanggal target selesai, `UI-P3` detail proyek & hapus cascade) serta CRUDS 2 (WBS/Task: daftar task dengan pencarian & filter kategori, `UI-T1` form tambah/ubah dengan aturan `BR-3`, `UI-T2` detail task & pembaruan status `Pending`/`In Progress` oleh Crew PIC, serta tab Tugas Crew) dengan gaya antarmuka soft modern.
- **Modul Tim Lapangan & Penugasan PIC (Gate 7)** (`fc771fa`, `6fb616a`, `388f16e`, `5ccb0f1`): Implementasi CRUDS 3 (`UI-C1`) khusus Supervisor meliputi daftar Crew beserta jumlah task aktif, pencarian Crew berdasarkan nama, modal kelola Crew untuk ubah spesialisasi (`PUT /api/crew/{id}`), penetapan/penggantian PIC pada task (`PUT /api/tasks/{id}/assignee`), serta pencopotan PIC dengan dialog konfirmasi eksplisit tanpa menghapus akun Crew (`DELETE /api/tasks/{id}/assignee`).

### Pertemuan 15 (25 Desember 2026)
- **Modul Dokumentasi Foto, Watermark & Penyimpanan Lokal (Gate 8)** (`0d07cf4`, `19ddf6c`, `7f1faf4`, `6367ab5`, `bc76c00`, `0a58bf6`, `724b75a`, `642b2c3`): Implementasi CRUDS 4 (`UI-D1` galeri dokumentasi dengan pencarian caption dan filter status/insidental, `UI-D2` ambil foto kamera belakang atau galeri dengan `LocationHelper` GPS + fallback, `ImageProcessor` watermark permanen Canvas + kompresi JPEG <= 1 MB + cache lokal `LocalFileManager` + tombol coba lagi saat unggah gagal, `UI-D3` detail dokumentasi dengan edit caption, reset `Rejected` ke `Pending`, hapus foto beserta cache lokal, dan penguncian `Approved`), konfigurasi Coil `ImageLoaderFactory` berautentikasi JWT, penyambungan tombol tengah oranye & 3 opsi radial speed-dial Crew ke `UI-D2`, serta pembersihan placeholder email dan teks login/register.

### Pertemuan 16 (29 Desember 2026)
- **Modul Verifikasi Mutu, Rekap Laporan & Ekspor CSV Lokal (Gate 9)** (`cc9d5e7`, `caec17f`, `cd90554`, `d5b68a0`, `decfb5d`): Implementasi CRUDS 5 meliputi DTO & 4 endpoint Retrofit Modul 6 (`RepositoryVerifikasi`), util `CsvExporter` berformat UTF-8 BOM sesuai `REQ-FS-03` melalui Android SAF (`ActivityResultContracts.CreateDocument`), `VerifikasiViewModel` & `LaporanViewModel`, layar `HalamanVerifikasi` (`UI-V1`: pencarian caption/catatan, filter status dengan counter, keputusan Approve/Reject beserta catatan wajib saat Reject, ubah keputusan, dan hapus catatan/reset ke Pending dengan dialog konfirmasi yang memicu `BR-3`/`BR-4`), layar `HalamanLaporan` (`UI-V2`: pemilih proyek, kartu progres fisik, statistik task, rincian WBS, dan ekspor CSV ke penyimpanan lokal), serta penyambungan tab Verifikasi, tab Laporan, dan tombol Rekap CSV di Detail Proyek.
- **Audit Akhir Kesesuaian SRS & Pedoman PAM 2026**: Verifikasi build debug sukses tanpa warning kompilasi, 100% Jetpack Compose Material 3, seluruh string/warna/dimensi di `res/`, dan 0 dependensi Room.

## Akun Uji

Akun awal tersedia setelah menjalankan `database/seed.sql` pada repository [0128_API_SiteLog](https://github.com/ArgyTataMaulana/0128_API_SiteLog):

| Peran | Nama | Spesialisasi | Email | Kata Sandi |
|---|---|---|---|---|
| Supervisor | Budi Santoso | Struktur Fisik | `supervisor@sitelog.id` | `Supervisor123!` |
| Crew | Andi Pratama | Struktur Fisik | `andi.crew@sitelog.id` | `Crew123!` |
| Crew | Rina Kusuma | K3 Safety | `rina.k3@sitelog.id` | `Crew123!` |
| Crew | Dedi Wijaya | Umum/Logistik | `dedi.logistik@sitelog.id` | `Crew123!` |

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
