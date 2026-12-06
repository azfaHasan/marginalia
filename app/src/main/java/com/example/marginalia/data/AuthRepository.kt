package com.example.marginalia.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Hasil pendaftaran akun. */
enum class SignUpResult {
    /** Akun dibuat dan langsung masuk. */
    SignedIn,

    /** Akun dibuat, tapi email harus diverifikasi dulu sebelum bisa masuk. */
    NeedsEmailConfirmation
}

/** Semua urusan akun (masuk, daftar, keluar) lewat Supabase Auth. */
object AuthRepository {

    private val auth get() = SupabaseProvider.client.auth

    /** Status sesi: masih memuat, sudah masuk, atau belum masuk. */
    val sessionStatus: Flow<SessionStatus>
        get() = if (SupabaseProvider.isConfigured) auth.sessionStatus
        else flowOf(SessionStatus.NotAuthenticated(isSignOut = false))

    suspend fun signIn(email: String, password: String) {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    /**
     * Daftar akun baru. full_name & username dikirim sebagai metadata,
     * lalu trigger `handle_new_user` di database membuat baris di tabel `profiles`.
     */
    suspend fun signUp(fullName: String, username: String, email: String, password: String): SignUpResult {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
            data = buildJsonObject {
                put("full_name", fullName)
                put("username", username)
            }
        }
        return if (auth.currentSessionOrNull() != null) SignUpResult.SignedIn
        else SignUpResult.NeedsEmailConfirmation
    }

    suspend fun signOut() {
        if (SupabaseProvider.isConfigured) auth.signOut()
    }
}

/** Ubah error dari Supabase menjadi pesan berbahasa Indonesia untuk pengguna. */
fun Throwable.toAuthMessage(): String = when (this) {
    is AuthRestException -> when (error) {
        "invalid_credentials" -> "Email atau kata sandi salah."
        "email_not_confirmed" -> "Email belum diverifikasi. Cek kotak masuk email Anda."
        "user_already_exists", "email_exists" -> "Email ini sudah terdaftar. Silakan masuk."
        "weak_password" -> "Kata sandi terlalu lemah. Gunakan minimal 8 karakter."
        "over_email_send_rate_limit", "over_request_rate_limit" ->
            "Terlalu banyak percobaan. Coba lagi beberapa saat lagi."
        "email_address_invalid" -> "Alamat email tidak valid."
        "signup_disabled" -> "Pendaftaran akun sedang dinonaktifkan."
        else -> databaseErrorMessage(description) ?: description ?: "Terjadi kesalahan ($error)."
    }

    is HttpRequestTimeoutException, is HttpRequestException ->
        "Tidak dapat terhubung ke server. Periksa koneksi internet Anda."

    is RestException -> databaseErrorMessage(description) ?: description ?: error

    is IllegalStateException -> message ?: "Terjadi kesalahan."
    else -> "Terjadi kesalahan. Coba lagi."
}

/** Error dari trigger database, biasanya karena username sudah dipakai. */
private fun databaseErrorMessage(description: String?): String? =
    if (description?.contains("Database error saving new user", ignoreCase = true) == true)
        "Nama pengguna sudah dipakai atau tidak valid. Coba nama pengguna lain."
    else null
