package com.example.marginalia.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.ui.theme.MarginaliaTheme

/** Halaman Masuk yang terhubung ke Supabase lewat [LoginViewModel]. */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onForgotPassword: () -> Unit = {},
    onGoogleLogin: () -> Unit = {},
    onGoToRegister: () -> Unit = {},
    viewModel: LoginViewModel = viewModel()
) {
    val state = viewModel.state
    LoginContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = { viewModel.login(onLoginSuccess) },
        onForgotPassword = onForgotPassword,
        onGoogleLogin = onGoogleLogin,
        onGoToRegister = onGoToRegister
    )
}

/** Tampilan halaman Masuk (tanpa logika), supaya mudah di-preview. */
@Composable
fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onForgotPassword: () -> Unit,
    onGoogleLogin: () -> Unit,
    onGoToRegister: () -> Unit
) {
    AuthScaffold(
        footer = {
            SwitchAuthPrompt(
                question = "Belum punya akun?",
                action = "Daftar sekarang",
                onClick = onGoToRegister
            )
        }
    ) {
        BrandHeader()
        AuthHeading(
            title = "Selamat datang kembali",
            subtitle = "Masuk untuk mengunggah buku, menulis ulasan, dan ikut berdiskusi."
        )
        ErrorBanner(state.errorMessage)
        AuthTextField(
            label = "Email",
            value = state.email,
            onValueChange = onEmailChange,
            placeholder = "nama@email.com",
            keyboardType = KeyboardType.Email,
            error = state.emailError,
            enabled = !state.isLoading
        )
        PasswordField(
            label = "Kata sandi",
            value = state.password,
            onValueChange = onPasswordChange,
            placeholder = "Masukkan kata sandi",
            labelTrailing = { SmallLink("Lupa kata sandi?", onForgotPassword) },
            error = state.passwordError,
            enabled = !state.isLoading,
            onDone = onLogin
        )
        Spacer(Modifier.height(4.dp))
        PrimaryButton(text = "Masuk ke Marginalia", onClick = onLogin, isLoading = state.isLoading)
        OrDivider()
        GoogleButton(text = "Lanjutkan dengan Google", onClick = onGoogleLogin)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 880)
@Composable
private fun LoginScreenPreview() {
    MarginaliaTheme {
        LoginContent(
            state = LoginUiState(),
            onEmailChange = {}, onPasswordChange = {}, onLogin = {},
            onForgotPassword = {}, onGoogleLogin = {}, onGoToRegister = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 880, name = "Dengan error")
@Composable
private fun LoginScreenErrorPreview() {
    MarginaliaTheme {
        LoginContent(
            state = LoginUiState(
                email = "raka@",
                emailError = "Format email tidak valid.",
                errorMessage = "Email atau kata sandi salah."
            ),
            onEmailChange = {}, onPasswordChange = {}, onLogin = {},
            onForgotPassword = {}, onGoogleLogin = {}, onGoToRegister = {}
        )
    }
}
