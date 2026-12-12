package com.example.marginalia.ui.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.example.marginalia.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.marginalia.ui.theme.*

@Composable
internal fun AuthTopBar(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_back),
                contentDescription = "Kembali",
                tint = DeepNavyText
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MarginaliaTextStyles.Body18Bold,
            color = DeepNavyText
        )
    }
}

@Composable
internal fun MarginaliaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    borderColor: Color = DarkGray
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                style = MarginaliaTextStyles.Body16Normal,
                color = LightGray
            )
        },
        textStyle = MarginaliaTextStyles.Body16Normal.copy(color = DarkGray),
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = OffWhiteSurface,
            unfocusedContainerColor = OffWhiteSurface,
            focusedBorderColor = borderColor,
            unfocusedBorderColor = borderColor,
            cursorColor = TertiaryTerracotta
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    )
}

@Composable
internal fun MarginaliaPrimaryButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryPeach,
            contentColor = OffWhiteSurface,
            disabledContainerColor = PrimaryPeach.copy(alpha = 0.7f),
            disabledContentColor = OffWhiteSurface
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(10.dp),
                ambientColor = DeepNavyText.copy(alpha = 0.15f),
                spotColor = DeepNavyText.copy(alpha = 0.2f)
            )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = OffWhiteSurface,
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text,
                style = MarginaliaTextStyles.Body16Bold
            )
        }
    }
}

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateBack: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onLoginSuccess()
    }

    Scaffold(
        containerColor = SecondaryCream,
        topBar = {
            AuthTopBar(title = "Masuk", onBackClick = onNavigateBack)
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
                value = email,
                onValueChange = { email = it; viewModel.clearError() },
                placeholder = "Email"
            )

            Spacer(modifier = Modifier.height(14.dp))

            MarginaliaTextField(
                value = password,
                onValueChange = { password = it; viewModel.clearError() },
                placeholder = "Password",
                isPassword = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Link Lupa Kata Sandi
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = "Lupa kata sandi?",
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = DeepNavyText,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onForgotPasswordClick() }
                )
            }

            // Pesan Error Login
            uiState.errorMessage?.let { error ->
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Email atau kata sandi salah.",
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TertiaryTerracotta,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            MarginaliaPrimaryButton(
                text = "Masuk",
                isLoading = uiState.isLoading,
                onClick = { viewModel.login(email, password) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Tautan ke Halaman Daftar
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
                        append("Belum Memiliki Akun? ")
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
                        append("Daftar")
                    }
                },
                modifier = Modifier.clickable {
                    viewModel.clearError()
                    onNavigateToRegister()
                }
            )
        }
    }
}