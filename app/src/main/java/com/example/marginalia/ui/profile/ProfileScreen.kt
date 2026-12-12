package com.example.marginalia.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.data.model.ProfileBookItem
import com.example.marginalia.data.model.ProfileReadingStats
import com.example.marginalia.data.model.ProfileReviewItem
import com.example.marginalia.data.model.ProfileShowcaseData
import com.example.marginalia.data.model.ProfileThreadItem
import com.example.marginalia.ui.book.ReadingListStatus
import com.example.marginalia.ui.navigation.BottomNavBar
import com.example.marginalia.ui.navigation.NavTabEnum
import com.example.marginalia.ui.theme.DarkGray
import com.example.marginalia.ui.theme.DeepNavyText
import com.example.marginalia.ui.theme.IbmPlexSerifFamily
import com.example.marginalia.ui.theme.InterFamily
import com.example.marginalia.ui.theme.LightGray
import com.example.marginalia.ui.theme.MarginaliaTextStyles
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.theme.OffWhiteSurface
import com.example.marginalia.ui.theme.PrimaryPeach
import com.example.marginalia.ui.theme.SecondaryCream
import com.example.marginalia.ui.theme.TertiaryTerracotta

@Composable
fun ProfileScreen(
    targetUserId: String? = null,
    viewModel: ProfileViewModel = viewModel(),
    selectedTab: NavTabEnum = NavTabEnum.Profil,
    onTabClick: (NavTabEnum) -> Unit = {},
    onBackClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onBookClick: (String) -> Unit = {},
    onThreadClick: (String) -> Unit = {},
    onLogoutClick: (() -> Unit)? = null
) {
    LaunchedEffect(targetUserId) {
        viewModel.loadProfile(targetUserId)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, targetUserId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && viewModel.uiState.value.showcase != null) {
                viewModel.loadProfile(targetUserId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = SecondaryCream,
        bottomBar = {
            if (uiState.isOwnProfile) {
                BottomNavBar(selected = selectedTab, onTabClick = onTabClick)
            }
        }
    ) { innerPadding ->
        ProfileContent(
            uiState = uiState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            onBackClick = onBackClick,
            onRetry = { viewModel.loadProfile(targetUserId, forceRefresh = true) },
            onEditProfileClick = {
                viewModel.startEditing()
                onEditProfileClick()
            },
            onSelectActivityTab = viewModel::selectActivityTab,
            onBookClick = onBookClick,
            onThreadClick = onThreadClick,
            onLogoutClick = onLogoutClick
        )
    }
}

/**
 * Konten profil tanpa Scaffold/BottomBar agar dapat disematkan di HomeScreen (tab Akun)
 * atau digunakan ulang di berbagai host navigasi.
 */
@Composable
fun EmbeddedProfileContent(
    viewModel: ProfileViewModel = viewModel(),
    onEditProfileClick: () -> Unit = {},
    onBookClick: (String) -> Unit = {},
    onThreadClick: (String) -> Unit = {},
    onLogoutClick: (() -> Unit)? = null
) {
    LaunchedEffect(Unit) {
        viewModel.loadProfile(targetUserId = null)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && viewModel.uiState.value.showcase != null) {
                viewModel.loadProfile(targetUserId = null)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileContent(
        uiState = uiState,
        modifier = Modifier.fillMaxSize(),
        applyStatusBarPadding = false,
        onBackClick = {},
        onRetry = { viewModel.loadProfile(targetUserId = null, forceRefresh = true) },
        onEditProfileClick = {
            viewModel.startEditing()
            onEditProfileClick()
        },
        onSelectActivityTab = viewModel::selectActivityTab,
        onBookClick = onBookClick,
        onThreadClick = onThreadClick,
        onLogoutClick = onLogoutClick
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    modifier: Modifier = Modifier,
    applyStatusBarPadding: Boolean = true,
    onBackClick: () -> Unit = {},
    onRetry: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onSelectActivityTab: (ProfileActivityTab) -> Unit = {},
    onBookClick: (String) -> Unit = {},
    onThreadClick: (String) -> Unit = {},
    onLogoutClick: (() -> Unit)? = null
) {
    when {
        uiState.isLoading && uiState.showcase == null -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryPeach)
            }
        }

        uiState.errorMessage != null && uiState.showcase == null -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = OffWhiteSurface,
                    border = BorderStroke(1.dp, ProfileCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Profil Gagal Dimuat",
                            style = MarginaliaTextStyles.Heading24Bold,
                            color = DeepNavyText,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = uiState.errorMessage,
                            style = MarginaliaTextStyles.Body16Normal,
                            color = DarkGray,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ProfileActivePillColor,
                                contentColor = DeepNavyText
                            )
                        ) {
                            Text("Coba Lagi", style = MarginaliaTextStyles.Body16Bold)
                        }
                    }
                }
            }
        }

        else -> {
            val showcase = uiState.showcase ?: return
            val shelfGroups = rememberShelfGroups(showcase.shelfBooks)

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item(key = "profile_top_bar") {
                    ProfileTopHeader(
                        isOwnProfile = uiState.isOwnProfile,
                        applyStatusBarPadding = applyStatusBarPadding,
                        onBackClick = onBackClick,
                        onLogoutClick = onLogoutClick
                    )
                }

                item(key = "profile_identity_card") {
                    ProfileIdentityCard(
                        showcase = showcase,
                        isOwnProfile = uiState.isOwnProfile,
                        onEditProfileClick = onEditProfileClick
                    )
                }

                item(key = "profile_reading_stats") {
                    ProfileStatsSection(stats = showcase.stats)
                }

                item(key = "profile_favorite_books") {
                    ProfileFavoriteBooksSection(
                        favoriteBooks = showcase.favoriteBooks,
                        onBookClick = onBookClick
                    )
                }

                item(key = "profile_activity_tabs") {
                    ProfileActivityHeader(
                        selectedTab = uiState.selectedActivityTab,
                        onSelectTab = onSelectActivityTab
                    )
                }

                when (uiState.selectedActivityTab) {
                    ProfileActivityTab.SHELF -> {
                        if (shelfGroups.isEmpty()) {
                            item(key = "shelf_empty") {
                                ProfileEmptyActivityCard("Belum ada buku di rak baca.")
                            }
                        } else {
                            items(shelfGroups, key = { it.statusKey }) { group ->
                                ShelfStatusGroupCard(
                                    group = group,
                                    onBookClick = onBookClick
                                )
                            }
                        }
                    }

                    ProfileActivityTab.REVIEWS -> {
                        if (showcase.reviews.isEmpty()) {
                            item(key = "reviews_empty") {
                                ProfileEmptyActivityCard("Belum ada ulasan buku yang ditulis.")
                            }
                        } else {
                            items(showcase.reviews, key = { it.id }) { review ->
                                ProfileReviewCard(
                                    review = review,
                                    onClick = { onBookClick(review.bookId) }
                                )
                            }
                        }
                    }

                    ProfileActivityTab.THREADS -> {
                        if (showcase.threads.isEmpty()) {
                            item(key = "threads_empty") {
                                ProfileEmptyActivityCard("Belum ada thread diskusi yang dibuat.")
                            }
                        } else {
                            items(showcase.threads, key = { it.id }) { thread ->
                                ProfileThreadCard(
                                    thread = thread,
                                    onClick = { onThreadClick(thread.id) }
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
private fun ProfileTopHeader(
    isOwnProfile: Boolean,
    applyStatusBarPadding: Boolean = true,
    onBackClick: () -> Unit,
    onLogoutClick: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (applyStatusBarPadding) Modifier.statusBarsPadding() else Modifier)
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!isOwnProfile) {
                ProfileCircleBackButton(onClick = onBackClick)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = if (isOwnProfile) "Profil Saya" else "Profil Publik",
                fontFamily = IbmPlexSerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (isOwnProfile) 30.sp else 26.sp,
                color = DeepNavyText
            )
        }

        if (isOwnProfile && onLogoutClick != null) {
            Surface(
                onClick = onLogoutClick,
                shape = RoundedCornerShape(50),
                color = OffWhiteSurface,
                border = BorderStroke(1.dp, ProfileCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Logout,
                        contentDescription = "Keluar",
                        tint = TertiaryTerracotta,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Keluar",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TertiaryTerracotta
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileIdentityCard(
    showcase: ProfileShowcaseData,
    isOwnProfile: Boolean,
    onEditProfileClick: () -> Unit
) {
    val profile = showcase.profile
    val displayTitle = profile.displayName?.takeIf { it.isNotBlank() } ?: profile.username
    val roleLabel = if (profile.role.equals("admin", ignoreCase = true)) "Admin" else "Anggota"

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, ProfileCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ProfileAvatar(
                    avatarUrl = profile.avatarUrl,
                    displayName = displayTitle,
                    size = 68.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = displayTitle,
                        fontFamily = IbmPlexSerifFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        lineHeight = 28.sp,
                        color = DeepNavyText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "@${profile.username}",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.5.sp,
                            color = DarkGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ProfileBadgeBackground
                        ) {
                            Text(
                                text = roleLabel,
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = ProfileAccentBrown,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (!profile.bio.isNullOrBlank()) {
                Text(
                    text = profile.bio,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = DeepNavyText
                )
            }

            if (!profile.favoriteQuote.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ProfileInnerSurface,
                    border = BorderStroke(1.dp, ProfileCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "KUTIPAN FAVORIT",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.7.sp,
                            color = ProfileAccentBrown
                        )
                        Text(
                            text = "“${profile.favoriteQuote}”",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = DeepNavyText
                        )
                    }
                }
            }

            if (isOwnProfile) {
                OutlinedButton(
                    onClick = onEditProfileClick,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.2.dp, PrimaryPeach),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = OffWhiteSurface,
                        contentColor = ProfileAccentBrown
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        tint = ProfileAccentBrown,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Edit Profil",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ProfileAccentBrown
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileStatsSection(stats: ProfileReadingStats) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Statistik Membaca",
            fontFamily = IbmPlexSerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = DeepNavyText
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = OffWhiteSurface,
            border = BorderStroke(1.dp, ProfileCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatGridTile(
                        icon = Icons.Outlined.CheckCircle,
                        value = stats.completedCount,
                        label = "Tamat",
                        modifier = Modifier.weight(1f)
                    )
                    StatGridTile(
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        value = stats.readingCount,
                        label = "Sedang Dibaca",
                        modifier = Modifier.weight(1f)
                    )
                    StatGridTile(
                        icon = Icons.Outlined.BookmarkBorder,
                        value = stats.planToReadCount,
                        label = "Ingin Dibaca",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatGridTile(
                        icon = Icons.Outlined.RemoveCircleOutline,
                        value = stats.droppedCount,
                        label = "Dihentikan",
                        modifier = Modifier.weight(1f)
                    )
                    StatGridTile(
                        icon = Icons.Outlined.RateReview,
                        value = stats.reviewCount,
                        label = "Ulasan",
                        modifier = Modifier.weight(1f)
                    )
                    StatGridTile(
                        icon = Icons.Outlined.Forum,
                        value = stats.threadCount,
                        label = "Thread",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatGridTile(
    icon: ImageVector,
    value: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ProfileInnerSurface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ProfileAccentBrown,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = value.toString(),
                    fontFamily = IbmPlexSerifFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = DeepNavyText
                )
            }
            Text(
                text = label,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = DarkGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ProfileFavoriteBooksSection(
    favoriteBooks: List<ProfileBookItem>,
    onBookClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Buku Favorit",
                fontFamily = IbmPlexSerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = DeepNavyText
            )
            Text(
                text = "${favoriteBooks.size} BUKU PILIHAN",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 0.5.sp,
                color = ProfileAccentBrown
            )
        }

        if (favoriteBooks.isEmpty()) {
            ProfileEmptyActivityCard("Belum ada buku favorit yang dipilih.")
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(favoriteBooks, key = { it.bookId }) { book ->
                    Column(
                        modifier = Modifier
                            .width(84.dp)
                            .clickable { onBookClick(book.bookId) },
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProfileBookCover(
                            coverUrl = book.coverUrl,
                            title = book.title,
                            width = 84.dp,
                            height = 118.dp,
                            cornerRadius = 10.dp
                        )
                        Text(
                            text = book.title,
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            color = DeepNavyText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileActivityHeader(
    selectedTab: ProfileActivityTab,
    onSelectTab: (ProfileActivityTab) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Aktivitas",
            fontFamily = IbmPlexSerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = DeepNavyText
        )

        Surface(
            shape = RoundedCornerShape(50),
            color = OffWhiteSurface,
            border = BorderStroke(1.dp, ProfileCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ProfileActivityTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Surface(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) ProfileActivePillColor else Color.Transparent,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                fontFamily = InterFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.5.sp,
                                color = if (isSelected) DeepNavyText else DarkGray
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ShelfStatusGroup(
    val statusKey: String,
    val title: String,
    val icon: ImageVector,
    val books: List<ProfileBookItem>
)

private fun rememberShelfGroups(shelfBooks: List<ProfileBookItem>): List<ShelfStatusGroup> {
    val specs = listOf(
        Triple(ReadingListStatus.FINISHED, "Tamat", Icons.Outlined.CheckCircle),
        Triple(ReadingListStatus.READING, "Sedang Dibaca", Icons.AutoMirrored.Outlined.MenuBook),
        Triple(ReadingListStatus.WANT_TO_READ, "Ingin Dibaca", Icons.Outlined.BookmarkBorder),
        Triple(ReadingListStatus.PAUSED, "Dihentikan", Icons.Outlined.RemoveCircleOutline)
    )
    return specs.mapNotNull { (status, title, icon) ->
        val items = shelfBooks.filter { it.status == status }
        if (items.isEmpty()) null
        else ShelfStatusGroup(
            statusKey = status.databaseValue,
            title = title,
            icon = icon,
            books = items
        )
    }
}

@Composable
private fun ShelfStatusGroupCard(
    group: ShelfStatusGroup,
    onBookClick: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, ProfileCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = group.icon,
                        contentDescription = null,
                        tint = ProfileAccentBrown,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = group.title,
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DeepNavyText
                    )
                }

                Text(
                    text = group.books.size.toString(),
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = ProfileAccentBrown
                )
            }

            HorizontalDivider(color = ProfileCardBorder, thickness = 1.dp)

            group.books.forEachIndexed { index, book ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onBookClick(book.bookId) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = book.title,
                            fontFamily = IbmPlexSerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = DeepNavyText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = book.author,
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = DarkGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = DarkGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (index < group.books.lastIndex) {
                    HorizontalDivider(
                        color = LightGray.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileReviewCard(
    review: ProfileReviewItem,
    onClick: () -> Unit
) {
    val timeText = formatRelativeTimeId(review.createdAt)
    val ratingText = "${review.rating},0"

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, ProfileCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = review.bookTitle,
                fontFamily = IbmPlexSerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = DeepNavyText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = ProfileAccentBrown,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (timeText.isNotEmpty()) "$ratingText · $timeText" else ratingText,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = ProfileAccentBrown
                )
            }

            Text(
                text = review.content,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = DeepNavyText,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileThreadCard(
    thread: ProfileThreadItem,
    onClick: () -> Unit
) {
    val timeText = formatRelativeTimeId(thread.createdAt)
    val metaText = if (timeText.isNotEmpty()) {
        "${thread.commentCount} balasan · $timeText"
    } else {
        "${thread.commentCount} balasan"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, ProfileCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = thread.bookTitle ?: "Diskusi Umum",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = ProfileAccentBrown,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = thread.title,
                fontFamily = IbmPlexSerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                color = DeepNavyText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = thread.body,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = DarkGray,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    tint = ProfileAccentBrown,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = metaText,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = DarkGray
                )
            }
        }
    }
}

@Composable
private fun ProfileEmptyActivityCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, ProfileCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = DarkGray,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp, horizontal = 16.dp)
        )
    }
}

@Preview(name = "Profil Saya - Rak Buku", showBackground = true, widthDp = 390, heightDp = 1100)
@Composable
private fun OwnProfileShelfPreview() {
    MarginaliaTheme {
        Scaffold(
            containerColor = SecondaryCream,
            bottomBar = { BottomNavBar(selected = NavTabEnum.Profil, onTabClick = {}) }
        ) { padding ->
            ProfileContent(
                uiState = ProfileUiState(
                    isLoading = false,
                    isOwnProfile = true,
                    selectedActivityTab = ProfileActivityTab.SHELF,
                    showcase = ProfileDummyData.ownShowcase
                ),
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Preview(name = "Profil Publik - Ulasan", showBackground = true, widthDp = 390, heightDp = 1000)
@Composable
private fun PublicProfileReviewsPreview() {
    MarginaliaTheme {
        Scaffold(containerColor = SecondaryCream) { padding ->
            ProfileContent(
                uiState = ProfileUiState(
                    isLoading = false,
                    isOwnProfile = false,
                    selectedActivityTab = ProfileActivityTab.REVIEWS,
                    showcase = ProfileDummyData.publicShowcase
                ),
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Preview(name = "Profil Saya - Thread", showBackground = true, widthDp = 390, heightDp = 1000)
@Composable
private fun OwnProfileThreadsPreview() {
    MarginaliaTheme {
        Scaffold(
            containerColor = SecondaryCream,
            bottomBar = { BottomNavBar(selected = NavTabEnum.Profil, onTabClick = {}) }
        ) { padding ->
            ProfileContent(
                uiState = ProfileUiState(
                    isLoading = false,
                    isOwnProfile = true,
                    selectedActivityTab = ProfileActivityTab.THREADS,
                    showcase = ProfileDummyData.ownShowcase
                ),
                modifier = Modifier.padding(padding)
            )
        }
    }
}
