# PRD: Aplikasi Android EduShare (`ProjectUAS`) — Revisi v2 (UI Fidelity)

## 1. Identitas Proyek & Konfigurasi Awal
Proyek dibangun menggunakan template **Empty Views Activity** di Android Studio dengan konfigurasi berikut:

* **Nama Proyek Android Studio:** `ProjectUAS`
* **Nama Aplikasi (Display Name):** `EduShare`
* **Package Name:** `com.example.projectuas`
* **Lokasi Proyek:** `D:\project_mobile\ProjectUAS`
* **Bahasa Pemrograman:** Kotlin
* **UI Framework:** Android XML Layout + ViewBinding (**Wajib**, dilarang menggunakan Jetpack Compose)
* **Minimum SDK:** API 29 ("Q"; Android 10.0)
* **Build Configuration Language:** Gradle Kotlin DSL (`build.gradle.kts`)
* **Backend:** Supabase (menggunakan HTTP REST API bawaan Supabase: `/auth/v1`, `/rest/v1`, `/storage/v1`)
* **Database Lokal:** Room Database (KSP + Kotlin Coroutines)

---

## 2. Standar Teknis & Komponen Wajib Modul Praktikum
Seluruh materi dan pola arsitektur praktikum wajib terimplementasi di dalam fitur nyata EduShare:

| Komponen Modul | Implementasi di EduShare |
| :--- | :--- |
| **`BaseActivity`** | Parent class untuk seluruh Activity (pengaturan edge-to-edge/status bar, penguncian mode tema, helper Toast/Snackbar, pengecekan sesi login). |
| **`SplashScreenActivity`** | Layar pembuka menggunakan Kotlin Coroutines (`lifecycleScope`) untuk cek status onboarding & sesi login di `SharedPreferences`. |
| **Onboarding (`ViewPager2` + `FragmentStateAdapter`)** | `OnboardingActivity` dengan 3 Fragment (`Onboarding1Fragment` s.d. `Onboarding3Fragment`) dan indikator halaman. |
| **Autentikasi & `SharedPreferences`** | `LoginActivity` & `RegisterActivity` terhubung ke Supabase Auth HTTP API; `access_token`, `user_id`, dan flag `is_onboarding_done` disimpan di `SharedPreferences`. |
| **Bottom Navigation + Fragment** | `MainActivity` memuat 5 tab: **Home, Jelajahi, Unggah, Tersimpan, Profil**. |
| **`TabLayout` + `ViewPager2`** | Di dalam `HomeFragment`, memuat 2 tab: **Materi Publik** (REST API Supabase) dan **Catatan Pribadi** (Room Database Lokal). |
| **Room Database + KSP + Coroutines** | `AppDatabase`, `NoteEntity`, `NoteDao` untuk CRUD penuh (Tambah, Lihat, Edit, Hapus) pada fitur **Catatan Pribadi** mahasiswa. |
| **`RecyclerView` + Custom Adapter** | Digunakan untuk daftar materi, hasil pencarian, bookmark, komentar/rating, notifikasi, dan catatan pribadi. |
| **`WebViewActivity`** | Membuka referensi eksternal Wikipedia (`https://id.wikipedia.org` atau pencarian topik materi terkait) dengan dukungan tombol *Back* dan `ProgressBar`. |
| **REST API HTTP (Supabase)** | Menggunakan **Retrofit2 + OkHttp3 + Gson** yang mengakses endpoint HTTP bawaan Supabase (`/auth/v1`, `/rest/v1`, `/storage/v1`). |

---

## 3. Pemetaan Desain Stitch (`Edusharev2/`) & Standar UI Fidelity

### A. Protokol Pra-Pemrosesan File `code.html` (WAJIB SEBELUM MEMBACA DESAIN)
File `code.html` di dalam folder `Edusharev2/` berukuran sangat besar (170 KB hingga 1,5 MB) karena mengandung gambar *inline* `data:image/...;base64,...` yang menyebabkan pembacaan file oleh Agent terpotong (*truncated*).

