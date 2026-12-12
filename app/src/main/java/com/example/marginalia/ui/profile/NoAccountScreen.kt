package com.example.marginalia.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marginalia.ui.navigation.BottomNavBar
import com.example.marginalia.ui.navigation.NavTabEnum
import com.example.marginalia.ui.theme.*

@Composable
fun NoAccountScreen(
    selectedTab: NavTabEnum = NavTabEnum.Profil,
    onTabClick: (NavTabEnum) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    Scaffold(
        containerColor = SecondaryCream,
        bottomBar = {
            BottomNavBar(
                selected = selectedTab,
                onTabClick = onTabClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Belum Ada Akun",
                style = MarginaliaTextStyles.Heading24Normal,
                color = DeepNavyText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Yuk daftar atau masuk untuk pengalaman\neksplorasi lebih asik!",
                style = MarginaliaTextStyles.Body16Normal,
                lineHeight = 22.sp,
                color = DarkGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onNavigateToRegister,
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

            OutlinedButton(
                onClick = onNavigateToLogin,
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
}