# Product Requirements Document (PRD) — Marginalia

**Nama Produk:** Marginalia  
**Platform:** Android (Mobile)  
**Backend:** Supabase (Auth, PostgreSQL, Storage)  
**Versi Dokumen:** 1.0  
**Tanggal:** 6 Desember 2026  

---

## 1. Latar Belakang & Tujuan Produk

**Marginalia** adalah aplikasi mobile **Forum & Katalog Buku** bergaya *MyAnimeList (MAL)* dan *Goodreads* yang menjadi wadah bagi pembaca buku untuk:
1. Menjelajahi katalog buku dan melacak status baca (*Plan to Read*, *Reading*, *Completed*, *Dropped*).
2. Membaca dan menulis ulasan (*review*) beserta rating buku.
3. Berdiskusi melalui forum *thread* (baik terkait buku tertentu maupun topik umum).
4. Membangun identitas pembaca melalui **Showcase Profile** (statistik baca, buku favorit, rak buku, dan riwayat aktivitas).

### Tujuan Utama
- Menyediakan platform komunitas buku mobile yang terstruktur antara **katalog buku**, **diskusi forum**, dan **profil pembaca**.
- Memisahkan peran **Client (Reader)** dan **Admin (Curator/Moderator)** agar kualitas data katalog buku dan diskusi komunitas tetap terjaga.

---

## 2. Pembagian Tim & Kepemilikan Fitur

| Fitur / Modul | PIC | Ruang Lingkup Utama |
| :--- | :--- | :--- |
| **Autentikasi** | Alif | Register, Login, Logout, Reset Password, Session Management, Trigger auto-create profile. |
| **Thread Forum** | Alif | Buat, baca, edit, hapus thread diskusi (terkait buku atau umum), filter/pencarian thread berdasarkan genre buku, title buku, keduanya, atau tidak keduanya, Upvote & Downvote thread, Follow thread (User). |
| **CRUD Buku** | Panji | Katalog buku, pencarian & filter genre, detail buku, manajemen tambah/ubah/hapus buku & cover (Admin). |
| **CRUD Review & Comment** | Murfid | Review & rating buku, komentar pada thread, serta moderasi hapus oleh Admin. |
| **Showcase Profile** | Mifzal | Profil pribadi & publik, edit profil & avatar, reading stats, favorite books showcase, tab shelf/reviews/threads. |

---

## 3. Target Pengguna (User Personas)

1. **Client (Pembaca / Member)**
   - Ingin mencari rekomendasi buku, mencatat progres bacaan, berbagi opini lewat review/rating, berdiskusi di forum thread, serta memamerkan selera bacaannya di Showcase Profile.
2. **Admin (Moderator / Kurator)**
   - Bertanggung jawab menjaga kelengkapan dan akurasi katalog buku (CRUD Buku) serta memoderasi konten komunitas (menghapus review/komentar/thread yang melanggar aturan, melakukan pin thread penting).

---

## 4. Ruang Lingkup Fitur & Kebutuhan Produk

### 4.1 Autentikasi *(PIC: Alif)*
- **Register**: Pendaftaran akun baru menggunakan email, password, dan username. Sistem otomatis membuat record di tabel `profiles`.
- **Login & Auto-Session**: Masuk menggunakan email dan password; sesi tersimpan otomatis.
- **Logout**: Keluar dari sesi aktif dan mengarahkan kembali ke halaman beranda tanpa sesi akun aktif.
- **Role-based UI**: Membedakan tampilan Client dan Admin berdasarkan kolom `role` pada `profiles`.

### 4.2 Katalog & CRUD Buku *(PIC: Panji)*
- **Daftar Buku (Client & Admin)**: Menampilkan daftar buku dengan cover, judul, penulis, genre, dan rating rata-rata. Mendukung pencarian (*search*) dan filter genre.
- **Detail Buku**: Menampilkan sinopsis, info penerbitan, jumlah halaman, rata-rata rating, tombol aksi *Reading List* & *Favorite*, daftar review, dan thread terkait buku tersebut.
- **CRUD Buku (Admin Only)**:
  - Menambah buku baru beserta upload gambar cover ke Supabase Storage.
  - Mengubah metadata buku dan mengganti cover.
  - Menghapus buku dari katalog.

### 4.3 Review & Comment *(PIC: Murfid)*
- **Review Buku (Client)**:
  - Menulis review teks disertai rating (skala 1–5 atau 1–10) pada halaman Detail Buku (maksimal 1 review per user per buku).
  - Mengedit dan menghapus review milik sendiri.
- **Komentar Thread (Client)**:
  - Mengirim balasan/komentar pada halaman Detail Thread.
  - Mengedit dan menghapus komentar milik sendiri.
- **Moderasi (Admin Only)**:
  - Menghapus review atau komentar yang melanggar aturan komunitas.