**Instruksi Wajib Agent di Fase 1 (dan sebelum merevisi UI):**
1. Buat folder kerja sementara `.stitch_clean/` di root proyek (tambahkan `.stitch_clean/` ke `.gitignore`).
2. Jalankan skrip (Python/PowerShell) untuk menyalin seluruh `Edusharev2/**/code.html` ke `.stitch_clean/**/code.html` sambil mengganti semua string `data:image\/[^"'\s)]+` menjadi placeholder `ASSET_IMAGE_PLACEHOLDER`.
3. Pastikan ukuran setiap file di `.stitch_clean/**/code.html` turun di bawah 40 KB sehingga seluruh `<head>` (konfigurasi Tailwind, palet warna, Google Fonts) dan seluruh `<body>` (hierarki DOM, teks, ikon, radius, padding, margin, shadow) terbaca **100% utuh** tanpa terpotong.
4. **Dilarang keras** mengarang atau menebak layout dari nama layar; setiap file XML wajib diturunkan langsung dari `.stitch_clean/<nama_folder>/code.html`.

### B. Aset Visual
Salin aset berikut dari folder `Edusharev2/` ke `app/src/main/res/drawable/` (gunakan penamaan *lowercase* dengan *underscore*):
* `Edusharev2/logo_edushare/screen.png` → `ic_logo_edushare.png`
* `Edusharev2/background_6cce31.jpg/screen.jpeg` → `bg_edushare_pattern.jpg`
* `Edusharev2/ilustrasi_onboarding_1_mahasiswa_belajar/screen.jpeg` → `img_onboarding_1.jpg`
* `Edusharev2/ilustrasi_onboarding_2_berbagi_catatan/screen.jpeg` → `img_onboarding_2.jpg`
* `Edusharev2/ilustrasi_onboarding_3_rating_bookmark/screen.jpeg` → `img_onboarding_3.jpg`
* `Edusharev2/ilustrasi_upload_berhasil_edushare/screen.jpeg` → `img_upload_success.jpg`
* `Edusharev2/foto_profil_mahasiswa_andrew/screen.jpeg` → `img_avatar_default.jpg`

### C. Aturan Translasi Design System Stitch → Android XML (WAJIB)
Sebelum menyentuh layout layar mana pun, baca penuh `.stitch_clean/design_system_guidelines_edushare/code.html` dan terapkan ketentuan berikut:

1. **Warna & Penguncian Tema (`colors.xml` & `themes.xml`):**
   * Ekstrak seluruh kode hex warna (primary, primary-dark/light, secondary, background halaman, surface kartu, border/divider, teks primer, teks sekunder, status success/warning/error, dan warna badge tipe file) dari konfigurasi Tailwind / CSS di `design_system_guidelines_edushare/code.html`.
   * Gunakan tema `Theme.Material3.Light.NoActionBar` (atau `Theme.MaterialComponents.Light.NoActionBar`) dan kunci mode aplikasi ke Light Mode di `BaseActivity` (`AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)`) agar emulator/HP yang memakai Dark Mode tidak merusak warna desain.
   * Atur warna `android:statusBarColor` dan `android:windowLightStatusBar` sesuai warna latar header desain Stitch.
2. **Tipografi & Custom Font (`res/font/`):**
   * Periksa tag `<link href="https://fonts.googleapis.com/...">` dan properti `font-family` di `design_system_guidelines_edushare/code.html`.
   * Unduh atau konfigurasi font yang sama (misal: *Plus Jakarta Sans*, *Inter*, atau *Poppins* dalam bobot Regular, Medium, SemiBold, Bold) ke `res/font/`, lalu pasang sebagai `android:fontFamily` default di `themes.xml` beserta style `TextAppearance.EduShare.*` (Heading, Title, Subtitle, Body, Caption, Badge).
   * Dilarang membiarkan aplikasi jatuh ke font default Roboto jika desain Stitch menggunakan font kustom.
3. **Custom Drawables & Anti-Default Material 3 (`res/drawable/`):**
   * Wajib membuat file XML drawable kustom sesuai elemen visual pada `code.html`, minimal meliputi:
     * Background *card* / container (`bg_card_rounded.xml` dengan radius & stroke sesuai `rounded-*` dan `border-*` di Tailwind).
     * Background *input field* & *search bar* (`bg_input_field.xml`, `bg_search_bar.xml`).
     * Background tombol primer & sekunder (`bg_button_primary.xml`, `bg_button_outline.xml`) — gunakan `MaterialButton` dengan `app:cornerRadius` dan `app:backgroundTint` warna token, atau set `app:backgroundTint="@null"` jika memakai drawable kustom.
     * Background *dashed border* untuk kotak unggah file (`bg_upload_dashed.xml` menggunakan `<stroke android:dashWidth="..." android:dashGap="..." />`).
     * Background *pill badge* / *chip* kategori & tipe file (`bg_badge_pdf.xml`, `bg_badge_docx.xml`, `bg_badge_ppt.xml`, `bg_badge_image.xml`, `bg_chip_selected.xml`, `bg_chip_unselected.xml`).
   * **Bottom Navigation (`activity_main.xml`):** Sesuaikan tinggi, warna latar, border atas/elevasi, warna ikon & label aktif/inaktif (`color/nav_item_color_selector.xml`), dan style indikator aktif agar menyerupai navbar bawah pada `home_edushare/code.html` (dilarang membiarkan warna ungu/pil default Material 3).
