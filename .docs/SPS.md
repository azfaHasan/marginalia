# Software Product Specification (SPS) — Marginalia

**Nama Sistem:** Marginalia  
**Package Name:** `com.example.marginalia`  
**Platform Target:** Android (Min SDK 24, Target/Compile SDK 37)  
**Versi Dokumen:** 1.0  
**Tanggal:** 6 Desember 2026  

---

## 1. Arsitektur & Tech Stack

### 1.1 Tech Stack Aplikasi Android (Client & Admin)
Berdasarkan konfigurasi proyek (`app/build.gradle.kts` & `gradle/libs.versions.toml`):
- **Bahasa Pemrograman:** Kotlin `2.2.10` (Java Compatibility 11)
- **Android Gradle Plugin:** `9.3.3`
- **UI Framework:** Jetpack Compose + Material 3 (`androidx.compose.bom` `2026.02.01`)
- **Arsitektur Aplikasi:** MVVM (*Model - View - ViewModel*) dengan unidirectional data flow (`StateFlow` / `UiState`).

**Rekomendasi Dependency Tambahan (Disepakati Tim):**
- **Backend SDK:** `io.github.jan-tennert.supabase` (`gotrue-kt` / `auth-kt`, `postgrest-kt`, `storage-kt`) + HTTP Engine `ktor-client-android` atau `ktor-client-okhttp`.
- **Serialisasi:** `org.jetbrains.kotlinx:kotlinx-serialization-json`.
- **Navigasi:** `androidx.navigation:navigation-compose`.
- **Image Loading:** `io.coil-kt:coil-compose` (untuk avatar dan cover buku).

### 1.2 Arsitektur Folder yang Disarankan
```text
com.example.marginalia/
├── data/
│   ├── remote/          # SupabaseClient provider
│   ├── model/           # @Serializable data classes (Profile, Book, Review, Thread, dll.)
│   └── repository/      # AuthRepository, BookRepository, ReviewRepository, ThreadRepository, ProfileRepository
├── ui/
│   ├── navigation/      # AppNavGraph & Routes
│   ├── theme/           # Color, Theme, Type
│   ├── auth/            # LoginScreen, RegisterScreen (Alif)
│   ├── book/            # BookListScreen, BookDetailScreen, AdminBookFormScreen (Panji)
│   ├── forum/           # ThreadListScreen, ThreadDetailScreen, CreateThreadScreen (Alif & Murfid)
│   ├── review/          # ReviewSection, ReviewFormDialog (Murfid)
│   └── profile/         # ProfileScreen, EditProfileScreen, ProfileViewModel (Mifzal)
└── MainActivity.kt
```

---

## 2. Spesifikasi Kebutuhan Fungsional

| ID | Modul | Deskripsi Kebutuhan | Aktor |
| :--- | :--- | :--- | :--- |
| **FR-01** | Auth | Sistem menyediakan registrasi akun dengan email, password, dan username unik. | Client |
| **FR-02** | Auth | Sistem menyediakan login, logout, dan persistensi sesi pengguna. | Client, Admin |
| **FR-03** | Books | Sistem menampilkan daftar buku dengan pencarian judul/penulis dan filter genre. | Client, Admin |
| **FR-04** | Books | Sistem menampilkan detail buku beserta rata-rata rating, review, dan thread terkait. | Client, Admin |
| **FR-05** | Books | Admin dapat menambah, mengubah, dan menghapus buku termasuk mengunggah cover. | Admin |
| **FR-06** | Reading List | Client dapat menambahkan/mengubah status baca buku dan menandai buku sebagai favorit. | Client |
| **FR-07** | Review | Client dapat membuat (1 per buku), mengedit, dan menghapus review + rating. | Client |
| **FR-08** | Review | Admin dapat menghapus review mana pun untuk keperluan moderasi. | Admin |
| **FR-09** | Thread | Client dapat membuat, mengedit, dan menghapus thread diskusi (opsional tertaut ke buku). | Client |
| **FR-10** | Thread | Admin dapat melakukan pin/unpin dan menghapus thread mana pun. | Admin |
| **FR-11** | Comment | Client dapat membuat, mengedit, dan menghapus komentar pada thread; Admin dapat menghapus komentar. | Client, Admin |
| **FR-12** | Profile | Sistem menampilkan Showcase Profile (own & public) berisi identitas, statistik baca, buku favorit, serta tab shelf, reviews, dan threads. | Client, Admin |
| **FR-13** | Profile | Pemilik profil dapat mengedit `display_name`, `username`, `bio`, `favorite_quote`, avatar, dan daftar buku favorit. | Client, Admin |

