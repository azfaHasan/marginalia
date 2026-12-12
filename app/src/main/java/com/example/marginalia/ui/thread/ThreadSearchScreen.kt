package com.example.marginalia.ui.thread

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.marginalia.R
import com.example.marginalia.data.model.BookGenre
import com.example.marginalia.ui.theme.*

@Composable
fun ThreadSearchScreen(
    viewModel: ThreadViewModel,
    onBackClick: () -> Unit,
    onThreadClick: (String) -> Unit,
    onEditThreadClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var genreMenuExpanded by remember { mutableStateOf(false) }

    val genres = remember {
        listOf("Semua") + BookGenre.entries.map { it.label }
    }

    Scaffold(
        containerColor = SecondaryCream
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ============================================================
            // BAGIAN ATAS TETAP (FIXED): SEARCH PILL + FILTER GENRE + HEADER
            // ============================================================
            Spacer(modifier = Modifier.height(12.dp))

            // Search Pill Bar
            Surface(
                shape = RoundedCornerShape(50),
                color = OffWhiteSurface,
                border = BorderStroke(1.5.dp, PrimaryPeach),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(48.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Kembali",
                            tint = DeepNavyText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (uiState.searchQuery.isEmpty()) {
                            Text(
                                text = "Cari judul thread atau isi diskusi...",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = DarkGray
                            )
                        }
                        BasicTextField(
                            value = uiState.searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            singleLine = true,
                            textStyle = MarginaliaTextStyles.Body16Normal.copy(
                                fontSize = 14.sp,
                                color = DeepNavyText
                            ),
                            cursorBrush = SolidColor(TertiaryTerracotta),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.updateSearchQuery("") },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = "Hapus Pencarian",
                                tint = DarkGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Dropdown Pill (Hanya Genre dari BookGenre)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OffWhiteSurface,
                    border = BorderStroke(1.dp, LightGray.copy(alpha = 0.7f)),
                    shadowElevation = 1.dp,
                    modifier = Modifier.clickable { genreMenuExpanded = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Genre: ${uiState.selectedGenreFilter}",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DeepNavyText
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            painter = painterResource(id = R.drawable.ic_expand_more),
                            contentDescription = null,
                            tint = DeepNavyText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = genreMenuExpanded,
                    onDismissRequest = { genreMenuExpanded = false },
                    containerColor = OffWhiteSurface
                ) {
                    genres.forEach { genre ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = genre,
                                    fontFamily = InterFamily,
                                    fontWeight = if (genre == uiState.selectedGenreFilter) FontWeight.Bold else FontWeight.Medium,
                                    color = DeepNavyText
                                )
                            },
                            onClick = {
                                viewModel.selectSearchGenre(genre)
                                genreMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Header "Hasil Pencarian" + Jumlah Thread (Fixed)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hasil Pencarian",
                    style = MarginaliaTextStyles.Heading24Bold,
                    color = DeepNavyText
                )
                Text(
                    text = "${uiState.searchedThreads.size} thread",
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = DarkGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ============================================================
            // BAGIAN BAWAH SCROLLABLE: HANYA HASIL PENCARIAN (LazyColumn)
            // ============================================================
            if (uiState.searchedThreads.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ditemukan thread yang sesuai dengan pencarian Anda.",
                        style = MarginaliaTextStyles.Body16Normal,
                        color = DarkGray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 2.dp,
                        bottom = 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = uiState.searchedThreads,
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