4. **Konversi Skala Ukuran Tailwind → Android `dp`/`sp`:**
   * Terjemahkan ukuran spacing & radius secara konsisten (`1 unit Tailwind = 4dp`, misal `p-4 = 16dp`, `gap-3 = 12dp`, `rounded-xl = 12dp`, `rounded-2xl = 16dp`, `rounded-full = 999dp`, `text-sm = 14sp`, `text-base = 16sp`, `text-lg = 18sp`, `text-xl = 20sp`).
5. **Skeleton Loading Nyata:**
   * `view_state_loading.xml` wajib meniru susunan blok kerangka kartu abu-abu membulat dari `.stitch_clean/loading_state_skeleton_edushare/code.html` (bukan sekadar satu `ProgressBar` berputar di tengah layar).

### D. Pemetaan 25 Layar Stitch (`Edusharev2/`)
| Folder Referensi Desain (`Edusharev2/`) | Komponen Android | Layout XML |
| :--- | :--- | :--- |
| `design_system_guidelines_edushare` | Design Tokens (`colors`, `themes`, `dimens`, `font`) | `res/values/*`, `res/font/*` |
| `splash_screen_edushare` | `SplashScreenActivity` | `activity_splash_screen.xml` |
| `onboarding_1_temukan_materi_kuliah` | `Onboarding1Fragment` (dalam `OnboardingActivity`) | `fragment_onboarding_1.xml` |
| `onboarding_2_bagikan_pengetahuanmu` | `Onboarding2Fragment` (dalam `OnboardingActivity`) | `fragment_onboarding_2.xml` |
| `onboarding_3_simpan_materi_favorit` | `Onboarding3Fragment` (dalam `OnboardingActivity`) | `fragment_onboarding_3.xml` |
| `login_edushare` | `LoginActivity` | `activity_login.xml` |
| `register_edushare` | `RegisterActivity` | `activity_register.xml` |
| `home_edushare` | `HomeFragment` + `PublicMaterialsTabFragment` + `item_material.xml` | `fragment_home.xml`, `fragment_tab_public_materials.xml`, `item_material.xml` |
| *(Tambahan Wajib Modul — Room DB)* | `PersonalNotesTabFragment` & `NoteFormActivity` | `fragment_tab_personal_notes.xml`, `activity_note_form.xml`, `item_note.xml` |
| `jelajahi_materi_edushare` | `ExploreFragment` | `fragment_explore.xml` |
| `hasil_pencarian_machine_learning` | `SearchResultActivity` | `activity_search_result.xml` |
| `unggah_materi_edushare` | `UploadFragment` | `fragment_upload.xml` |
| `materi_berhasil_dibagikan_edushare` | `UploadSuccessActivity` | `activity_upload_success.xml` |
| `materi_tersimpan_edushare` | `SavedFragment` | `fragment_saved.xml` |
| `profil_mahasiswa_andrew` | `ProfileFragment` | `fragment_profile.xml` |
| `edit_profil_edushare` | `EditProfileActivity` | `activity_edit_profile.xml` |
| `profil_pengguna_budi_santoso` | `UserProfileActivity` | `activity_user_profile.xml` |
| `detail_materi_machine_learning_dasar_1` & `detail_materi_machine_learning_dasar_2` | `MaterialDetailActivity` (**Instruksi Agent:** baca kedua file bersihnya, bandingkan elemen informasinya, lalu pilih versi terlengkap dan catat alasannya sebelum menulis XML) | `activity_material_detail.xml`, `item_comment.xml` |
| `document_reader_machine_learning_dasar` | `DocumentReaderActivity` | `activity_document_reader.xml` |
| `beri_rating_materi_edushare` | `RateMaterialActivity` / `RateMaterialBottomSheet` | `activity_rate_material.xml` |
| `notifikasi_edushare` | `NotificationActivity` | `activity_notification.xml`, `item_notification.xml` |
| `pengaturan_edushare` | `SettingsActivity` | `activity_settings.xml` |
| `loading_state_skeleton_edushare` | Reusable View (`include`) | `view_state_loading.xml` |
| `empty_states_edushare` | Reusable View (`include`) | `view_state_empty.xml` |
| `error_state_edushare` | Reusable View (`include`) | `view_state_error.xml` |

