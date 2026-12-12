package com.example.marginalia.ui.book

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.data.model.BookGenre
import com.example.marginalia.ui.profile.ProfileBookCover
import com.example.marginalia.ui.theme.DarkGray
import com.example.marginalia.ui.theme.DeepNavyText
import com.example.marginalia.ui.theme.IbmPlexSerifFamily
import com.example.marginalia.ui.theme.InterFamily
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.theme.OffWhiteSurface
import com.example.marginalia.ui.theme.PrimaryPeach
import com.example.marginalia.ui.theme.SecondaryCream
import java.util.Locale

private val SearchBorderColor = Color(0xFFE3D7CC)
private val CardBorderColor = Color(0xFFECE0D4)
private val RatingColor = Color(0xFFC26A38)
private val AccentColor = Color(0xFF92441E)

@Composable
fun BookSearchScreen(
    viewModel: BookViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onBookClick: (BookItem) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BookSearchContent(
        query = uiState.searchQuery,
        onQueryChange = viewModel::onSearchQueryChange,
        books = uiState.catalogBooks,
        isLoading = uiState.isCatalogLoading,
        error = uiState.catalogError,
        onRetry = viewModel::loadBooks,
        onBackClick = onBackClick,
        onBookClick = onBookClick
    )
}

@Composable
fun BookSearchContent(
    query: String,
    onQueryChange: (String) -> Unit,
    books: List<BookItem> = emptyList(),
    isLoading: Boolean = false,
    error: String? = null,
    onRetry: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onBookClick: (BookItem) -> Unit = {}
) {
    var selectedGenre by remember { mutableStateOf("Semua") }
    var selectedSort by remember { mutableStateOf("Terbaru") }

    val genres = remember {
        listOf("Semua") + BookGenre.entries.map { it.label }
    }
    val results = remember(query, selectedGenre, selectedSort, books) {
        val matchingBooks = books.filter { book ->
            val matchesQuery = query.isBlank() ||
                book.title.contains(query.trim(), ignoreCase = true) ||
                book.author.contains(query.trim(), ignoreCase = true) ||
                book.genres.any { it.label.contains(query.trim(), ignoreCase = true) }
            val matchesGenre = selectedGenre == "Semua" ||
                book.genres.any { it.label == selectedGenre }
            matchesQuery && matchesGenre
        }

        when (selectedSort) {
            "Rating tertinggi" -> matchingBooks.sortedByDescending { it.rating ?: 0.0 }
            "Judul A-Z" -> matchingBooks.sortedBy { it.title.lowercase(Locale.ROOT) }
            else -> matchingBooks
        }
    }

    Scaffold(containerColor = SecondaryCream) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp)
            ) {
                SearchInput(
                    query = query,
                    onQueryChange = onQueryChange,
                    onBackClick = onBackClick
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SearchDropdown(
                        label = "Genre",
                        selected = selectedGenre,
                        options = genres,
                        onOptionSelected = { selectedGenre = it }
                    )
                    SearchDropdown(
                        label = "Urutkan",
                        selected = selectedSort,
                        options = listOf("Terbaru", "Rating tertinggi", "Judul A-Z"),
                        onOptionSelected = { selectedSort = it }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 18.dp,
                    bottom = 24.dp
                ),
            ) {
                item(key = "results_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hasil Pencarian",
                            fontFamily = IbmPlexSerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = DeepNavyText
                        )
                        Text(
                            text = "${results.size} buku",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = DarkGray
                        )
                    }
                }

                when {
                    isLoading -> item(key = "search_loading") {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Memuat katalog buku...", fontFamily = InterFamily, fontSize = 13.sp, color = DarkGray)
                        }
                    }
                    error != null -> item(key = "search_error") {
                        Column {
                            Text(error, fontFamily = InterFamily, fontSize = 14.sp, color = DarkGray)
                            TextButton(onClick = onRetry) { Text("Coba lagi") }
                        }
                    }
                    results.isEmpty() -> item(key = "empty_results") {
                        Text(
                            text = if (query.isBlank()) "Belum ada buku di katalog." else "Tidak ada buku yang cocok dengan pencarian ini.",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = DarkGray,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                    else -> itemsIndexed(
                        items = results,
                        key = { _, book -> book.id }
                    ) { index, book ->
                        SearchBookCard(book = book, onClick = { onBookClick(book) })
                        if (index < results.lastIndex) Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchInput(
    query: String,
    onQueryChange: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(50),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, PrimaryPeach),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBackClick,
                modifier = Modifier.size(28.dp),
                shape = RoundedCornerShape(50),
                color = Color.Transparent
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = DeepNavyText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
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
                cursorBrush = SolidColor(PrimaryPeach),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Cari judul buku atau penulis...",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = DarkGray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@Composable
private fun SearchDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Surface(
            onClick = { expanded = true },
            shape = RoundedCornerShape(50),
            color = OffWhiteSurface,
            border = BorderStroke(1.dp, SearchBorderColor),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$label: $selected",
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = DeepNavyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Rounded.ArrowDropDown,
                    contentDescription = "Pilih $label",
                    tint = DarkGray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            fontFamily = InterFamily,
                            fontSize = 14.sp
                        )
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchBookCard(
    book: BookItem,
    onClick: () -> Unit
) {
    val bookMetrics = buildList {
        book.rating?.let { add(String.format(Locale.US, "%.1f", it).replace('.', ',')) }
        book.reviewCount?.let { add("$it ulasan") }
        book.threadCount?.let { add("$it thread") }
    }.joinToString(" · ")
    val details = buildString {
        append(book.author)
        if (book.genres.isNotEmpty()) {
            append(" · ")
            append(book.genres.joinToString(", ") { it.label })
        }
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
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
            ProfileBookCover(
                coverUrl = book.coverUrl,
                title = book.title,
                width = 92.dp,
                height = 132.dp,
                cornerRadius = 12.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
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
                    text = details,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = DarkGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (book.excerpt.isNotBlank()) {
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
                }
                if (bookMetrics.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (book.rating != null) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = RatingColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = bookMetrics,
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = AccentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Book Search Screen", showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun BookSearchScreenPreview() {
    MarginaliaTheme {
        BookSearchContent(
            query = "",
            onQueryChange = {}
        )
    }
}
