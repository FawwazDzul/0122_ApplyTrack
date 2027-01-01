# ApplyTrack — Mobile Application (PAM 2026)

> **Aplikasi Manajemen dan Pelacakan Lamaran Magang Mahasiswa Berbasis Android (Kotlin · Jetpack Compose · MVVM)**

---

## Identitas Mahasiswa & Repositori

| Data Mahasiswa | Keterangan |
| :--- | :--- |
| **Nama Lengkap** | Muhammad Fawwaz Naufal Dzulfikar |
| **NIM** | 20240140122 |
| **Program Studi** | Teknologi Informasi, Universitas Muhammadiyah Yogyakarta |
| **Mata Kuliah** | Pengembangan Aplikasi Mobile (PAM) 2026 |
| **Acuan Tunggal** | `SRS_ApplyTrack_PAM2026_v1.1` (10 Fitur Sistem · 11 Tabel MySQL · 5 Modul CRUDS · 24 Layar Prototipe) |
| **Mobile Repository** | [0122_ApplyTrack](https://github.com/FawwazDzul/0122_ApplyTrack) |
| **API Repository** | [0122_API_ApplyTrack](https://github.com/FawwazDzul/0122_API_ApplyTrack) |
| **Target Selesai** | 29 Desember 2026 |

---

## Arsitektur & Teknologi

* **UI Android (100% Jetpack Compose):** Seluruh antarmuka dibangun menggunakan Material 3 Jetpack Compose tanpa XML layout.
* **Design System:** **Modern Minimalism + Soft UI + Bento Grid** (palet Soft Royal Indigo `#4F46E5`, kanvas `#F6F8FB`, 7 token status lamaran semantik, spasi grid 4/8dp).
* **Arsitektur:** **MVVM** (*UI Composable → ViewModel (`StateFlow` & `Channel` UiEvent) → Repository → Data Source*).
* **Navigasi:** Multi-page app dikelola 100% menggunakan **Navigation Compose** dengan definisi rute terpusat.
* **Backend & Database:** **Laravel REST API** + **MySQL** (11 tabel relasional 3NF). Penggunaan **Room DB dilarang** sesuai pedoman PAM 2026.
* **Autentikasi & Otorisasi:** JWT Access Token (30 menit) + Refresh Token (7 hari), Logout dengan revoke refresh token, serta Role-Based Access (`STUDENT` & `RECRUITER`) tanpa peran Admin.
* **File Storage:** Penyimpanan & pembacaan salinan berkas PDF (`<= 10 MB`) pada *internal storage* Android (persisten pasca-restart) + *private storage* Laravel dengan *immutable snapshot* (`is_archived`).
* **Skill Matching Non-AI:** Deterministik murni berbasis kesamaan `skill_id` dari katalog baku `skills`.

---

## Struktur Cabang (Git Flow)

Pengembangan menerapkan alur kerja bertahap (target minimal **30 commit** terstruktur):

```text
master (Cabang Rilis Stabil)
  └── develop (Cabang Integrasi Pengembangan)
        ├── feature/android-foundation
        ├── feature/authentication
        ├── feature/student-skills
        ├── feature/company-profile
        ├── feature/vacancy-management
        ├── feature/document-management
        ├── feature/application-management
        ├── feature/interview-management
        └── feature/application-review
```

*Catatan: Setiap sub-modul dikerjakan di cabang `feature/*`, diverifikasi build & pengujiannya, lalu di-merge ke `develop` sebelum rilis akhir ke `master`.*

---

## 4. Progress Mingguan (Weekly Progress — Pertemuan 9 s.d. 16)

Berikut adalah linimasa pengembangan proyek **ApplyTrack** (`0122_ApplyTrack`) yang direkonstruksi secara riil berdasarkan riwayat *git commit*:

### Pertemuan 9–10 (24 Nov – 30 Nov 2026) — Inisialisasi Repositori & Dokumentasi SRS
- **Inisialisasi Proyek & Penyelarasan Identitas** ( `37da08b`, `995c993`, `8055592` ): *Initial commit* kerangka proyek Android Kotlin + Jetpack Compose, *refactoring* penamaan paket ke `com.example.applytrack_0122` dan tema ke `ApplyTrackTheme`, serta penyelarasan `README.md` dan alur *Git Flow* (`master` → `develop`) terhadap `SRS_ApplyTrack_PAM2026_v1.1`.

### Pertemuan 11–12 (1 Des – 15 Des 2026) — Fondasi Android (Gradle, Theme, Core Network/Session, Navigasi)
- **Konfigurasi Build & Dependensi Inti** ( `c2c9817` ): Penetapan `minSdk = 24`, konfigurasi `API_BASE_URL`, izin jaringan `INTERNET`, pembaruan `.gitignore`, serta registrasi dependensi Compose BOM, Navigation Compose, Lifecycle ViewModel, Retrofit, OkHttp, Gson, dan Coroutines (tanpa Room DB).
- **Design System Material 3 Soft UI** ( `5c22f65` ): Implementasi token warna (`Color.kt`), tipografi (`Type.kt`), bentuk sudut kartu (`Shape.kt`), dan tema `ApplyTrackTheme` (`Theme.kt`) sesuai *Modern Minimalism + Soft UI + Bento Grid*.
- **Core Networking & JWT Session** ( `1b47363` ): Pembuatan `ApiClient` (Retrofit + OkHttp timeout & logging), `AuthInterceptor` (injeksi header `Authorization: Bearer`), dan `TokenManager` (penyimpanan `access_token`, `refresh_token`, dan peran `STUDENT`/`RECRUITER`).
- **Navigasi Terpusat & Unit Test Fondasi** ( `97f46d6`, `7538c34` ): Definisi seluruh rute layar pada `ApplyTrackRoutes`, *scaffold* `ApplyTrackNavHost` berbasis Navigation Compose, pembaruan `MainActivity`, pengujian `ApplyTrackFoundationTest`, dan integrasi ke cabang `develop`.

### Pertemuan 13–14 (15 Des – 21 Des 2026) — Backend API, Autentikasi, Profil/Skill & Lowongan
- **Sistem Autentikasi JWT, Role-Based Routing & String Resources** ( `8ae81c7`, `26c9f20`, `cc56b62`, `200c0d4`, `3053528`, `2120aa5`, `ce56e59`, `827ea9a`, `35321e9` ): Implementasi `SessionStore`, `ApiErrorParser`, `TokenAuthenticator` (*auto-refresh* JWT via OkHttp), `AuthApiService`, `AuthRepository`, `AuthViewModel` + *unit test* (`AuthModuleTest`), layar Jetpack Compose `LoginScreen` & `RegisterScreen` (khusus `STUDENT`), *shell* Dasbor Bento Grid `STUDENT`/`RECRUITER` dengan dialog konfirmasi Logout, integrasi `ApplyTrackNavHost`, serta ekstraksi seluruh label UI ke `res/values/strings.xml`.
- **Resource Android (`colors`, `dimens`, `themes`, `network_security_config`)** ( `f46fa27`, `1be47c0`, `d05ee11`, `bb15f1f`, `50e466c` ): Penyelarasan palet warna Soft UI & 7 status semantik di `colors.xml`, skala spasi/radius di `dimens.xml`, konfigurasi `windowBackground` & *light status bar* di `themes.xml`, serta `xml/network_security_config.xml` untuk host REST API lokal.
- **Granular String Resources 5 Modul CRUDS & Status (`strings.xml`)** ( `30cb238`, `015a8ea`, `374562a`, `7e3b461`, `8f42ec4`, `ce6de09`, `631049c`, `161b04d`, `dc061b4`, `198215c`, `ef572c2`, `a0370ef`, `92c634f`, `4e0fc31`, `3758656`, `25fc805`, `b428efa`, `250e50b`, `a82c567`, `35f389f`, `fbb72fb`, `82448ff` ): Penambahan bertahap (1 parameter & value per *commit*) untuk 7 label status lamaran, judul 5 modul CRUDS, *fallback* Skill Matching non-AI, lencana PDF lokal/snapshot, serta *loading/empty/error state*.
- **Polesan UI/UX Pro Max (Soft UI & Bento Grid)** ( `2b79ffa`, `1c02252`, `5ad74c5`, `63acc6f`, `d050c9b`, `ecc6767`, `27b33c5`, `5e271e5`, `f013262`, `d35b1c6` ): Pembuatan pustaka komponen reusable `ApplyTrackComponents` (`SoftCard`, `SoftFormField`, `SoftPrimaryButton`, `SoftIconButton`, `SoftAvatarBadge`, `SoftInfoBanner`, `SoftStatusPill`, `SoftConfirmDialog`), peningkatan `LoginScreen` & `RegisterScreen` (`rememberSaveable`, `AnimatedVisibility`, navigasi fokus *keyboard*, logo squircle Royal Indigo), *upgrade* `RoleDashboardShells` menjadi **Bento Grid asimetris** setara prototipe resmi, serta perbaikan `SoftConfirmDialog` (*in-window*) dan *safe-area* *status bar*.

### Pertemuan 15–16 (22 Des – 27 Des 2026) — Integrasi Penuh 5 Modul CRUDS, PDF Lokal, Feedback, Wawancara & Dasbor Live
- **Lapisan Data Penuh, Penyimpanan PDF Lokal & Komponen UI Fitur** ( `a152c2e`, `8e3f064` ): Pembuatan seluruh DTO REST API (`ApplyTrackDtos`), `ApplyTrackApiService`, `LocalPdfStorage` (validasi `%PDF-` maks. 10 MB + simpan persisten di `filesDir` tanpa Room DB), `ApplyTrackRepository`, serta komponen reusable (`SoftSearchBar`, `SoftFilterChipRow`, `SoftLoadingBlock`, `SoftEmptyBlock`, `SoftErrorBlock`, `SoftModalOverlay`, dan `SoftPdfViewerModal` berbasis `PdfRenderer` *in-app*).
- **CRUDS #1 Profil & Skill Student + Profil Perusahaan Recruiter** ( `ed33d17`, `7295b82` ): Implementasi `StudentProfileScreen`/`ViewModel` (edit biodata + CRUDS skill katalog `BEGINNER`/`INTERMEDIATE`/`ADVANCED`) dan `CompanyProfileScreen`/`ViewModel` (*Read & Update* 1 perusahaan per Recruiter sesuai `BR-01`).
- **CRUDS #2 Lowongan Magang & Pencocokan Skill Non-AI** ( `3d53603` ): Implementasi `StudentVacanciesScreen`, `StudentVacancyDetailScreen` (persentase kecocokan deterministik `skill_id`, *fallback* `FR-MATCH-03` tanpa 0%/100%, modal Draft & Kirim Lamaran), serta `RecruiterVacanciesScreen` (CRUDS lowongan `DRAFT`/`OPEN`/`CLOSED`, pilih syarat skill katalog, arsip `CLOSED` non-hapus `BR-15`).
- **CRUDS #3 Dokumen PDF + Penyimpanan Internal Android & Snapshot** ( `8b69337` ): Implementasi `StudentDocumentsScreen`/`DocumentsViewModel` dengan Android SAF File Picker (`application/pdf`), lencana `Tersimpan Lokal` & `Arsip Snapshot`, pratinjau PDF *in-app*, ubah/ganti dokumen, serta arsip *immutable snapshot* (`FR-DOC-01..05`).
- **CRUDS #4 Lamaran, State Machine 7 Status, Timeline & Feedback 3 Aspek** ( `48f6c7e` ): Implementasi `StudentApplicationsScreen`, `StudentApplicationDetailScreen` (filter 7 status, kelola Draft, tarik lamaran `WITHDRAWN`, timeline kronologis, baca feedback *read-only*), `RecruiterApplicantsScreen`, dan `RecruiterApplicantDetailScreen` (buka PDF privat, transisi *state machine* tervalidasi, serta form feedback 3 aspek CV/Skill/Portofolio `NULL` + komentar 20–1000 karakter).
- **CRUDS #5 Jadwal Wawancara, Live Bento Dashboards, NavHost Penuh & Unit Test** ( `906a261`, `297f9c0` ): Implementasi `RecruiterInterviewsScreen`/`InterviewsViewModel` (CRUDS maks. 1 jadwal per lamaran, `COMPLETED`, pembatalan `CANCELLED`), `DashboardViewModel` terhubung ke `GET /api/dashboard` untuk Bento Grid Student & Recruiter, rute penuh Navigation Compose di `ApplyTrackNavHost`, `ApplyTrackFeatureHelpersTest`, serta optimasi *lazy-load* `ViewModel` per tab & `HttpLoggingInterceptor.Level.BASIC` agar hemat RAM (**BUILD SUCCESSFUL**, semua *unit test* lulus).
- **Rebranding Identitas Visual, Floating Capsule Nav Bar & Sistem Motion Senior UX** ( `67fe411`, `d540ca4`, `9af7ee7`, `18d3531` ): Penghapusan palet ungu generik menuju identitas khas **ApplyTrack Deep Forest Pine (`#0F5132`) + Signal Terracotta (`#D94F30`)** di atas kanvas krem hangat (`#F6F4EF`), pembuatan **Floating Capsule Bottom Navigation Bar** mengambang, `ApplyTrackMotion` (*spring press* `0.96f`, *stagger* `45ms`, *rolling tabular numbers*, *asymmetric exit* `260ms/150ms`, *layout animation*, dan *toggle* aksesibilitas **Mode Hemat Gerak / Reduced Motion**), *origin-anchored quick menu*, serta penyempurnaan Login (*ingat email terakhir* & *morphing CTA button*).
- **Verifikasi End-to-End AT-01 s.d. AT-12 & Perbaikan Sticky Header** ( `05fefc1`, `8b0698d` ): Penyematan *sticky* `SoftTopBackBar` pada 3 layar Detail agar tombol Kembali selalu terlihat saat *scroll*, serta penambahan `ApplyTrackAcceptanceInstrumentedTest` (`connectedDebugAndroidTest` **4/4 PASS** di `Pixel_4 AVD API 36`, mencakup uji `LocalPdfStorage` + `PdfRenderer`, *Remembered Email*, *Reduced Motion*, dan alur penuh Student & Recruiter terhadap live REST API MySQL **21/21 PASS**).
- **Sinkronisasi Backend Laravel (`0122_API_ApplyTrack`)**: Repositori API resmi lengkap (`26 commits`, **16 feature tests / 245 assertions ALL PASS**) mencakup 11 tabel MySQL 3NF, `DatabaseSeeder` + `DemoTransactionSeeder`, saklar `npm start`, Auth JWT, seluruh 5 modul CRUDS, Feedback, dan Dashboard.

---

## Matriks Kepatuhan Fitur Wajib PAM 2026

| Kategori | Persyaratan Pedoman PAM 2026 | Status Implementasi |
| :--- | :--- | :--- |
| **UI Android** | 100% Kotlin + Jetpack Compose (tanpa XML layout) | Done (Soft UI + Bento Grid, seluruh layar Student & Recruiter) |
| **Navigasi** | Multi-page app 100% Navigation Compose | Done (`ApplyTrackRoutes` & `ApplyTrackNavHost` lengkap) |
| **Arsitektur** | MVVM murni (`UI → ViewModel → Repository → DataSource`) | Done (Seluruh modul menggunakan `ViewModel` + `StateFlow`) |
| **Database** | MySQL di server (Room DB dilarang) | Done (11 tabel MySQL + Seeder di `0122_API_ApplyTrack`, 0 Room) |
| **Authentication** | Login, Register (`STUDENT`), JWT Access + Refresh Token, Logout | Done (Android & Backend teruji) |
| **Authorization** | 2 peran (`STUDENT` & `RECRUITER`) + validasi kepemilikan HTTP `403` | Done (Role-Based UI + Middleware + uji HTTP `403` lintas akun) |
| **5 Modul CRUDS** | `student_skills`, `vacancies`, `documents`, `applications`, `interviews` | Done (100% lengkap di Backend API & Android Jetpack Compose) |
| **File Storage** | Simpan & baca PDF lokal (*internal storage*) + *private storage* Laravel | Done (`LocalPdfStorage` + `PdfRenderer` in-app + *immutable snapshot*) |
| **Disiplin Git** | Minimal 30 commit bertahap & update progres mingguan di `README.md` | Done (64+ commits Mobile, 26 commits API, hash tercatat lengkap) |

---
*ApplyTrack dikembangkan untuk Proyek Akhir Mata Kuliah Pengembangan Aplikasi Mobile (PAM) 2026 — Teknologi Informasi UMY.*
