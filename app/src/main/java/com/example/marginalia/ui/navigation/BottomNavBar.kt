package com.example.marginalia.ui.navigation

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.marginalia.ui.theme.DarkGray
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.theme.OffWhiteSurface
import com.example.marginalia.ui.theme.PrimaryPeach

enum class NavTabEnum(val label: String) {
    Beranda("Beranda"),
    DaftarBaca("Daftar Baca"),
    Thread("Thread"),
    Profil("Profil");

    val selectedIcon: ImageVector
        get() = when (this) {
            Beranda -> Icons.Filled.Home
            DaftarBaca -> Icons.AutoMirrored.Filled.MenuBook
            Thread -> Icons.Filled.Forum
            Profil -> Icons.Filled.AccountCircle
        }

    val unselectedIcon: ImageVector
        get() = when (this) {
            Beranda -> Icons.Outlined.Home
            DaftarBaca -> Icons.AutoMirrored.Outlined.MenuBook
            Thread -> Icons.Outlined.Forum
            Profil -> Icons.Outlined.AccountCircle
        }
}

private val BottomNavCornerRadius = 20.dp
private val BottomNavShape = RoundedCornerShape(
    topStart = BottomNavCornerRadius,
    topEnd = BottomNavCornerRadius
)

/**
 * Komponen bilah navigasi bawah yang dapat digunakan ulang di berbagai halaman,
 * mengikuti tampilan bilah navigasi pada [com.example.marginalia.ui.home.HomeScreen].
 */
@Composable
fun BottomNavBar(
    selected: NavTabEnum,
    onTabClick: (NavTabEnum) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .clip(BottomNavShape)
            .drawWithContent {
                drawContent()
                val cornerRadiusPx = BottomNavCornerRadius.toPx()
                val strokeWidthPx = 1.dp.toPx()
                val halfStroke = strokeWidthPx / 2f
                val diameter = cornerRadiusPx * 2f

                val topBorderPath = Path().apply {
                    moveTo(halfStroke, cornerRadiusPx)
                    arcTo(
                        rect = Rect(
                            left = halfStroke,
                            top = halfStroke,
                            right = halfStroke + diameter,
                            bottom = halfStroke + diameter
                        ),
                        startAngleDegrees = 180f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )
                    lineTo(size.width - cornerRadiusPx - halfStroke, halfStroke)
                    arcTo(
                        rect = Rect(
                            left = size.width - diameter - halfStroke,
                            top = halfStroke,
                            right = size.width - halfStroke,
                            bottom = halfStroke + diameter
                        ),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = 90f,
                        forceMoveTo = false
                    )
                }
                drawPath(
                    path = topBorderPath,
                    color = PrimaryPeach,
                    style = Stroke(width = strokeWidthPx)
                )
            },
        containerColor = OffWhiteSurface,
        tonalElevation = 0.dp
    ) {
        NavTabEnum.entries.forEach { tab ->
            val isSelected = tab == selected
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabClick(tab) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryPeach,
                    selectedTextColor = PrimaryPeach,
                    unselectedIconColor = DarkGray,
                    unselectedTextColor = DarkGray,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFEEEE0)
@Composable
private fun BottomNavBarPreview() {
    MarginaliaTheme {
        BottomNavBar(
            selected = NavTabEnum.Beranda,
            onTabClick = {}
        )
    }
}