### 4.4 Forum Thread *(PIC: Alif)*
- **Daftar Thread**: Menampilkan daftar thread dengan bentuk card yang berisi title thread, deskripsi singkat yang diambil dari deskripsi utama thread, title dan genre buku, jumlah up/downvote yang dimiliki thread, serta jumlah komen thread terkait. Apabila user tidak menginputkan buku maka tampilan title dan genre diganti menjadi tanda strip (`-`).
- **Filter Thread**: Mengurutkan thread terbaru, top berdasarkan jumlah upvote, ramai berdasarkan jumlah komen, serta thread yang diikuti.
- **Buat Thread**: User dapat membuat thread baru dengan judul, isi diskusi, dan opsional menautkan satu buku dari katalog. Jika buku ditambahkan, maka data title dan genre akan diambil dan ditampilkan pada daftar thread.
- **Edit & Hapus Thread**: Pembuat thread dapat mengubah atau menghapus thread miliknya.
- **Follow Thread**: User dapat mengikuti sebuah Thread yang akan ditampilkan pada halaman thread nantinya. Dimana thread dengan konten terbaru akan ditampilkan paling atas dari semua list thread yang telah diikuti.
- **Search Thread**: Pencarian berdasarkan title, genre, keduanya, atau tidak keduanya.

### 4.5 Showcase Profile *(PIC: Mifzal)*
- **Own Profile & Public Profile**:
  - User dapat melihat profilnya sendiri melalui tab **Profile**, serta mengunjungi profil user lain dengan menekan avatar/username pada review, thread, atau komentar.
- **Identitas & Bio**:
  - Menampilkan avatar, `display_name`, `@username`, badge role, bio singkat, dan *favorite quote*.
- **Reading Statistics**:
  - Menampilkan ringkasan statistik pembaca: jumlah buku *Completed*, *Reading*, *Plan to Read*, *Dropped*, total review, dan total thread.
- **Favorite Books Showcase**:
  - Menampilkan daftar buku favorit unggulan user (maks. 4–6 buku) ala *MyAnimeList Favorites*; mengetuk buku langsung membuka halaman Detail Buku.
- **Activity Tabs**:
  - **Shelf**: Daftar buku user dikelompokkan berdasarkan status baca.
  - **Reviews**: Daftar review buku yang pernah ditulis user.
  - **Threads**: Daftar thread diskusi yang pernah dibuat user.
- **Edit Profile (Own Profile Only)**:
  - Mengubah `display_name`, `username`, `bio`, `favorite_quote`, mengunggah avatar baru, dan mengelola buku favorit.

---

## 5. User Flow Utama

```mermaid
flowchart TD
    A["Splash / Cek Session"] -->|Belum Login| B["Login / Register"]
    B -->|Sukses| C["Home / Explore Buku"]
    A -->|Sudah Login| C

    C -->|Pilih Buku| D["Detail Buku"]
    D -->|Update Status / Favorite| E["Reading List / Showcase"]
    D -->|Tulis / Baca| F["Review & Rating"]
    D -->|Lihat / Buat| G["Thread Diskusi Buku"]

    C -->|Tab Forum| H["Daftar Thread"]
    H -->|Pilih Thread| I["Detail Thread & Komentar"]
    I -->|Tap User| J["Public Showcase Profile"]
    F -->|Tap User| J

    C -->|Tab Profile| K["Own Showcase Profile"]
    K -->|Edit| L["Edit Profile & Avatar"]

    C -->|Role == Admin| M["Admin Panel"]
    M --> N["CRUD Buku & Moderasi Konten"]
```

---

## 6. Kriteria Keberhasilan (Success Metrics)

| Aspek | Indikator Keberhasilan |
| :--- | :--- |
| **Fungsionalitas Core** | Seluruh alur Client (Auth, Browse Buku, Review, Thread (Ikut atau buat diskusi), Showcase Profile) berjalan end-to-end dengan Supabase tanpa error. |
| **Akses & Keamanan** | RLS Supabase aktif: Client tidak bisa memodifikasi data milik user lain atau melakukan CRUD buku; Admin memiliki akses penuh sesuai kebijakan. |
| **Integrasi Antar Modul** | Tap user di Review/Thread membuka Public Profile; tap buku di Showcase Profile membuka Detail Buku; perubahan Reading List langsung memperbarui statistik di Profile. |

---

## 7. Di Luar Ruang Lingkup (Out of Scope v1.0)
- Real-time chat / Direct Message antar pengguna.
- Push notification (FCM).
- Sistem follow/friend request & social feed berbasis follower.
- Pembayaran atau penjualan e-book.

---

## 8. Perubahan Hasil Evaluasi PRD

### Alif:
1. Flow utama bisa saja dimulai dari eksplorasi awal user tanpa akun. Tetapi ketika user ingin memberikan review atau menuju halaman akun, maka aplikasi akan menampilkan permintaan login. Secara teknis, flow awal untuk bisa akses semua konten tetap dari login/daftar akun.
2. Fitur pin thread oleh admin dihapus dan diganti menjadi fitur follow thread oleh user.
