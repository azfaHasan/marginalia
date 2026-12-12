package com.example.marginalia.ui.book

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.ui.navigation.BottomNavBar
import com.example.marginalia.ui.navigation.NavTabEnum
import com.example.marginalia.ui.theme.DarkGray
import com.example.marginalia.ui.theme.DeepNavyText
import com.example.marginalia.ui.theme.IbmPlexSerifFamily
import com.example.marginalia.ui.theme.InterFamily
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.theme.OffWhiteSurface
import com.example.marginalia.ui.theme.PrimaryPeach
import com.example.marginalia.ui.theme.SecondaryCream

private enum class ReadingListFilter(val status: ReadingListStatus?) {
    ALL(null),
    READING(ReadingListStatus.READING),
    WANT_TO_READ(ReadingListStatus.WANT_TO_READ),
    FINISHED(ReadingListStatus.FINISHED),
    PAUSED(ReadingListStatus.PAUSED);

    val label: String
        get() = status?.label ?: "Semua"
}

@Composable
fun ReadingListScreen(
    viewModel: BookViewModel = viewModel(),
    selectedTab: NavTabEnum = NavTabEnum.DaftarBaca,
    onTabClick: (NavTabEnum) -> Unit = {},
    onBookClick: (BookItem) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ReadingListContent(
        uiState = uiState,
        selectedTab = selectedTab,
        onTabClick = onTabClick,
        onRetry = viewModel::loadBooks,
        onBookClick = onBookClick,
        onToggleFavorite = viewModel::toggleFavorite,
    )
}

@Composable
fun ReadingListContent(
    uiState: BookListUiState,
    selectedTab: NavTabEnum = NavTabEnum.DaftarBaca,
    onTabClick: (NavTabEnum) -> Unit = {},
    onRetry: () -> Unit = {},
    onBookClick: (BookItem) -> Unit = {},
    onToggleFavorite: ((String) -> Unit)? = null,
) {
    var selectedFilter by rememberSaveable { mutableStateOf(ReadingListFilter.ALL) }
    val filteredItems = remember(uiState.readingListItems, selectedFilter) {
        uiState.readingListItems
            .filter { selectedFilter.status == null || it.status == selectedFilter.status }
            .sortedByDescending { it.isFavorite }
    }

    Scaffold(
        containerColor = SecondaryCream,
        bottomBar = {
            BottomNavBar(selected = selectedTab, onTabClick = onTabClick)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 28.dp)
        ) {
            item(key = "reading_list_title") {
                Text(
                    text = "Daftar Baca",
                    fontFamily = IbmPlexSerifFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = DeepNavyText
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            item(key = "reading_list_filters") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(ReadingListFilter.entries, key = { it.name }) { filter ->
                        ReadingListFilterChip(
                            filter = filter,
                            selected = filter == selectedFilter,
                            onClick = { selectedFilter = filter }
                        )
                    }
                }
            }

            when {
                uiState.isCatalogLoading || uiState.isReadingListLoading -> item(key = "loading") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.height(22.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Memuat daftar baca...",
                            fontFamily = InterFamily,
                            fontSize = 14.sp,
                            color = DarkGray
                        )
                    }
                }
                uiState.readingListError != null || uiState.catalogError != null -> item(key = "error") {
                    ColumnMessage(
                        message = uiState.readingListError ?: uiState.catalogError.orEmpty(),
                        onRetry = onRetry,
                        isError = true
                    )
                }
                filteredItems.isEmpty() -> item(key = "empty") {
                    ColumnMessage(
                        message = if (uiState.readingListItems.isEmpty()) {
                            "Daftar bacamu masih kosong."
                        } else {
                            "Tidak ada buku dengan status ini."
                        },
                        onRetry = null,
                        isError = false
                    )
                }
                else -> items(
                    items = filteredItems,
                    key = { "reading_list_${it.book.id}" }
                ) { item ->
                    BookCard(
                        book = item.book,
                        onClick = { onBookClick(item.book) },
                        shelfStatus = item.status,
                        isFavorite = item.isFavorite,
                        isUpdatingFavorite = item.isUpdatingFavorite,
                        favoriteError = item.favoriteError,
                        onFavoriteClick = onToggleFavorite?.let { toggleFavorite ->
                            { toggleFavorite(item.book.id) }
                        },
                    )
                    if (item != filteredItems.last()) Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ReadingListFilterChip(
    filter: ReadingListFilter,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) PrimaryPeach else OffWhiteSurface,
        border = if (selected) null else BorderStroke(1.dp, PrimaryPeach.copy(alpha = 0.18f)),
        shadowElevation = if (selected) 0.dp else 2.dp,
    ) {
        Text(
            text = filter.label,
            fontFamily = InterFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = DeepNavyText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun ColumnMessage(message: String, onRetry: (() -> Unit)?, isError: Boolean) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = DarkGray
        )
        if (isError && onRetry != null) {
            TextButton(onClick = onRetry) { Text("Coba lagi") }
        }
    }
}

@Preview(name = "Daftar Baca", showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun ReadingListScreenPreview() {
    MarginaliaTheme {
        ReadingListContent(
            uiState = BookListUiState(
                isCatalogLoading = false,
                isReadingListLoading = false
            )
        )
    }
}
