package com.example.marginalia.ui.book

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.ui.auth.AuthViewModel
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
import com.example.marginalia.ui.theme.TertiaryTerracotta
import java.util.Locale

private val SearchBarBorderColor = Color(0xFFE3D7CC)
private val CardBorderColor = Color(0xFFECE0D4)
private val CoverPlaceholderColor = Color(0xFFFAE8D8)
private val AccentAmberBrown = Color(0xFF92441E)
private val RatingStarColor = Color(0xFFC26A38)

@Composable
fun BookListScreen(
    viewModel: BookViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    selectedTab: NavTabEnum = NavTabEnum.Beranda,
    onTabClick: (NavTabEnum) -> Unit = {},
    onBookClick: (BookItem) -> Unit = {},
    onAddBookClick: () -> Unit = {},
    onSeeMoreReadingListClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    BookListContent(
        uiState = uiState,
        isAdmin = authUiState.currentProfile?.role == "admin",
        selectedTab = selectedTab,
        onTabClick = onTabClick,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onClearSearch = viewModel::clearSearch,
        onBookClick = onBookClick,
        onAddBookClick = onAddBookClick,
        onSeeMoreReadingListClick = onSeeMoreReadingListClick
    )
}

@Composable
fun BookListContent(
    uiState: BookListUiState,
    isAdmin: Boolean = false,
    selectedTab: NavTabEnum = NavTabEnum.Beranda,
    onTabClick: (NavTabEnum) -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onBookClick: (BookItem) -> Unit = {},
    onAddBookClick: () -> Unit = {},
    onSeeMoreReadingListClick: () -> Unit = {}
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 24.dp
            )
        ) {
            item(key = "search_bar") {
                BookSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onClearClick = onClearSearch
                )
            }

            if (isAdmin) {
                item(key = "add_book_action") {
                    Button(
                        onClick = onAddBookClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(72.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryPeach,
                            contentColor = DeepNavyText
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Tambah Buku",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            if (uiState.searchQuery.isBlank()) {
                bookSection(
                    sectionKey = "reading_list",
                    title = "Dari daftar bacamu",
                    books = uiState.readingListBooks,
                    topSpacing = 18,
                    actionLabel = "Lihat lebih banyak",
                    onActionClick = onSeeMoreReadingListClick,
                    onBookClick = onBookClick
                )

                bookSection(
                    sectionKey = "popular",
                    title = "Populer minggu ini",
                    books = uiState.popularBooks,
                    topSpacing = 22,
                    onBookClick = onBookClick
                )

                bookSection(
                    sectionKey = "new_uploads",
                    title = "Baru di upload",
                    books = uiState.newlyUploadedBooks,
                    topSpacing = 22,
                    onBookClick = onBookClick
                )
            } else {
                val results = uiState.searchResults
                item(key = "search_results_header") {
                    Spacer(modifier = Modifier.height(18.dp))
                    BookSectionHeader(title = "Hasil pencarian")
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (results.isEmpty()) {
                    item(key = "search_empty") {
                        Text(
                            text = "Tidak ada buku yang cocok dengan \"${uiState.searchQuery}\".",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = DarkGray,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                } else {
                    items(
                        items = results,
                        key = { "search_${it.id}" }
                    ) { book ->
                        BookCard(
                            book = book,
                            onClick = { onBookClick(book) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

private fun LazyListScope.bookSection(
    sectionKey: String,
    title: String,
    books: List<BookItem>,
    topSpacing: Int,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    onBookClick: (BookItem) -> Unit
) {
    if (books.isEmpty()) return

    item(key = "${sectionKey}_header") {
        Spacer(modifier = Modifier.height(topSpacing.dp))
        BookSectionHeader(
            title = title,
            actionLabel = actionLabel,
            onActionClick = onActionClick
        )
        Spacer(modifier = Modifier.height(12.dp))
    }

    items(
        items = books,
        key = { "${sectionKey}_${it.id}" }
    ) { book ->
        BookCard(
            book = book,
            onClick = { onBookClick(book) }
        )
        if (book != books.last()) {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BookSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(50),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, SearchBarBorderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Cari buku",
                tint = DarkGray,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = DeepNavyText
                ),
                cursorBrush = SolidColor(TertiaryTerracotta),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Cari judul buku atau penulis...",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = DarkGray.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        innerTextField()
                    }
                }
            )
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = onClearClick,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus pencarian",
                        tint = DarkGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BookSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = IbmPlexSerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = DeepNavyText
        )

        if ((actionLabel != null) && (onActionClick != null)) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = AccentAmberBrown,
                    textDecoration = TextDecoration.Underline
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = actionLabel,
                    tint = AccentAmberBrown,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun BookCard(
    book: BookItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedRating = String.format(Locale.US, "%.1f", book.rating).replace('.', ',')
    val metaText = buildString {
        append(book.author)
        if (book.genres.isNotEmpty()) {
            append(" · ")
            append(book.genres.joinToString(", "))
        }
    }

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, CardBorderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .width(92.dp)
                    .height(132.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CoverPlaceholderColor)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = book.title,
                    fontFamily = IbmPlexSerifFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    color = DeepNavyText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = metaText,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = DarkGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "“${book.excerpt}”",
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = DeepNavyText.copy(alpha = 0.9f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = RatingStarColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$formattedRating · ${book.reviewCount} ulasan · ${book.threadCount} thread",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = AccentAmberBrown,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(name = "Book List Screen", showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun BookListScreenPreview() {
    MarginaliaTheme {
        BookListContent(
            uiState = BookDummyData.createSampleUiState(),
            selectedTab = NavTabEnum.Beranda
        )
    }
}

@Preview(name = "Book List Screen (Full)", showBackground = true, widthDp = 390, heightDp = 1540)
@Composable
private fun BookListScreenFullPreview() {
    MarginaliaTheme {
        BookListContent(
            uiState = BookDummyData.createSampleUiState(),
            selectedTab = NavTabEnum.Beranda
        )
    }
}
