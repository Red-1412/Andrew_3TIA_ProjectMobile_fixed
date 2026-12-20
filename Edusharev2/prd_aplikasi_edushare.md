# PRD: Aplikasi Android EduShare (`ProjectUAS`)

## 1. Identitas Proyek & Konfigurasi Awal
Proyek dibangun dari nol menggunakan template **Empty Views Activity** di Android Studio dengan konfigurasi berikut:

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
| **`BaseActivity`** | Parent class untuk seluruh Activity (pengaturan edge-to-edge/status bar, helper Toast/Snackbar, pengecekan sesi login). |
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

## 3. Pemetaan Desain Stitch (`EdushareV2.zip`) ke Komponen Android
Agent wajib mengekstrak token warna, tipografi, radius, dan spacing dari `design_system_guidelines_edushare/code.html` ke dalam `res/values/colors.xml`, `res/values/themes.xml`, dan `res/values/dimens.xml` sebelum membuat layout layar.

### A. Aset Visual
Salin dan konversi aset berikut dari folder `stitch_migrated_copy_of_dushare_student_notes_app/` ke `res/drawable/` (gunakan penamaan *lowercase* dengan *underscore*):
* `logo_edushare/screen.png` → `ic_logo_edushare.png`
* `background_6cce31.jpg/screen.jpeg` → `bg_edushare_pattern.jpg`
* `ilustrasi_onboarding_1_mahasiswa_belajar/screen.jpeg` → `img_onboarding_1.jpg`
* `ilustrasi_onboarding_2_berbagi_catatan/screen.jpeg` → `img_onboarding_2.jpg`
* `ilustrasi_onboarding_3_rating_bookmark/screen.jpeg` → `img_onboarding_3.jpg`
* `ilustrasi_upload_berhasil_edushare/screen.jpeg` → `img_upload_success.jpg`
* `foto_profil_mahasiswa_andrew/screen.jpeg` → `img_avatar_default.jpg`

### B. Pemetaan 25 Layar Stitch
| Folder Referensi Desain (`stitch_migrated_copy_of_dushare_student_notes_app/`) | Komponen Android | Layout XML |
| :--- | :--- | :--- |
| `design_system_guidelines_edushare` | Design Tokens (`colors`, `themes`, `styles`) | `res/values/*` |
| `splash_screen_edushare` | `SplashScreenActivity` | `activity_splash_screen.xml` |
| `onboarding_1_temukan_materi_kuliah` | `Onboarding1Fragment` (dalam `OnboardingActivity`) | `fragment_onboarding_1.xml` |
| `onboarding_2_bagikan_pengetahuanmu` | `Onboarding2Fragment` (dalam `OnboardingActivity`) | `fragment_onboarding_2.xml` |
| `onboarding_3_simpan_materi_favorit` | `Onboarding3Fragment` (dalam `OnboardingActivity`) | `fragment_onboarding_3.xml` |
| `login_edushare` | `LoginActivity` | `activity_login.xml` |
| `register_edushare` | `RegisterActivity` | `activity_register.xml` |
| `home_edushare` | `HomeFragment` + `PublicMaterialsTabFragment` | `fragment_home.xml`, `fragment_tab_public_materials.xml` |
| *(Tambahan Wajib Modul — Room DB)* | `PersonalNotesTabFragment` & `NoteFormActivity` | `fragment_tab_personal_notes.xml`, `activity_note_form.xml` |
| `jelajahi_materi_edushare` | `ExploreFragment` | `fragment_explore.xml` |
| `hasil_pencarian_machine_learning` | `SearchResultActivity` | `activity_search_result.xml` |
| `unggah_materi_edushare` | `UploadFragment` | `fragment_upload.xml` |
| `materi_berhasil_dibagikan_edushare` | `UploadSuccessActivity` | `activity_upload_success.xml` |
| `materi_tersimpan_edushare` | `SavedFragment` | `fragment_saved.xml` |
| `profil_mahasiswa_andrew` | `ProfileFragment` | `fragment_profile.xml` |
| `edit_profil_edushare` | `EditProfileActivity` | `activity_edit_profile.xml` |
| `profil_pengguna_budi_santoso` | `UserProfileActivity` | `activity_user_profile.xml` |
| `detail_materi_machine_learning_dasar_1` & `detail_materi_machine_learning_dasar_2` | `MaterialDetailActivity` (**Instruksi Agent:** keduanya adalah desain alternatif halaman yang sama; bandingkan keduanya dan gunakan versi yang elemen informasinya paling lengkap) | `activity_material_detail.xml` |
| `document_reader_machine_learning_dasar` | `DocumentReaderActivity` | `activity_document_reader.xml` |
| `beri_rating_materi_edushare` | `RateMaterialActivity` / `RateMaterialBottomSheet` | `activity_rate_material.xml` |
| `notifikasi_edushare` | `NotificationActivity` | `activity_notification.xml` |
| `pengaturan_edushare` | `SettingsActivity` | `activity_settings.xml` |
| `loading_state_skeleton_edushare` | Reusable View (`include`) | `view_state_loading.xml` |
| `empty_states_edushare` | Reusable View (`include`) | `view_state_empty.xml` |
| `error_state_edushare` | Reusable View (`include`) | `view_state_error.xml` |

