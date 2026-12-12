package com.example.marginalia.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.marginalia.R


val IbmPlexSerifFamily = FontFamily(
    Font(R.font.ibm_plex_serif_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_serif_bold, FontWeight.Bold)
)

@OptIn(ExperimentalTextApi::class)
val InterFamily = FontFamily(
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500)
        )
    ),
    Font(
        resId = R.font.inter_variable,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700)
        )
    )
)

object MarginaliaTextStyles {
    val Heading32Normal = TextStyle(
        fontFamily = IbmPlexSerifFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp
    )
    val Heading32Bold = TextStyle(
        fontFamily = IbmPlexSerifFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp
    )

    val Heading24Normal = TextStyle(
        fontFamily = IbmPlexSerifFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp
    )
    val Heading24Bold = TextStyle(
        fontFamily = IbmPlexSerifFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    )

    val Heading18Normal = TextStyle(
        fontFamily = IbmPlexSerifFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp
    )
    val Heading18Bold = TextStyle(
        fontFamily = IbmPlexSerifFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
    )

    // TEXT BODY (Inter: 18 - 16)
    val Body18Normal = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp
    )
    val Body18Bold = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
    )

    val Body16Normal = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    )
    val Body16Bold = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    )
}

// Integrasi ke Material 3 Typography
val MarginaliaTypography = Typography(
    displayLarge = MarginaliaTextStyles.Heading32Bold,
    headlineLarge = MarginaliaTextStyles.Heading32Normal,
    headlineMedium = MarginaliaTextStyles.Heading24Bold,
    headlineSmall = MarginaliaTextStyles.Heading24Normal,
    titleLarge = MarginaliaTextStyles.Heading18Bold,
    titleMedium = MarginaliaTextStyles.Heading18Normal,
    bodyLarge = MarginaliaTextStyles.Body16Normal,
    bodyMedium = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp
    ),
    bodySmall = TextStyle(
        fontFamily = InterFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = MarginaliaTextStyles.Body16Bold
)