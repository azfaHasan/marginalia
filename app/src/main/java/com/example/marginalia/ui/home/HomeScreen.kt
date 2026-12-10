package com.example.marginalia.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marginalia.R
import com.example.marginalia.ui.theme.*

enum class HomeTab(val label: String, @param:DrawableRes val icon: Int) {
    Beranda("Beranda", R.drawable.ic_home),
    Buku("Buku", R.drawable.ic_book_open),
    Thread("Thread", R.drawable.ic_forum),
    Akun("Akun", R.drawable.ic_person_outline)
}

@Composable
fun HomeScreen(
    isLoggedIn: Boolean = false,
    onNavigateToRegister: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onLogoutClick: () -> Unit = {}, // Tambahkan parameter ini
    authenticatedAccountContent: (@Composable () -> Unit)? = null
) {
    var selectedTab by remember { mutableStateOf(HomeTab.Beranda) }

    Scaffold(
        containerColor = SecondaryCream,
        bottomBar = {
            HomeBottomBar(
                selected = selectedTab,
                onTabClick = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                HomeTab.Beranda -> {
                    // Kosong (hanya background SecondaryCream)
                }
                HomeTab.Buku -> {
                    // Kosong (hanya background SecondaryCream)
                }
                HomeTab.Thread -> {
                    // Kosong (hanya background SecondaryCream)
                }
                HomeTab.Akun -> {
                    if (!isLoggedIn) {
                        NoAccountContent(
                            onRegisterClick = onNavigateToRegister,
                            onLoginClick = onNavigateToLogin
                        )
                    } else if (authenticatedAccountContent != null) {
                        authenticatedAccountContent()
                    } else {
                        // Tampil HANYA jika user sudah terautentikasi
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Button(
                                onClick = onLogoutClick,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TertiaryTerracotta,
                                    contentColor = OffWhiteSurface
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .shadow(
                                        elevation = 4.dp,
                                        shape = RoundedCornerShape(10.dp),
                                        ambientColor = DeepNavyText.copy(alpha = 0.15f),
                                        spotColor = DeepNavyText.copy(alpha = 0.2f)
                                    )
                            ) {
                                Text(
                                    text = "Logout",
                                    style = MarginaliaTextStyles.Body16Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoAccountContent(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Heading: IBM Plex Serif 24sp
        Text(
            text = "Belum Ada Akun",
            style = MarginaliaTextStyles.Heading24Normal,
            color = DeepNavyText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Subtitle: Inter 16sp
        Text(
            text = "Yuk daftar atau masuk untuk pengalaman\neksplorasi lebih asik!",
            style = MarginaliaTextStyles.Body16Normal,
            lineHeight = 22.sp,
            color = DarkGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Tombol Utama: Daftar (PrimaryPeach)
        Button(
            onClick = onRegisterClick,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryPeach,
                contentColor = OffWhiteSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape(10.dp),
                    ambientColor = DeepNavyText.copy(alpha = 0.15f),
                    spotColor = DeepNavyText.copy(alpha = 0.2f)
                )
        ) {
            Text(
                text = "Daftar",
                style = MarginaliaTextStyles.Body16Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tombol Sekunder: Masuk (OffWhiteSurface dengan border PrimaryPeach)
        OutlinedButton(
            onClick = onLoginClick,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.5.dp, PrimaryPeach),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = OffWhiteSurface,
                contentColor = PrimaryPeach
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(
                text = "Masuk",
                style = MarginaliaTextStyles.Body16Bold
            )
        }
    }
}

@Composable
private fun HomeBottomBar(
    selected: HomeTab,
    onTabClick: (HomeTab) -> Unit
) {
    val topRoundedShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)

    Surface(
        color = OffWhiteSurface,
        shape = topRoundedShape,
        border = BorderStroke(1.dp, PrimaryPeach),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeTab.entries.forEach { tab ->
                val isSelected = tab == selected
                val iconTint = if (isSelected) PrimaryPeach else DarkGray

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onTabClick(tab) }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = tab.icon),
                        contentDescription = tab.label,
                        tint = iconTint,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun HomeScreenPreview() {
    MarginaliaTheme {
        HomeScreen(isLoggedIn = false)
    }
}