package com.example.marginalia

/** Nama rute untuk setiap halaman (dipakai oleh NavHost di MainActivity). */
object NavDestination {
    const val Beranda = "beranda_screen"
    const val CariBuku = "book_search"
    const val Masuk = "masuk_screen"
    const val Daftar = "daftar_screen"
    const val LupaKataSandi = "lupa_kata_sandi_screen"

    // Showcase Profile & Integrasi (SPS Section 5)
    const val Profil = "profile"
    const val ProfilPublik = "profile/{userId}"
    const val EditProfil = "edit_profile"
    const val PilihBukuFavorit = "edit_profile/favorites"
    const val DetailBuku = "book_detail/{bookId}"
    const val DaftarBaca = "reading_list"

    fun profilPublikRoute(userId: String): String = "profile/$userId"
    fun detailBukuRoute(bookId: String): String = "book_detail/$bookId"

    // Form Buku
    const val TambahBuku = "add_book_screen"
    const val EditBuku = "edit_book_screen/{bookId}"
    fun editBukuRoute(bookId: String): String = "edit_book_screen/$bookId"

    // Routes Thread
    const val Thread = "thread_screen"
    const val CariThread = "cari_thread_screen"
    const val BuatThread = "buat_thread_screen"
    const val EditThread = "edit_thread_screen/{threadId}"
    fun editThreadRoute(threadId: String) = "edit_thread_screen/$threadId"
    const val DetailThread = "detail_thread_screen/{threadId}"
    fun detailThreadRoute(threadId: String) = "detail_thread_screen/$threadId"
}