---

## 4. Spesifikasi Fitur & Alur Pengguna

### 4.1 Alur Pembuka & Autentikasi
1. **Splash Screen:** Menampilkan logo dan elemen visual sesuai `Edusharev2/splash_screen_edushare/code.html` selama ~1,5 detik.
   * Jika `is_onboarding_done == false` → arahkan ke `OnboardingActivity`.
   * Jika `access_token` kosong → arahkan ke `LoginActivity`.
   * Jika sesi valid → arahkan ke `MainActivity`.
2. **Onboarding:** 3 slide (*ViewPager2*) dengan ilustrasi, tipografi, indikator titik (*dot indicator*), serta tombol **Lewati**, **Lanjut**, dan **Mulai Sekarang** sesuai desain `onboarding_1..3`.
3. **Register & Login:** Registrasi dengan Nama Lengkap, Email, Jurusan/Prodi, dan Password ke Supabase Auth (`POST /auth/v1/signup` dengan `data: { full_name, major }`) sehingga trigger Supabase otomatis membuat baris di tabel `profiles`.

### 4.2 Navigasi Utama (`MainActivity`)
Bottom Navigation terdiri dari 5 menu:
1. **Home (`HomeFragment`):**
   * **Header:** Ikuti struktur header `Edusharev2/home_edushare/code.html` (sapaan pengguna, avatar/logo jika ada di desain, ikon **Notifikasi** → `NotificationActivity`, dan tambahkan ikon aksi kompak **Referensi Wikipedia** → `WebViewActivity` dengan style tombol ikon yang identik dengan tombol notifikasi).
   * **Integrasi `TabLayout` + `ViewPager2` (Syarat Modul):** Tempatkan `TabLayout` dengan gaya *segmented pill* atau *minimal underline* menggunakan token warna primer EduShare (latar lembut + indikator membulat) tepat di bawah area header agar tetap harmonis dengan visual `home_edushare`:
     * **Tab 1 — Materi Publik (`PublicMaterialsTabFragment`):** Mempertahankan seluruh seksi visual utama dari `home_edushare/code.html` (misal search bar pintasan, chip kategori, banner/seksi materi populer atau terbaru) yang diisi data dari Supabase menggunakan `item_material.xml` yang persis dengan desain kartu Stitch.
     * **Tab 2 — Catatan Pribadi (`PersonalNotesTabFragment`):** Menampilkan daftar catatan lokal mahasiswa dari Room Database dengan style kartu yang seragam dengan Design System EduShare, dilengkapi FAB (`+`) untuk membuka `NoteFormActivity` (Tambah, Lihat, Edit, Hapus catatan offline).
2. **Jelajahi (`ExploreFragment`):**
   * Mengikuti seluruh elemen visual `Edusharev2/jelajahi_materi_edushare/code.html`: kolom pencarian (judul, mata kuliah), filter kategori & tipe file (`PDF`, `DOCX`, `PPT`, `IMAGE`), daftar materi, serta navigasi ke `SearchResultActivity` (`hasil_pencarian_machine_learning`).
3. **Unggah (`UploadFragment`):**
   * Mengikuti `Edusharev2/unggah_materi_edushare/code.html`: area *dropzone/file picker* bergaris putus-putus (*dashed border*), form Judul Materi, Mata Kuliah, Kategori, Deskripsi, serta **File Picker** (`ActivityResultContracts.OpenDocument` / `GetContent`) untuk `.pdf`, `.docx`, `.ppt`/`.pptx`, `.jpg`/`.png`.
   * File diunggah ke **Supabase Storage** (`bucket: materials`), lalu metadata disimpan ke tabel `materials`. Setelah sukses, berpindah ke `UploadSuccessActivity`.
4. **Tersimpan (`SavedFragment`):**
   * Mengikuti `Edusharev2/materi_tersimpan_edushare/code.html`: daftar materi yang di-bookmark oleh pengguna dari tabel `bookmarks` Supabase dengan dukungan hapus bookmark langsung.