---

## 3. Spesifikasi Kebutuhan Non-Fungsional

1. **Keamanan (Security):**
   - Seluruh akses tabel dilindungi oleh **Supabase Row Level Security (RLS)**.
   - Kredensial `SUPABASE_URL` dan `SUPABASE_ANON_KEY` disimpan di `local.properties` dan diekspos melalui `BuildConfig` (tidak di-commit ke Git).
   - Validasi role `admin` dilakukan di sisi database (RLS policy), bukan hanya di UI.
2. **Performa (Performance):**
   - Gambar avatar dan cover buku di-cache menggunakan Coil dan dikompresi sebelum diunggah ke Supabase Storage.
   - Query daftar buku, thread, dan review menggunakan paginasi atau limit agar responsif di jaringan mobile.
3. **Usability:**
   - Mengikuti pedoman Material Design 3, mendukung state `Loading`, `Success`, `Empty`, dan `Error` pada setiap layar.

---

## 4. Desain Database (Supabase / PostgreSQL)

### 4.1 Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    PROFILES ||--o{ READING_LIST : "tracks"
    BOOKS ||--o{ READING_LIST : "in"
    PROFILES ||--o{ REVIEWS : "writes"
    BOOKS ||--o{ REVIEWS : "has"
    PROFILES ||--o{ THREADS : "creates"
    BOOKS ||--o{ THREADS : "discusses"
    THREADS ||--o{ THREAD_COMMENTS : "has"
    PROFILES ||--o{ THREAD_COMMENTS : "writes"
    PROFILES ||--o{ BOOKS : "created_by"

    PROFILES {
        uuid id PK
        text username UK
        text display_name
        text bio
        text avatar_url
        text favorite_quote
        text role
        timestamptz created_at
    }

    BOOKS {
        uuid id PK
        text title
        text author
        text synopsis
        text cover_url
        text[] genres
        int published_year
        int page_count
        uuid created_by FK
        timestamptz created_at
    }

    READING_LIST {
        uuid id PK
        uuid user_id FK
        uuid book_id FK
        text status
        boolean is_favorite
        timestamptz updated_at
    }

    REVIEWS {
        uuid id PK
        uuid user_id FK
        uuid book_id FK
        int rating
        text content
        timestamptz created_at
        timestamptz updated_at
    }

    THREADS {
        uuid id PK
        uuid user_id FK
        uuid book_id FK
        text title
        text body
        boolean is_pinned
        timestamptz created_at
    }

    THREAD_COMMENTS {
        uuid id PK
        uuid thread_id FK
        uuid user_id FK
        text content
        timestamptz created_at
    }
```

### 4.2 Skema SQL Referensi (Supabase)

```sql
-- 1. PROFILES
create table public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  username text unique not null,
  display_name text,
  bio text,
  avatar_url text,
  favorite_quote text,
  role text not null default 'client' check (role in ('client', 'admin')),
  created_at timestamptz not null default now()
);

-- 2. BOOKS
create table public.books (
  id uuid primary key default gen_random_uuid(),
  title text not null,
  author text not null,
  synopsis text,
  cover_url text,
  genres text[] default '{}',
  published_year int,
  page_count int,
  created_by uuid references public.profiles(id) on delete set null,
  created_at timestamptz not null default now()
);

-- 3. READING LIST (Status Baca & Favorite Showcase)
create table public.reading_list (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  book_id uuid not null references public.books(id) on delete cascade,
  status text not null check (status in ('plan_to_read', 'reading', 'completed', 'dropped')),
  is_favorite boolean not null default false,
  updated_at timestamptz not null default now(),
  unique (user_id, book_id)
);

-- 4. REVIEWS
create table public.reviews (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  book_id uuid not null references public.books(id) on delete cascade,
  rating int not null check (rating between 1 and 5),
  content text not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz,
  unique (user_id, book_id)
);

-- 5. THREADS
create table public.threads (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  book_id uuid references public.books(id) on delete set null,
  title text not null,
  body text not null,
  is_pinned boolean not null default false,
  created_at timestamptz not null default now()
);

-- 6. THREAD COMMENTS
create table public.thread_comments (
  id uuid primary key default gen_random_uuid(),
  thread_id uuid not null references public.threads(id) on delete cascade,
  user_id uuid not null references public.profiles(id) on delete cascade,
  content text not null,
  created_at timestamptz not null default now()
);
```

### 4.3 Supabase Storage Buckets
| Bucket | Akses Baca | Akses Tulis / Hapus | Penggunaan |
| :--- | :--- | :--- | :--- |
| `avatars` | Public | Authenticated user hanya untuk folder/file miliknya (`auth.uid()`) | Foto profil user (Showcase Profile). |
| `book-covers` | Public | Hanya user dengan `role = 'admin'` | Gambar sampul buku (CRUD Buku). |

### 4.4 Ringkasan Kebijakan RLS (Row Level Security)
- **Semua tabel (`profiles`, `books`, `reading_list`, `reviews`, `threads`, `thread_comments`)**: Aktifkan RLS (`ALTER TABLE ... ENABLE ROW LEVEL SECURITY`).
- **SELECT**: Diizinkan untuk semua user terautentikasi (atau publik).
- **INSERT / UPDATE / DELETE Client**:
  - `profiles`: Hanya `auth.uid() = id` (kolom `role` tidak boleh diubah oleh client melalui policy/trigger).
  - `reading_list`, `reviews`, `threads`, `thread_comments`: Hanya jika `auth.uid() = user_id`.
- **Admin Override**:
  - Helper function `is_admin()` yang mengecek `exists (select 1 from public.profiles where id = auth.uid() and role = 'admin')`.
  - Digunakan untuk mengizinkan `INSERT/UPDATE/DELETE` pada `books`, `UPDATE` `is_pinned` pada `threads`, serta `DELETE` moderasi pada `reviews`, `threads`, dan `thread_comments`.

---

## 5. Kontrak Integrasi Antar Modul (Fokus Showcase Profile)

Agar modul **Showcase Profile** (`feat/profile`) dapat terintegrasi mulus dengan modul lain:
1. **Navigasi Masuk ke Profile:**
   - Route `profile` (tanpa argumen / `userId = null`) → menampilkan profil user yang sedang login (*Own Profile*).
   - Route `profile/{userId}` → menampilkan profil publik user tersebut (*Public Profile*, read-only).
2. **Navigasi Keluar dari Profile:**
   - Tap item buku di **Favorite Books** atau tab **Shelf** → navigasi ke `book_detail/{bookId}` (modul Panji).
   - Tap item di tab **Threads** → navigasi ke `thread_detail/{threadId}` (modul Alif).
   - Tap item di tab **Reviews** → navigasi ke `book_detail/{bookId}` (modul Panji/Murfid).
3. **Trigger Pembuatan Profil (Koordinasi dengan Auth — Alif):**
   - Pastikan saat register di Supabase Auth, `username` dikirim lewat `user_metadata` dan ditangkap oleh trigger `on_auth_user_created` untuk mengisi `public.profiles`.
