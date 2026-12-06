package com.example.marginalia.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marginalia.R
import com.example.marginalia.ui.theme.Cream
import com.example.marginalia.ui.theme.FieldBorder
import com.example.marginalia.ui.theme.Ink
import com.example.marginalia.ui.theme.Line
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.theme.Olive
import com.example.marginalia.ui.theme.Paper
import com.example.marginalia.ui.theme.SerifFamily

enum class HomeTab(val label: String, @param:DrawableRes val icon: Int) {
    Beranda("Beranda", R.drawable.ic_home),
    Thread("Thread", R.drawable.ic_forum),
    Unggah("Unggah", R.drawable.ic_add_box),
    Profil("Profil", R.drawable.ic_account_circle)
}

/**
 * Halaman Beranda. Isinya sengaja dikosongkan dulu sampai data buku
 * tersedia dari Supabase; yang ada baru header dan menu bawah.
 */
@Composable
fun HomeScreen(
    onLogoutClick: () -> Unit = {},
    onTabClick: (HomeTab) -> Unit = {}
) {
    Scaffold(
        containerColor = Cream,
        topBar = { HomeTopBar(onLogoutClick) },
        bottomBar = { HomeBottomBar(selected = HomeTab.Beranda, onTabClick = onTabClick) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Konten Beranda akan ditambahkan di sini.
        }
    }
}

@Composable
private fun HomeTopBar(onLogoutClick: () -> Unit) {
    Column(
        modifier = Modifier
            .background(Cream)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Olive),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_book_open),
                    contentDescription = null,
                    tint = Paper,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Marginalia",
                fontFamily = SerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = Ink,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onLogoutClick,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, FieldBorder),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_person_outline),
                    contentDescription = null,
                    tint = Ink,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text("Keluar", style = MaterialTheme.typography.labelSmall, fontSize = 13.sp, color = Ink)
            }
        }
        HorizontalDivider(color = Line)
    }
}

@Composable
private fun HomeBottomBar(selected: HomeTab, onTabClick: (HomeTab) -> Unit) {
    Column {
        HorizontalDivider(color = Line)
        NavigationBar(containerColor = Paper, tonalElevation = 0.dp) {
            HomeTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = tab == selected,
                    onClick = { onTabClick(tab) },
                    icon = {
                        Icon(painterResource(tab.icon), contentDescription = null, modifier = Modifier.size(24.dp))
                    },
                    label = {
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (tab == selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Olive,
                        selectedTextColor = Olive,
                        unselectedIconColor = Ink,
                        unselectedTextColor = Ink,
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun HomeScreenPreview() {
    MarginaliaTheme { HomeScreen() }
}
