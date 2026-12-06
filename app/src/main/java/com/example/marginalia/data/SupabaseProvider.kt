package com.example.marginalia.data

import com.example.marginalia.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Satu-satunya SupabaseClient di aplikasi.
 * URL & kunci diambil dari local.properties (SUPABASE_URL dan SUPABASE_KEY) lewat BuildConfig.
 */
object SupabaseProvider {
    val isConfigured: Boolean =
        BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_KEY.isNotBlank()

    val client: SupabaseClient by lazy {
        check(isConfigured) {
            "Supabase belum dikonfigurasi. Isi SUPABASE_URL dan SUPABASE_KEY di local.properties."
        }
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {
            install(Auth)      // login, daftar, sesi (sesi tersimpan otomatis di perangkat)
            install(Postgrest) // akses tabel, mis. profiles & books
        }
    }
}
