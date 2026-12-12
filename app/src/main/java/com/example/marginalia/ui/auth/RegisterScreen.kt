package com.example.marginalia.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.marginalia.ui.theme.*

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val isPasswordEmpty = password.isEmpty()
    val isPasswordPassed = remember(password) { AuthViewModel.isPasswordValid(password) }
    val showPasswordWarning = !isPasswordEmpty && !isPasswordPassed

    // Mapping warna border sesuai palet resmi
    val passwordBorderColor = when {
        isPasswordEmpty -> DarkGray             // #6E6868 (Default)
        isPasswordPassed -> PrimaryPeach        // #E6A47D (PW Passed)
        else -> TertiaryTerracotta              // #A35859 (PW Warning)
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onRegisterSuccess()
    }

    Scaffold(
        containerColor = SecondaryCream,
        topBar = {
            AuthTopBar(title = "Daftar", onBackClick = onNavigateBack)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(110.dp))

            // Brand Logo Text (Heading 32 Bold - IBM Plex Serif)
            Text(
                text = "Marginalia",
                style = MarginaliaTextStyles.Heading32Bold,
                color = TertiaryTerracotta
            )

            Spacer(modifier = Modifier.height(32.dp))

            MarginaliaTextField(
                value = username,
                onValueChange = { username = it; viewModel.clearError() },
                placeholder = "Username"
            )

            Spacer(modifier = Modifier.height(14.dp))

            MarginaliaTextField(
                value = email,
                onValueChange = { email = it; viewModel.clearError() },
                placeholder = "Email"
            )

            Spacer(modifier = Modifier.height(14.dp))

            MarginaliaTextField(
                value = password,
                onValueChange = { password = it; viewModel.clearError() },
                placeholder = "Password",
                isPassword = true,
                borderColor = passwordBorderColor
            )

            // Teks Peringatan Password Real-Time
            if (showPasswordWarning) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = AuthViewModel.PASSWORD_WARNING_MSG,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TertiaryTerracotta,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Pesan Error Server / Validasi
            val serverError = uiState.errorMessage
            if (serverError != null && (!showPasswordWarning || serverError != AuthViewModel.PASSWORD_WARNING_MSG)) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = serverError,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TertiaryTerracotta,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            MarginaliaPrimaryButton(
                text = "Daftar",
                isLoading = uiState.isLoading,
                onClick = { viewModel.register(email, password, username) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tautan ke Halaman Masuk
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            color = DeepNavyText,
                            fontSize = 14.sp
                        )
                    ) {
                        append("Sudah Memiliki Akun? ")
                    }
                    withStyle(
                        SpanStyle(
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavyText,
                            fontSize = 14.sp,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append("Masuk")
                    }
                },
                modifier = Modifier.clickable {
                    viewModel.clearError()
                    onNavigateToLogin()
                }
            )
        }
    }
}