---

## 4. Spesifikasi Fitur & Alur Pengguna

### 4.1 Alur Pembuka & Autentikasi
1. **Splash Screen:** Menampilkan logo EduShare selama ~1,5 detik.
   * Jika `is_onboarding_done == false` → arahkan ke `OnboardingActivity`.
   * Jika `access_token` kosong → arahkan ke `LoginActivity`.
   * Jika sesi valid → arahkan ke `MainActivity`.
2. **Onboarding:** 3 slide (*ViewPager2*) dengan tombol **Lewati**, **Lanjut**, dan **Mulai Sekarang**.
3. **Register & Login:** Registrasi dengan Nama Lengkap, Email, Jurusan/Prodi, dan Password ke Supabase Auth (`POST /auth/v1/signup` dengan `data: { full_name, major }`) sehingga trigger Supabase otomatis membuat baris di tabel `profiles`.

### 4.2 Navigasi Utama (`MainActivity`)
Bottom Navigation terdiri dari 5 menu:
1. **Home (`HomeFragment`):**
   * Header: sapaan pengguna, ikon **Notifikasi** (`NotificationActivity`), dan tombol cepat **Referensi Wikipedia** (`WebViewActivity`).
   * Menggunakan **`TabLayout` + `ViewPager2`** dengan 2 Tab:
     * **Tab 1 — Materi Publik:** Menampilkan materi populer/terbaru dari Supabase (berdasarkan desain `home_edushare`).
     * **Tab 2 — Catatan Pribadi (Room DB):** Menampilkan daftar catatan lokal mahasiswa dari Room Database lengkap dengan FAB (`+`) untuk membuka `NoteFormActivity` (Tambah, Lihat, Edit, Hapus catatan offline).
2. **Jelajahi (`ExploreFragment`):**
   * Pencarian materi (judul, mata kuliah), filter kategori & tipe file (`PDF`, `DOCX`, `PPT`, `IMAGE`), serta halaman hasil pencarian (`SearchResultActivity`).
3. **Unggah (`UploadFragment`):**
   * Form input: Judul Materi, Mata Kuliah, Kategori, Deskripsi, serta **File Picker** (`ActivityResultContracts.OpenDocument` / `GetContent`) yang mendukung dokumen `.pdf`, `.docx`, `.ppt`/`.pptx`, serta foto catatan (`.jpg`/`.png`).
   * File diunggah ke **Supabase Storage** (`bucket: materials`), lalu metadata disimpan ke tabel `materials`.
   * Setelah sukses, berpindah ke `UploadSuccessActivity`.
4. **Tersimpan (`SavedFragment`):**
   * Menampilkan daftar materi yang di-bookmark oleh pengguna dari tabel `bookmarks` Supabase (mendukung hapus bookmark langsung).
5. **Profil (`ProfileFragment`):**
   * Menampilkan foto profil, nama, jurusan, bio, statistik unggahan, daftar materi yang pernah diunggah (bisa edit/hapus), tombol **Edit Profil** (`EditProfileActivity`), dan tombol **Pengaturan** (`SettingsActivity`, termasuk *Logout*).

### 4.3 Detail Materi, Pembaca Dokumen, Komentar, Rating & WebView
* **Detail Materi (`MaterialDetailActivity`):** Menampilkan informasi materi, tipe & ukuran file, nama pengunggah (bisa diklik menuju `UserProfileActivity`), tombol **Baca Dokumen** (`DocumentReaderActivity`), tombol **Bookmark**, tombol **Beri Rating** (`RateMaterialActivity`), tombol **Cari di Wikipedia** (`WebViewActivity`), serta daftar **Komentar** dengan input tambah komentar dan hapus komentar milik sendiri.
* **Pembaca Dokumen (`DocumentReaderActivity`):**
  * Jika tipe file `IMAGE`: tampilkan gambar menggunakan Glide dengan dukungan zoom.
  * Jika tipe file `PDF`: tampilkan menggunakan `PdfRenderer` bawaan Android (atau Google Docs Viewer / WebView fallback).
  * Jika tipe file `DOCX` / `PPT`: tampilkan pratinjau via WebView (`https://docs.google.com/gview?embedded=true&url=<file_url>`) + tombol unduh/buka di aplikasi eksternal.
