package com.example.marginalia.ui.auth

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.AuthRepository
import com.example.marginalia.data.SignUpResult
import com.example.marginalia.data.toAuthMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private fun validateEmail(email: String): String? = when {
    email.isBlank() -> "Email wajib diisi."
    !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid."
    else -> null
}

// ---------------- Masuk ----------------

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

class LoginViewModel : ViewModel() {
    var state by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        state = state.copy(email = value, emailError = null, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        state = state.copy(password = value, passwordError = null, errorMessage = null)
    }

    fun login(onSuccess: () -> Unit) {
        if (state.isLoading) return
        val email = state.email.trim()
        val emailError = validateEmail(email)
        val passwordError = if (state.password.isEmpty()) "Kata sandi wajib diisi." else null
        if (emailError != null || passwordError != null) {
            state = state.copy(emailError = emailError, passwordError = passwordError)
            return
        }

        state = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                AuthRepository.signIn(email, state.password)
                state = state.copy(isLoading = false)
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state = state.copy(isLoading = false, errorMessage = e.toAuthMessage())
            }
        }
    }
}

// ---------------- Daftar ----------------

data class RegisterUiState(
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val fullNameError: String? = null,
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)

private val UsernamePattern = Regex("^[a-z0-9_.]{3,30}$")

class RegisterViewModel : ViewModel() {
    var state by mutableStateOf(RegisterUiState())
        private set

    fun onFullNameChange(v: String) {
        state = state.copy(fullName = v, fullNameError = null, errorMessage = null)
    }

    fun onUsernameChange(v: String) {
        state = state.copy(username = v, usernameError = null, errorMessage = null)
    }

    fun onEmailChange(v: String) {
        state = state.copy(email = v, emailError = null, errorMessage = null)
    }

    fun onPasswordChange(v: String) {
        state = state.copy(password = v, passwordError = null, errorMessage = null)
    }

    fun register(onResult: (SignUpResult) -> Unit) {
        if (state.isLoading) return
        val fullName = state.fullName.trim()
        val username = state.username.trim().removePrefix("@").lowercase()
        val email = state.email.trim()

        val fullNameError = if (fullName.isBlank()) "Nama lengkap wajib diisi." else null
        val usernameError = when {
            username.isBlank() -> "Nama pengguna wajib diisi."
            !UsernamePattern.matches(username) ->
                "3–30 karakter: huruf kecil, angka, titik, atau garis bawah."
            else -> null
        }
        val emailError = validateEmail(email)
        val passwordError = if (state.password.length < 8) "Kata sandi minimal 8 karakter." else null

        if (listOf(fullNameError, usernameError, emailError, passwordError).any { it != null }) {
            state = state.copy(
                fullNameError = fullNameError,
                usernameError = usernameError,
                emailError = emailError,
                passwordError = passwordError
            )
            return
        }

        state = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val result = AuthRepository.signUp(fullName, username, email, state.password)
                state = state.copy(isLoading = false)
                onResult(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state = state.copy(isLoading = false, errorMessage = e.toAuthMessage())
            }
        }
    }
}