5. **Profil (`ProfileFragment`):**
   * Mengikuti `Edusharev2/profil_mahasiswa_andrew/code.html`: foto profil, nama, jurusan, bio, kartu statistik unggahan, daftar materi yang pernah diunggah (bisa edit/hapus), tombol **Edit Profil** (`EditProfileActivity`), dan tombol **Pengaturan** (`SettingsActivity`, termasuk *Logout*).

### 4.3 Detail Materi, Pembaca Dokumen, Komentar, Rating & WebView
* **Detail Materi (`MaterialDetailActivity`):** Menampilkan informasi materi, badge tipe & ukuran file, kartu pengunggah (bisa diklik menuju `UserProfileActivity`), tombol **Baca Dokumen** (`DocumentReaderActivity`), tombol **Bookmark**, tombol **Beri Rating** (`RateMaterialActivity`), tombol **Cari di Wikipedia** (`WebViewActivity`), serta daftar **Komentar** dengan input tambah komentar dan hapus komentar milik sendiri.
* **Pembaca Dokumen (`DocumentReaderActivity`):**
  * `IMAGE`: tampilkan gambar menggunakan Glide dengan dukungan zoom.
  * `PDF`: tampilkan menggunakan `PdfRenderer` bawaan Android (atau Google Docs Viewer / WebView fallback).
  * `DOCX` / `PPT`: tampilkan pratinjau via WebView (`https://docs.google.com/gview?embedded=true&url=<file_url>`) + tombol unduh/buka di aplikasi eksternal.
* **WebView (`WebViewActivity`):**
  * Default URL: `https://id.wikipedia.org/wiki/Halaman_Utama` (atau menerima `EXTRA_QUERY` untuk membuka `https://id.wikipedia.org/wiki/Special:Search?search=<topik>`).
* **State UI Global:** Setiap layar yang mengambil data dari jaringan wajib memanfaatkan reusable layout `view_state_loading.xml` (skeleton), `view_state_empty.xml`, dan `view_state_error.xml` (dengan tombol *Coba Lagi*).

---

## 5. Skema Database

### A. Supabase (PostgreSQL + Storage)
1. **Tabel `profiles`:** `id` (`uuid`, PK → `auth.users.id`), `full_name`, `email`, `major`, `bio`, `avatar_url`, `created_at`.
2. **Tabel `materials`:** `id` (`uuid`, PK), `user_id` (`uuid`, FK → `profiles.id`), `title`, `course_name`, `category`, `description`, `file_url`, `file_type` (`PDF` | `DOCX` | `PPT` | `IMAGE`), `file_size`, `rating_avg`, `rating_count`, `created_at`.
3. **Tabel `bookmarks`:** `id` (`uuid`, PK), `user_id` (`uuid`, FK), `material_id` (`uuid`, FK), `created_at` (unique pada `user_id, material_id`).
4. **Tabel `comments`:** `id` (`uuid`, PK), `material_id` (`uuid`, FK), `user_id` (`uuid`, FK), `content`, `rating` (`1..5`, nullable), `created_at`.
5. **Tabel `notifications`:** `id` (`uuid`, PK), `user_id` (`uuid`, FK), `title`, `message`, `is_read`, `created_at`.
6. **Storage Buckets:** `materials` (PDF, DOCX, PPT, Image; maks 20 MB) dan `avatars` (Image; maks 5 MB).

### B. Room Database Lokal (Catatan Pribadi)
* **Database:** `AppDatabase` (`edushare_local.db`, version `1`)
* **Entity (`NoteEntity` / tabel `personal_notes`):**
  * `id`: `Int` (`@PrimaryKey(autoGenerate = true)`)
  * `title`: `String`
  * `courseName`: `String`
  * `content`: `String`
  * `updatedAt`: `Long`
* **DAO (`NoteDao`):**
  * `getAllNotes(): Flow<List<NoteEntity>>`
  * `getNoteById(id: Int): NoteEntity?`
  * `insertNote(note: NoteEntity)`
  * `updateNote(note: NoteEntity)`
  * `deleteNote(note: NoteEntity)`

---

## 6. Kontrak REST API Supabase (HTTP via Retrofit2)
Simpan `SUPABASE_URL` dan `SUPABASE_ANON_KEY` di `local.properties` lalu ekspos via `BuildConfig`. Setiap request wajib menyertakan header:
* `apikey: <SUPABASE_ANON_KEY>`
* `Authorization: Bearer <ACCESS_TOKEN_OR_ANON_KEY>`

