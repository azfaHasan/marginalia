package com.example.marginalia.ui.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.data.SignUpResult
import com.example.marginalia.ui.theme.MarginaliaTheme

/** Halaman Daftar yang terhubung ke Supabase lewat [RegisterViewModel]. */
@Composable
fun RegisterScreen(
    onRegistered: (SignUpResult) -> Unit,
    onGoogleRegister: () -> Unit = {},
    onGoToLogin: () -> Unit = {},
    viewModel: RegisterViewModel = viewModel()
) {
    RegisterContent(
        state = viewModel.state,
        onFullNameChange = viewModel::onFullNameChange,
        onUsernameChange = viewModel::onUsernameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onRegister = { viewModel.register(onRegistered) },
        onGoogleRegister = onGoogleRegister,
        onGoToLogin = onGoToLogin
    )
}

@Composable
fun RegisterContent(
    state: RegisterUiState,
    onFullNameChange: (String) -> Unit,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRegister: () -> Unit,
    onGoogleRegister: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val enabled = !state.isLoading
    AuthScaffold(
        footer = {
            SwitchAuthPrompt(
                question = "Sudah punya akun?",
                action = "Masuk",
                onClick = onGoToLogin
            )
        }
    ) {
        BrandHeader()
        AuthHeading(
            title = "Buat akun baru",
            subtitle = "Mulai bagikan bacaan, catatan tepi, dan ulasan Anda."
        )
        ErrorBanner(state.errorMessage)
        AuthTextField(
            label = "Nama lengkap",
            value = state.fullName,
            onValueChange = onFullNameChange,
            placeholder = "Misal: Raka Pratama",
            error = state.fullNameError,
            enabled = enabled
        )
        AuthTextField(
            label = "Nama pengguna",
            value = state.username,
            onValueChange = onUsernameChange,
            placeholder = "@rakapratama",
            error = state.usernameError,
            enabled = enabled
        )
        AuthTextField(
            label = "Email",
            value = state.email,
            onValueChange = onEmailChange,
            placeholder = "nama@email.com",
            keyboardType = KeyboardType.Email,
            error = state.emailError,
            enabled = enabled
        )
        PasswordField(
            label = "Kata sandi",
            value = state.password,
            onValueChange = onPasswordChange,
            placeholder = "Minimal 8 karakter",
            error = state.passwordError,
            enabled = enabled,
            onDone = onRegister
        )
        Spacer(Modifier.height(4.dp))
        PrimaryButton(text = "Buat Akun", onClick = onRegister, isLoading = state.isLoading)
        OrDivider()
        GoogleButton(text = "Daftar dengan Google", onClick = onGoogleRegister)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun RegisterScreenPreview() {
    MarginaliaTheme {
        RegisterContent(
            state = RegisterUiState(),
            onFullNameChange = {}, onUsernameChange = {}, onEmailChange = {}, onPasswordChange = {},
            onRegister = {}, onGoogleRegister = {}, onGoToLogin = {}
        )
    }
}
