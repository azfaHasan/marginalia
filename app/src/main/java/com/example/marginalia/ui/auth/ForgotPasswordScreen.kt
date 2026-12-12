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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.marginalia.ui.theme.*

@Composable
fun ForgotPasswordScreen(
    viewModel: AuthViewModel,
    onResetSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }

    // Evaluasi real-time untuk warna border & peringatan password baru
    val isPasswordEmpty = newPassword.isEmpty()
    val isPasswordPassed = remember(newPassword) { AuthViewModel.isPasswordValid(newPassword) }
    val showPasswordWarning = !isPasswordEmpty && !isPasswordPassed

    val passwordBorderColor = when {
        isPasswordEmpty -> DarkGray             // #6E6868 (Default)
        isPasswordPassed -> PrimaryPeach        // #E6A47D (PW Passed)
        else -> TertiaryTerracotta              // #A35859 (PW Warning)
    }

    // Jika verifikasi OTP & update password berhasil, arahkan masuk ke aplikasi
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.resetForgotPasswordState()
            onResetSuccess()
        }
    }

    Scaffold(
        containerColor = SecondaryCream,
        topBar = {
            AuthTopBar(
                title = "Lupa Kata Sandi",
                onBackClick = {
                    viewModel.resetForgotPasswordState()
                    onNavigateBack()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(96.dp))

            // Brand Logo Text (Heading 32 Bold - IBM Plex Serif)
            Text(
                text = "Marginalia",
                style = MarginaliaTextStyles.Heading32Bold,
                color = TertiaryTerracotta
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Subjudul instruksi sesuai tahap (Input Email vs Input OTP & Password Baru)
            Text(
                text = if (!uiState.isOtpSent) {
                    "Masukkan email akun Anda untuk menerima kode verifikasi 8 digit."
                } else {
                    "Masukkan kode OTP yang dikirim ke $email beserta kata sandi baru Anda."
                },
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = DarkGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (!uiState.isOtpSent) {
                // ==========================================
                // TAHAP 1: INPUT EMAIL & KIRIM KODE OTP
                // ==========================================
                MarginaliaTextField(
                    value = email,
                    onValueChange = { email = it; viewModel.clearError() },
                    placeholder = "Email"
                )

                uiState.errorMessage?.let { error ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = error,
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = TertiaryTerracotta,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                MarginaliaPrimaryButton(
                    text = "Kirim Kode OTP",
                    isLoading = uiState.isLoading,
                    onClick = { viewModel.sendResetOtp(email) }
                )
            } else {
                // ==========================================
                // TAHAP 2: INPUT KODE OTP & PASSWORD BARU
                // ==========================================
                MarginaliaTextField(
                    value = otpCode,
                    onValueChange = { input ->
                        // Batasi input maksimal 8 digit angka
                        if (input.length <= 8 && input.all { it.isDigit() }) {
                            otpCode = input
                            viewModel.clearError()
                        }
                    },
                    placeholder = "Kode OTP (8 Digit)"
                )

                Spacer(modifier = Modifier.height(14.dp))

                MarginaliaTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; viewModel.clearError() },
                    placeholder = "Password Baru",
                    isPassword = true,
                    borderColor = passwordBorderColor
                )

                // Teks peringatan aturan password real-time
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

                // Pesan error validasi OTP / error dari Supabase
                val serverError = uiState.errorMessage
                if (serverError != null && serverError != AuthViewModel.PASSWORD_WARNING_MSG) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = serverError,
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = TertiaryTerracotta,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                MarginaliaPrimaryButton(
                    text = "Simpan Kata Sandi",
                    isLoading = uiState.isLoading,
                    onClick = {
                        viewModel.confirmPasswordReset(
                            email = email,
                            otp = otpCode,
                            newPassword = newPassword
                        )
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Opsi kirim ulang OTP atau ganti email
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                color = DeepNavyText,
                                fontSize = 13.sp
                            )
                        ) {
                            append("Tidak menerima kode? ")
                        }
                        withStyle(
                            SpanStyle(
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                color = DeepNavyText,
                                fontSize = 13.sp,
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append("Kirim Ulang / Ganti Email")
                        }
                    },
                    modifier = Modifier.clickable {
                        otpCode = ""
                        newPassword = ""
                        viewModel.resetForgotPasswordState()
                    }
                )
            }
        }
    }
}