| Modul | Method & Endpoint Supabase | Fungsi |
| :--- | :--- | :--- |
| **Auth** | `POST /auth/v1/signup` | Registrasi akun baru |
| **Auth** | `POST /auth/v1/token?grant_type=password` | Login dengan email & password |
| **Auth** | `POST /auth/v1/logout` | Logout sesi aktif |
| **Profiles** | `GET /rest/v1/profiles?id=eq.{userId}&select=*` | Ambil profil pengguna sendiri / orang lain |
| **Profiles** | `PATCH /rest/v1/profiles?id=eq.{userId}` | Edit profil & URL avatar |
| **Materials** | `GET /rest/v1/materials?select=*,profiles(full_name,avatar_url)&order=created_at.desc` | Ambil daftar materi publik |
| **Materials** | `GET /rest/v1/materials?or=(title.ilike.*{q}*,course_name.ilike.*{q}*)&select=*,profiles(full_name,avatar_url)` | Pencarian materi |
| **Materials** | `POST /rest/v1/materials` | Unggah metadata materi baru |
| **Materials** | `PATCH /rest/v1/materials?id=eq.{id}` | Edit materi milik sendiri |
| **Materials** | `DELETE /rest/v1/materials?id=eq.{id}` | Hapus materi milik sendiri |
| **Storage** | `POST /storage/v1/object/materials/{fileName}` | Upload binary file (PDF/DOCX/PPT/Image) |
| **Storage** | `POST /storage/v1/object/avatars/{fileName}` | Upload foto profil |
| **Bookmarks** | `GET /rest/v1/bookmarks?user_id=eq.{userId}&select=*,materials(*,profiles(full_name,avatar_url))` | Ambil daftar materi tersimpan |
| **Bookmarks** | `POST /rest/v1/bookmarks` | Tambah bookmark |
| **Bookmarks** | `DELETE /rest/v1/bookmarks?user_id=eq.{userId}&material_id=eq.{materialId}` | Hapus bookmark |
| **Comments** | `GET /rest/v1/comments?material_id=eq.{materialId}&select=*,profiles(full_name,avatar_url)&order=created_at.desc` | Ambil komentar & rating materi |
| **Comments** | `POST /rest/v1/comments` | Tambah komentar / rating |
| **Comments** | `DELETE /rest/v1/comments?id=eq.{id}` | Hapus komentar sendiri |
| **Notifications** | `GET /rest/v1/notifications?user_id=eq.{userId}&order=created_at.desc` | Ambil notifikasi |
| **Notifications** | `PATCH /rest/v1/notifications?id=eq.{id}` | Tandai notifikasi sudah dibaca |

---

## 7. Struktur Package (`com.example.projectuas`)
```text
com.example.projectuas/
├── core/
│   ├── base/           # BaseActivity.kt
│   ├── session/        # SessionManager.kt (SharedPreferences)
│   └── utils/          # FileUtils.kt, DateUtils.kt, UiState.kt
├── data/
│   ├── local/          # AppDatabase.kt, NoteEntity.kt, NoteDao.kt
│   ├── remote/         # RetrofitClient.kt, SupabaseAuthApi.kt, SupabaseRestApi.kt, SupabaseStorageApi.kt
│   ├── model/          # AuthModels, ProfileModel, MaterialModel, BookmarkModel, CommentModel, NotificationModel
│   └── repository/     # AuthRepository, MaterialRepository, NoteRepository, ProfileRepository
└── ui/
    ├── splash/         # SplashScreenActivity
    ├── onboarding/     # OnboardingActivity, OnboardingAdapter, Onboarding1..3Fragment
    ├── auth/           # LoginActivity, RegisterActivity
    ├── main/           # MainActivity (BottomNavigationView)
    ├── home/           # HomeFragment, HomeTabsAdapter, PublicMaterialsTabFragment, PersonalNotesTabFragment, NoteFormActivity, NoteAdapter
    ├── explore/        # ExploreFragment, SearchResultActivity
    ├── upload/         # UploadFragment, UploadSuccessActivity
    ├── saved/          # SavedFragment
    ├── detail/         # MaterialDetailActivity, DocumentReaderActivity, RateMaterialActivity, CommentAdapter
    ├── profile/        # ProfileFragment, EditProfileActivity, UserProfileActivity
    ├── notification/   # NotificationActivity, NotificationAdapter
    ├── settings/       # SettingsActivity
    └── webview/        # WebViewActivity (Wikipedia)