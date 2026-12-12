package com.example.marginalia.ui.thread

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.marginalia.R
import com.example.marginalia.data.model.ThreadFilterCategory
import com.example.marginalia.data.model.ThreadItem
import com.example.marginalia.ui.navigation.NavTabEnum
import com.example.marginalia.ui.theme.*
import com.example.marginalia.ui.navigation.BottomNavBar

@Composable
fun ThreadListScreen(
    viewModel: ThreadViewModel,
    selectedTab: NavTabEnum = NavTabEnum.Thread,
    onTabClick: (NavTabEnum) -> Unit,
    onBackClick: () -> Unit,
    onSearchBarClick: () -> Unit,
    onCreateThreadClick: () -> Unit,
    onEditThreadClick: (String) -> Unit,
    onThreadClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadInitialData()
    }

    Scaffold(
        containerColor = SecondaryCream,
        topBar = {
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
                    text = "Thread",
                    style = MarginaliaTextStyles.Body18Bold,
                    color = DeepNavyText
                )
            }
        },
        bottomBar = {
            BottomNavBar(selected = selectedTab, onTabClick = onTabClick)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ============================================================
            // BAGIAN ATAS TETAP (FIXED): SEARCH BAR + TOMBOL '+' + FILTER
            // ============================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Kotak Search (klik menuju ThreadSearchScreen)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = OffWhiteSurface,
                    border = BorderStroke(1.dp, LightGray),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable { onSearchBarClick() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Cari Thread",
                            tint = DarkGray,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Rekomendasi buku klasik",
                            style = MarginaliaTextStyles.Body16Normal,
                            color = LightGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Tombol Tambah Thread (+)
                Button(
                    onClick = onCreateThreadClick,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPeach,
                        contentColor = OffWhiteSurface
                    ),
                    modifier = Modifier
                        .width(72.dp)
                        .height(48.dp)
                        .shadow(2.dp, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_add),
                        contentDescription = "Buat Thread",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Baris Kategori Filter (Menggunakan LazyRow agar responsif di layar kecil)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ThreadFilterCategory.entries) { category ->
                    val isSelected = uiState.selectedCategory == category
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) PrimaryPeach else OffWhiteSurface,
                        border = if (isSelected) null else BorderStroke(1.dp, LightGray.copy(alpha = 0.6f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .height(32.dp)
                            .clickable { viewModel.selectCategory(category) }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        ) {
                            Text(
                                text = category.label,
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isSelected) OffWhiteSurface else DarkGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ============================================================
            // BAGIAN BAWAH SCROLLABLE: HANYA DAFTAR KARTU THREAD (LazyColumn)
            // ============================================================
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryPeach)
                    }
                }
                uiState.filteredThreads.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.selectedCategory == ThreadFilterCategory.Diikuti) {
                                "Belum ada thread yang Anda ikuti."
                            } else {
                                "Belum ada diskusi pada kategori ini."
                            },
                            style = MarginaliaTextStyles.Body16Normal,
                            color = DarkGray
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 2.dp,
                            bottom = 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = uiState.filteredThreads,
                            key = { it.id }
                        ) { thread ->
                            ThreadCardItem(
                                thread = thread,
                                isOwner = uiState.currentUserId != null && thread.userId == uiState.currentUserId,
                                onCardClick = { onThreadClick(thread.id) },
                                onUpvoteClick = { viewModel.onVoteClick(thread, 1) },
                                onDownvoteClick = { viewModel.onVoteClick(thread, -1) },
                                onEditClick = { onEditThreadClick(thread.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ThreadCardItem(
    thread: ThreadItem,
    isOwner: Boolean,
    onCardClick: () -> Unit,
    onUpvoteClick: () -> Unit,
    onDownvoteClick: () -> Unit,
    onEditClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, PrimaryPeach),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Judul Thread
            Text(
                text = thread.title,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                color = DarkGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Cuplikan Konten Pembahasan
            Text(
                text = thread.body,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                color = DeepNavyText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Metadata Buku & Genre (IBM Plex Serif berwarna PrimaryPeach)
            val bookTitle = thread.books?.title ?: "-"
            val bookGenre = thread.books?.formattedGenres ?: "-"

            Text(
                text = "Buku: $bookTitle",
                fontFamily = IbmPlexSerifFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = PrimaryPeach
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Genre: $bookGenre",
                fontFamily = IbmPlexSerifFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = PrimaryPeach
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Baris Action Pills (Upvote/Downvote, Jumlah Komentar, & Edit jika milik sendiri)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Kapsul Vote
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OffWhiteSurface,
                    border = BorderStroke(1.dp, LightGray.copy(alpha = 0.7f)),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val upColor = if (thread.userVote == 1) PrimaryPeach else DarkGray
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(1.dp, upColor, CircleShape)
                                .clickable { onUpvoteClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_upward),
                                contentDescription = "Upvote",
                                tint = upColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = thread.voteScore.toString(),
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (thread.userVote == -1) TertiaryTerracotta else PrimaryPeach
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        val downColor = if (thread.userVote == -1) TertiaryTerracotta else DarkGray
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(1.dp, downColor, CircleShape)
                                .clickable { onDownvoteClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_downward),
                                contentDescription = "Downvote",
                                tint = downColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Kapsul Jumlah Komentar
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OffWhiteSurface,
                    border = BorderStroke(1.dp, LightGray.copy(alpha = 0.7f)),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_forum),
                            contentDescription = "Komentar",
                            tint = DeepNavyText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = thread.commentCount.toString(),
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DeepNavyText
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Tombol Edit khusus pembuat thread
                if (isOwner) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = OffWhiteSurface,
                        border = BorderStroke(1.dp, PrimaryPeach),
                        modifier = Modifier.clickable { onEditClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_edit),
                                contentDescription = "Edit Thread",
                                tint = PrimaryPeach,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Edit",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PrimaryPeach
                            )
                        }
                    }
                }
            }
        }
    }
}
