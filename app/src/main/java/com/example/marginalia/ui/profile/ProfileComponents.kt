package com.example.marginalia.ui.profile

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marginalia.ui.theme.DeepNavyText
import com.example.marginalia.ui.theme.InterFamily
import com.example.marginalia.ui.theme.OffWhiteSurface

internal val ProfileCardBorder = Color(0xFFECE0D4)
internal val ProfileInputBorder = Color(0xFFE3D7CC)
internal val ProfileInnerSurface = Color(0xFFFFF8F2)
internal val ProfileAccentBrown = Color(0xFF8D4B28)
internal val ProfileActivePillColor = Color(0xFFD99366)
internal val ProfileBadgeBackground = Color(0xFFFFECE0)
internal val ProfileCoverPlaceholder = Color(0xFFFAE8D8)
internal val ProfileRemoveBg = Color(0xFFFDF0ED)
internal val ProfileRemoveBorder = Color(0xFFF0CCC7)

@Composable
internal fun rememberRemoteImageBitmap(url: String?): ImageBitmap? {
    var bitmap by remember(url) {
        mutableStateOf(url?.let(ProfileImageCache::get))
    }
    LaunchedEffect(url) {
        if (!url.isNullOrBlank()) {
            bitmap = ProfileImageCache.load(url)
        } else {
            bitmap = null
        }
    }
    return bitmap
}

@Composable
internal fun rememberLocalUriBitmap(uri: Uri?): ImageBitmap? {
    val context = LocalContext.current
    var bitmap by remember(uri) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(uri) {
        bitmap = if (uri != null) {
            decodeSampledBitmapFromUri(context, uri, maxDimensionPx = 512)?.asImageBitmap()
        } else {
            null
        }
    }
    return bitmap
}

@Composable
fun ProfileAvatar(
    avatarUrl: String?,
    displayName: String,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp,
    localUri: Uri? = null
) {
    val localBitmap = rememberLocalUriBitmap(localUri)
    val remoteBitmap = if (localBitmap == null) rememberRemoteImageBitmap(avatarUrl) else null
    val activeBitmap = localBitmap ?: remoteBitmap

    val initials = remember(displayName) {
        displayName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
    }

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = ProfileCoverPlaceholder,
        border = BorderStroke(1.dp, ProfileCardBorder)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (activeBitmap != null) {
                Image(
                    bitmap = activeBitmap,
                    contentDescription = "Foto profil $displayName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else if (initials.isNotEmpty()) {
                Text(
                    text = initials,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.34f).sp,
                    color = ProfileAccentBrown
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Avatar pengguna",
                    tint = ProfileAccentBrown,
                    modifier = Modifier.size(size * 0.5f)
                )
            }
        }
    }
}

@Composable
fun ProfileBookCover(
    coverUrl: String?,
    title: String,
    modifier: Modifier = Modifier,
    width: Dp = 80.dp,
    height: Dp = 114.dp,
    cornerRadius: Dp = 10.dp
) {
    val remoteBitmap = rememberRemoteImageBitmap(coverUrl)
    val shape = RoundedCornerShape(cornerRadius)

    Surface(
        modifier = modifier.size(width = width, height = height),
        shape = shape,
        color = ProfileCoverPlaceholder,
        border = BorderStroke(1.dp, ProfileCardBorder)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (remoteBitmap != null) {
                Image(
                    bitmap = remoteBitmap,
                    contentDescription = "Sampul $title",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(shape)
                )
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = title,
                    tint = ProfileAccentBrown.copy(alpha = 0.75f),
                    modifier = Modifier.size((width.value * 0.38f).dp)
                )
            }
        }
    }
}

@Composable
fun ProfileCircleBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        shape = CircleShape,
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, ProfileCardBorder),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                tint = DeepNavyText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
