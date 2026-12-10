package com.example.marginalia.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.model.Profile
import com.example.marginalia.data.repository.AuthRepository
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val currentProfile: Profile? = null,
    val isOtpSent: Boolean = false
)

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val sessionStatus = repository.sessionStatus

    companion object {
        const val PASSWORD_WARNING_MSG =
            "Min. 8 karakter, 1 huruf kecil, 1 huruf besar, dan 1 angka. HANYA karakter spesial berikut yang diperbolehkan: !@#$%^"
        fun isPasswordValid(password: String): Boolean {
            val regex = Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#\$%^])[A-Za-z\\d!@#\$%^]{8,}$")
            return regex.matches(password)
        }
    }

    init {
        viewModelScope.launch {
            repository.sessionStatus.collect { status ->
                if (status is SessionStatus.Authenticated) {
                    val profile = repository.getCurrentUserProfile()
                    _uiState.value = _uiState.value.copy(currentProfile = profile)
                } else if (status is SessionStatus.NotAuthenticated) {
                    _uiState.value = _uiState.value.copy(currentProfile = null)
                }
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.login(email.trim(), password)
                .onSuccess {
                    val profile = repository.getCurrentUserProfile()
                    _uiState.value = AuthUiState(isSuccess = true, currentProfile = profile)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState(errorMessage = error.message ?: "Login gagal")
                }
        }
    }

    fun register(email: String, password: String, username: String) {
        if (username.isBlank() || email.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Username dan email wajib diisi")
            return
        }
        if (!isPasswordValid(password)) {
            _uiState.value = _uiState.value.copy(errorMessage = PASSWORD_WARNING_MSG)
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.register(email.trim(), password, username.trim())
                .onSuccess {
                    val profile = repository.getCurrentUserProfile()
                    _uiState.value = AuthUiState(isSuccess = true, currentProfile = profile)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState(errorMessage = error.message ?: "Registrasi gagal")
                }
        }
    }

    fun sendResetOtp(email: String) {
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Masukkan email akun Anda terlebih dahulu")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.sendPasswordResetOtp(email)
                .onSuccess {
                    // Ubah state isOtpSent = true agar UI beralih ke form input OTP & password baru
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isOtpSent = true,
                        errorMessage = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal mengirim kode OTP"
                    )
                }
        }
    }

    /**
     * Tahap 2 Reset Password: Memverifikasi kode OTP dan menyimpan password baru.
     */
    fun confirmPasswordReset(email: String, otp: String, newPassword: String) {
        if (otp.trim().length < 6) {
            _uiState.value = _uiState.value.copy(errorMessage = "Masukkan 6 digit kode OTP dari email Anda")
            return
        }
        if (!isPasswordValid(newPassword)) {
            _uiState.value = _uiState.value.copy(errorMessage = PASSWORD_WARNING_MSG)
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.verifyOtpAndResetPassword(email, otp, newPassword)
                .onSuccess {
                    // Setelah OTP terverifikasi & password diperbarui, user otomatis login
                    val profile = repository.getCurrentUserProfile()
                    _uiState.value = AuthUiState(
                        isSuccess = true,
                        isOtpSent = false,
                        currentProfile = profile
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Kode OTP tidak valid atau sudah kedaluwarsa"
                    )
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun resetForgotPasswordState() {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            isSuccess = false,
            errorMessage = null,
            isOtpSent = false
        )
    }
}