* **WebView (`WebViewActivity`):**
  * Default URL: `https://id.wikipedia.org/wiki/Halaman_Utama` (atau menerima `EXTRA_QUERY` untuk membuka `https://id.wikipedia.org/wiki/Special:Search?search=<topik>`).
* **State UI Global:** Setiap layar yang mengambil data dari jaringan wajib memanfaatkan reusable layout `view_state_loading.xml`, `view_state_empty.xml`, dan `view_state_error.xml` (dengan tombol *Coba Lagi*).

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
```

---

## 8. Rencana Eksekusi Bertahap (Task Breakdown untuk Antigravity)
Eksekusi proyek secara berurutan per fase dan pastikan proyek selalu berhasil di-compile (`./gradlew assembleDebug`) di akhir setiap fase:

1. **Fase 1 — Setup Proyek & Design System:** Konfigurasi `build.gradle.kts` (ViewBinding, KSP, Room, Retrofit2, OkHttp, Gson, Glide, Coroutines, Material3, ViewPager2), konfigurasi `local.properties`/`BuildConfig` untuk Supabase, impor aset drawable, dan translasi `design_system_guidelines_edushare` ke `res/values/`.
2. **Fase 2 — Core, Room DB & Network Layer:** Buat `BaseActivity`, `SessionManager`, `AppDatabase` + `NoteEntity` + `NoteDao`, serta `RetrofitClient` + seluruh interface REST API Supabase dan Repository.
3. **Fase 3 — Splash, Onboarding & Autentikasi:** Implementasikan `SplashScreenActivity`, `OnboardingActivity` (3 Fragment), `LoginActivity`, dan `RegisterActivity`.
4. **Fase 4 — MainActivity, Home (`TabLayout`), & Catatan Pribadi (Room CRUD):** Implementasikan Bottom Navigation 5 tab, `HomeFragment` dengan `TabLayout` + `ViewPager2`, daftar Materi Publik, serta CRUD penuh Catatan Pribadi (Room) + `NoteFormActivity`.
5. **Fase 5 — Jelajahi, Unggah File & Tersimpan:** Implementasikan `ExploreFragment`, `SearchResultActivity`, `UploadFragment` (PDF/DOCX/PPT/Image ke Supabase Storage), `UploadSuccessActivity`, dan `SavedFragment` (Bookmark CRUD).
6. **Fase 6 — Detail Materi, Document Reader, Komentar/Rating & WebView:** Bandingkan `detail_materi_machine_learning_dasar_1` dan `_2`, implementasikan versi terlengkap di `MaterialDetailActivity`, `DocumentReaderActivity`, `RateMaterialActivity`, serta `WebViewActivity` (Wikipedia).
7. **Fase 7 — Profil, Edit Profil, Profil Pengguna Lain, Notifikasi & Pengaturan:** Implementasikan `ProfileFragment`, `EditProfileActivity`, `UserProfileActivity`, `NotificationActivity`, dan `SettingsActivity`.
8. **Fase 8 — Polish State UI & Verifikasi Akhir:** Pasang reusable `view_state_loading`, `view_state_empty`, dan `view_state_error` di semua layar data, lalu verifikasi seluruh alur navigasi dan CRUD.

---

## 9. Aturan & Guardrails untuk Agent Antigravity
* **Wajib XML + ViewBinding:** Jangan pernah menambahkan dependensi atau menulis kode Jetpack Compose.
* **Kepatuhan Desain Stitch:** Sebelum menulis file layout XML untuk suatu layar, selalu baca file `code.html` yang sesuai di folder `stitch_migrated_copy_of_dushare_student_notes_app/` agar warna, hierarki, ikon, dan tata letak konsisten.
* **Keamanan Kredensial:** Jangan pernah melakukan *hardcode* `SUPABASE_URL` atau `SUPABASE_ANON_KEY` di kode Kotlin; baca dari `BuildConfig`.
* **Penanganan Error:** Selalu bungkus panggilan jaringan dan Room dalam `try-catch` dengan `lifecycleScope` (Coroutines) agar aplikasi tidak *force close* saat koneksi terputus.

* **Standar Layout XML:** Gunakan ConstraintLayout sebagai root layout utama (atau di dalam NestedScrollView untuk layar yang dapat di-scroll) dan untuk item layout RecyclerView agar hierarki view tetap rata (flat hierarchy). Hindari penggunaan LinearLayout bertingkat (nested) atau RelativeLayout kecuali benar-benar diperlukan (seperti CoordinatorLayout untuk AppBarLayout/FAB).