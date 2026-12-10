package com.example.marginalia.data.repository

import com.example.marginalia.data.model.Profile
import com.example.marginalia.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {
    private val supabase = SupabaseClientProvider.client

    // Memantau status sesi secara real-time (LoggedIn / NotAuthenticated / Initializing)
    val sessionStatus: Flow<SessionStatus> = supabase.auth.sessionStatus

    suspend fun register(email: String, password: String, username: String): Result<Unit> {
        return try {
            supabase.auth.signUpWith(Email) {
                this.email = email
                this.password = password
                data = buildJsonObject {
                    put("username", username.trim())
                    put("display_name", username.trim())
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            supabase.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordResetOtp(email: String): Result<Unit> {
        return try {
            supabase.auth.resetPasswordForEmail(email.trim())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyOtpAndResetPassword(
        email: String,
        otpToken: String,
        newPassword: String
    ): Result<Unit> {
        return try {
            // Langkah 1: Verifikasi kode OTP (otomatis mengaktifkan sesi sementara)
            supabase.auth.verifyEmailOtp(
                type = OtpType.Email.RECOVERY,
                email = email.trim(),
                token = otpToken.trim()
            )
            // Langkah 2: Simpan password baru ke akun yang baru saja terverifikasi
            supabase.auth.updateUser {
                password = newPassword
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun logout(): Result<Unit> {
        return try {
            supabase.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUserProfile(): Profile? {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return null
        return try {
            supabase.from("profiles")
                .select { filter { eq("id", userId) } }
                .decodeSingleOrNull<Profile>()
        } catch (e: Exception) {
            null
        }
    }
}