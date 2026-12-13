package com.example.marginalia.ui.book

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.ui.auth.AuthViewModel
import com.example.marginalia.ui.profile.ProfileBookCover
import com.example.marginalia.ui.theme.DarkGray
import com.example.marginalia.ui.theme.DeepNavyText
import com.example.marginalia.ui.theme.IbmPlexSerifFamily
import com.example.marginalia.ui.theme.InterFamily
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.theme.OffWhiteSurface
import com.example.marginalia.ui.theme.PrimaryPeach
import com.example.marginalia.ui.theme.SecondaryCream
import com.example.marginalia.data.repository.BookReview
import com.example.marginalia.data.repository.BookReviewReply
import io.github.jan.supabase.auth.status.SessionStatus
import java.util.Locale

private val CardBorderColor = Color(0xFFECE0D4)
private val ButtonBorderColor = Color(0xFFE3D7CC)
private val GenreChipTextColor = Color(0xFF3D1F0E)
private val AccentAmberBrown = Color(0xFF92441E)
private val RatingStarColor = Color(0xFFC26A38)
private val SavedBookshelfColor = Color(0xFFC87D55)
private val DeleteActionColor = Color(0xFFC62828)

@Composable
fun BookDetailScreen(
    bookId: String? = null,
    viewModel: BookViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onThreadClick: (BookItem) -> Unit = {},
    authViewModel: AuthViewModel = viewModel(),
    onEditBookClick: (BookItem) -> Unit = {},
    onRequireLogin: () -> Unit = {}
) {
    LaunchedEffect(bookId) {
        if (bookId != null) {
            viewModel.selectBook(bookId)
        }
    }

    val detailUiState by viewModel.detailUiState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val sessionStatus by authViewModel.sessionStatus.collectAsStateWithLifecycle(
        initialValue = SessionStatus.Initializing
    )
    val isLoggedIn = when (sessionStatus) {
        is SessionStatus.Authenticated -> true
        is SessionStatus.NotAuthenticated -> false
        else -> null
    }

    LaunchedEffect(detailUiState.isDeleted) {
        if (detailUiState.isDeleted) onBackClick()
    }

    BookDetailContent(
        uiState = detailUiState,
        isAdmin = authUiState.currentProfile?.role == "admin",
        isLoggedIn = isLoggedIn,
        onRequireLogin = onRequireLogin,
        onBackClick = onBackClick,
        onSetReadingListStatus = { status ->
            detailUiState.book?.let { book ->
                viewModel.setReadingListStatus(book.id, status)
            }
        },
        onRemoveFromReadingList = {
            detailUiState.book?.let { book ->
                viewModel.removeBookFromReadingList(book.id)
            }
        },
        onToggleFavorite = {
            detailUiState.book?.let { book ->
                viewModel.toggleFavorite(book.id)
            }
        },
        onThreadClick = {
            detailUiState.book?.let(onThreadClick)
        },
        onEditBookClick = { book -> onEditBookClick(book) },
        onDeleteBookClick = { book -> viewModel.deleteBook(book.id) },
        onSubmitReview = viewModel::saveReview,
        onEditReview = viewModel::editReview,
        onCancelReviewEdit = viewModel::cancelReviewEdit,
        onDeleteReview = viewModel::deleteReview,
        onReplyToReview = viewModel::addReviewReply,
        onDeleteReviewReply = viewModel::deleteReviewReply,
        onEditReviewReply = viewModel::updateReviewReply
    )
}

@Composable
fun BookDetailContent(
    uiState: BookDetailUiState,
    isLoggedIn: Boolean? = null,
    onRequireLogin: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onSetReadingListStatus: (ReadingListStatus) -> Unit = {},
    onRemoveFromReadingList: () -> Unit = {},
    onToggleFavorite: () -> Unit = {},
    onThreadClick: () -> Unit = {},
    isAdmin: Boolean = false,
    onEditBookClick: (BookItem) -> Unit = {},
    onDeleteBookClick: (BookItem) -> Unit = {},
    onSubmitReview: (Int, String) -> Unit = { _, _ -> },
    onEditReview: (BookReview) -> Unit = {},
    onCancelReviewEdit: () -> Unit = {},
    onDeleteReview: (String) -> Unit = {},
    onReplyToReview: (String, String) -> Unit = { _, _ -> },
    onDeleteReviewReply: (String) -> Unit = {},
    onEditReviewReply: (String, String) -> Unit = { _, _ -> }
) {
    val book = uiState.book
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var showBookshelfSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = SecondaryCream
    ) { innerPadding ->
        if (book == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Memuat buku...", fontFamily = InterFamily, color = DarkGray)
                    } else {
                        Text(
                            text = uiState.error ?: "Buku tidak ditemukan.",
                            fontFamily = IbmPlexSerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = DeepNavyText
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onBackClick,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ButtonBorderColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = OffWhiteSurface,
                            contentColor = DeepNavyText
                        )
                    ) {
                        Text(
                            text = "Kembali",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 32.dp
            )
        ) {
            item(key = "top_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BookDetailBackButton(onClick = onBackClick)
                    if (uiState.isInReadingList) {
                        BookFavoriteButton(
                            isFavorite = uiState.isFavorite,
                            isUpdating = uiState.isUpdatingFavorite,
                            onClick = onToggleFavorite
                        )
                    }
                }
                uiState.favoriteError?.let { error ->
                    Text(
                        text = error,
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        color = DeleteActionColor,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item(key = "book_header") {
                BookHeaderSection(book = book)
                Spacer(modifier = Modifier.height(18.dp))
            }

            if (isAdmin) {
                item(key = "admin_actions") {
                    BookAdminActionsRow(
                        onEditClick = { onEditBookClick(book) },
                        onDeleteClick = { showDeleteConfirmation = true }
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            item(key = "action_buttons") {
                BookActionButtonsRow(
                    isInReadingList = uiState.isInReadingList,
                    isUpdatingReadingListStatus = uiState.isUpdatingReadingListStatus,
                    threadCount = book.threadCount,
                    onBookshelfClick = {
                        when (isLoggedIn) {
                            true -> showBookshelfSheet = true
                            false -> onRequireLogin()
                            null -> Unit
                        }
                    },
                    onThreadClick = onThreadClick
                )
                uiState.readingListStatusError?.let { error ->
                    Text(
                        text = error,
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        color = DeleteActionColor,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))
            }

            item(key = "synopsis_section") {
                BookSynopsisSection(book = book)
                Spacer(modifier = Modifier.height(24.dp))
            }

            item(key = "reviews") {
                BookReviewsSection(
                    uiState = uiState,
                    onSubmitReview = onSubmitReview,
                    onEditReview = onEditReview,
                    onCancelEdit = onCancelReviewEdit,
                    onDeleteReview = onDeleteReview,
                    onReplyToReview = onReplyToReview,
                    onDeleteReviewReply = onDeleteReviewReply,
                    onEditReviewReply = onEditReviewReply,
                )
            }
        }

        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = {
                    if (!uiState.isDeleting) showDeleteConfirmation = false
                },
                icon = {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = Color(0xFFFFF8F3),
                        border = BorderStroke(1.dp, ButtonBorderColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = DeleteActionColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                title = {
                    Text(
                        text = "Hapus Buku Ini?",
                        fontFamily = IbmPlexSerifFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = DeepNavyText,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Buku “${book.title}” beserta seluruh ulasan dan thread terkait akan dihapus permanen dari katalog Marginalia.",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = DarkGray,
                            textAlign = TextAlign.Center
                        )
                        uiState.deleteError?.let { error ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = error,
                                color = DeleteActionColor,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showDeleteConfirmation = false },
                            enabled = !uiState.isDeleting,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ButtonBorderColor),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = OffWhiteSurface,
                                contentColor = DeepNavyText
                            )
                        ) {
                            Text(
                                text = "Batal",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Button(
                            onClick = { onDeleteBookClick(book) },
                            enabled = !uiState.isDeleting,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeleteActionColor,
                                contentColor = OffWhiteSurface
                            )
                        ) {
                            if (!uiState.isDeleting) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = if (uiState.isDeleting) "Menghapus..." else "Hapus",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = OffWhiteSurface,
                tonalElevation = 4.dp
            )
        }

        if (showBookshelfSheet) {
            BookShelfModalBottomSheet(
                selectedStatus = uiState.readingListStatus,
                isUpdating = uiState.isUpdatingReadingListStatus,
                onDismissRequest = { showBookshelfSheet = false },
                onStatusSelected = { status ->
                    onSetReadingListStatus(status)
                    showBookshelfSheet = false
                },
                onRemoveFromShelf = {
                    onRemoveFromReadingList()
                    showBookshelfSheet = false
                }
            )
        }
    }
}

@Composable
private fun BookAdminActionsRow(
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
    ) {
        BookAdminActionButton(
            icon = Icons.Rounded.Edit,
            contentDescription = "Edit buku",
            tint = DeepNavyText,
            onClick = onEditClick
        )
        BookAdminActionButton(
            icon = Icons.Rounded.Delete,
            contentDescription = "Hapus buku",
            tint = DeleteActionColor,
            onClick = onDeleteClick
        )
    }
}

@Composable
private fun BookAdminActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(64.dp),
        shape = CircleShape,
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, ButtonBorderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun BookDetailBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        shape = CircleShape,
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, CardBorderColor),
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

@Composable
private fun BookFavoriteButton(
    isFavorite: Boolean,
    isUpdating: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = !isUpdating,
        modifier = Modifier.size(48.dp),
        shape = CircleShape,
        color = if (isFavorite) Color(0xFFFFEEE6) else OffWhiteSurface,
        border = BorderStroke(1.dp, CardBorderColor),
        shadowElevation = 0.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isUpdating) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "Hapus dari favorit" else "Tambahkan ke favorit",
                    tint = if (isFavorite) AccentAmberBrown else DarkGray,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookHeaderSection(
    book: BookItem,
    modifier: Modifier = Modifier
) {
    val formattedRating = book.rating?.let { String.format(Locale.US, "%.1f", it).replace('.', ',') }
    val bookMetrics = buildList {
        formattedRating?.let(::add)
        book.reviewCount?.let { add("$it ulasan") }
        book.threadCount?.let { add("$it thread") }
    }.joinToString(" · ")

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        ProfileBookCover(
            coverUrl = book.coverUrl,
            title = book.title,
            width = 108.dp,
            height = 156.dp,
            cornerRadius = 14.dp
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            if (book.genres.isNotEmpty() || book.pageCount > 0) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    book.genres.forEach { genre ->
                        GenreChip(text = genre.label)
                    }
                    if (book.pageCount > 0) {
                        Text(
                            text = "${book.pageCount} hlm",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = DarkGray,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = book.title,
                fontFamily = IbmPlexSerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                lineHeight = 29.sp,
                color = DeepNavyText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Karya ${book.author}",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = DarkGray
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (bookMetrics.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (formattedRating != null) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = RatingStarColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = bookMetrics,
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = AccentAmberBrown,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun GenreChip(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = PrimaryPeach,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Text(
            text = text,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = GenreChipTextColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun BookActionButtonsRow(
    isInReadingList: Boolean,
    isUpdatingReadingListStatus: Boolean,
    threadCount: Int?,
    onBookshelfClick: () -> Unit,
    onThreadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onBookshelfClick,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp),
            enabled = !isUpdatingReadingListStatus,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isInReadingList) SavedBookshelfColor else PrimaryPeach,
                contentColor = OffWhiteSurface
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = if (isInReadingList) {
                    Icons.Rounded.BookmarkAdded
                } else {
                    Icons.Outlined.BookmarkAdd
                },
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isInReadingList) "Di Rak Buku" else "Rak Buku",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        OutlinedButton(
            onClick = onThreadClick,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, ButtonBorderColor),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = OffWhiteSurface,
                contentColor = DeepNavyText
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = threadCount?.let { "Thread ($it)" } ?: "Thread",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookShelfModalBottomSheet(
    selectedStatus: ReadingListStatus?,
    isUpdating: Boolean,
    onDismissRequest: () -> Unit,
    onStatusSelected: (ReadingListStatus) -> Unit,
    onRemoveFromShelf: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = OffWhiteSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        BookShelfStatusOptions(
            selectedStatus = selectedStatus,
            isUpdating = isUpdating,
            onStatusSelected = onStatusSelected,
            onRemoveFromShelf = onRemoveFromShelf
        )
    }
}

@Composable
private fun BookShelfStatusOptions(
    selectedStatus: ReadingListStatus?,
    isUpdating: Boolean,
    onStatusSelected: (ReadingListStatus) -> Unit,
    onRemoveFromShelf: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        ReadingListStatus.entries.forEach { status ->
            Surface(
                onClick = { onStatusSelected(status) },
                enabled = !isUpdating,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = if (status == selectedStatus) Color(0xFFFFEEE6) else OffWhiteSurface,
                border = BorderStroke(1.dp, CardBorderColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 40.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append(status.label)
                            withStyle(SpanStyle(fontStyle = FontStyle.Italic, fontWeight = FontWeight.Normal)) {
                                append(" (${status.subtitle})")
                            }
                        },
                        modifier = Modifier.weight(1f),
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = DeepNavyText
                    )
                    if (status == selectedStatus) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdded,
                            contentDescription = "Status rak terpilih",
                            tint = SavedBookshelfColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Surface(
            onClick = onRemoveFromShelf,
            enabled = !isUpdating,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = OffWhiteSurface
        ) {
            Text(
                text = "Keluarkan dari Rak",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = DeleteActionColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun BookSynopsisSection(
    book: BookItem,
    modifier: Modifier = Modifier
) {
    val synopsisText = book.synopsis.ifBlank { book.excerpt.ifBlank { "Sinopsis belum tersedia." } }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Sinopsis",
            fontFamily = IbmPlexSerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = DeepNavyText
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = synopsisText,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = DarkGray
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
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
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookMetadataItem(
                    label = "Tahun Terbit",
                    value = if (book.publishYear > 0) book.publishYear.toString() else "-",
                    modifier = Modifier.weight(1f)
                )
                BookMetadataItem(
                    label = "Jumlah Halaman",
                    value = if (book.pageCount > 0) "${book.pageCount} halaman" else "-",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BookMetadataItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = DarkGray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = InterFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = DeepNavyText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BookReviewsSection(
    uiState: BookDetailUiState,
    onSubmitReview: (Int, String) -> Unit,
    onEditReview: (BookReview) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteReview: (String) -> Unit,
    onReplyToReview: (String, String) -> Unit,
    onDeleteReviewReply: (String) -> Unit,
    onEditReviewReply: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val editingReview = uiState.reviews.firstOrNull { it.id == uiState.editingReviewId }
    var rating by remember(uiState.editingReviewId) { mutableStateOf(editingReview?.rating ?: 0) }
    var content by remember(uiState.editingReviewId) { mutableStateOf(editingReview?.content.orEmpty()) }
    var replyingReviewId by remember { mutableStateOf<String?>(null) }
    var replyContent by remember(replyingReviewId) { mutableStateOf("") }
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Ulasan Pembaca",
            fontFamily = IbmPlexSerifFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = DeepNavyText
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = OffWhiteSurface,
            border = BorderStroke(1.dp, CardBorderColor),
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(if (editingReview == null) "Tulis ulasan Anda" else "Edit ulasan Anda", fontFamily = InterFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepNavyText)
                    Row {
                        (1..5).forEach { value ->
                            Icon(
                                imageVector = if (value <= rating) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Rating $value bintang",
                                tint = RatingStarColor,
                                modifier = Modifier.size(28.dp).clickable { rating = value }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
                    placeholder = { Text("Bagikan kesan atau catatan tentang buku ini...", fontFamily = InterFamily, fontSize = 12.sp) },
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFFFFF8F3), unfocusedContainerColor = Color(0xFFFFF8F3), focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                    maxLines = 4
                )
                uiState.reviewError?.let { Text(it, color = DeleteActionColor, fontFamily = InterFamily, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp)) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    if (editingReview != null) Text("Batal", Modifier.clickable { onCancelEdit() }.padding(end = 12.dp), color = DarkGray, fontFamily = InterFamily, fontSize = 13.sp)
                    Button(
                        onClick = { onSubmitReview(rating, content) },
                        enabled = !uiState.isSavingReview && uiState.currentUserId != null,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPeach, contentColor = GenreChipTextColor),
                        modifier = Modifier.padding(top = 10.dp)
                    ) { Text(if (uiState.isSavingReview) "Mengirim..." else if (editingReview == null) "Kirim Ulasan" else "Simpan", fontFamily = InterFamily, fontWeight = FontWeight.Bold) }
                }
                if (uiState.currentUserId == null) Text("Masuk untuk memberikan ulasan.", fontFamily = InterFamily, fontSize = 12.sp, color = DarkGray, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Spacer(Modifier.height(8.dp))
        if (uiState.reviews.isEmpty()) {
            Text("Belum ada ulasan untuk buku ini.", fontFamily = InterFamily, fontSize = 13.sp, color = DarkGray, modifier = Modifier.padding(vertical = 12.dp))
        }
        uiState.reviews.forEach { review ->
            Surface(Modifier.fillMaxWidth().padding(bottom = 8.dp), shape = RoundedCornerShape(16.dp), color = OffWhiteSurface, border = BorderStroke(1.dp, CardBorderColor)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(Modifier.size(36.dp), shape = CircleShape, color = PrimaryPeach) { Box(contentAlignment = Alignment.Center) { Text(review.displayName.take(1).uppercase(), fontFamily = InterFamily, fontWeight = FontWeight.Bold, color = GenreChipTextColor) } }
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(review.displayName, fontFamily = InterFamily, fontWeight = FontWeight.Bold, color = DeepNavyText, fontSize = 14.sp)
                            Text("★ ${review.rating},0 · ${review.createdAt.take(10)}", fontFamily = InterFamily, color = DarkGray, fontSize = 12.sp)
                        }
                        if (review.userId == uiState.currentUserId) {
                            Text("Edit", Modifier.clickable { onEditReview(review) }.padding(6.dp), color = AccentAmberBrown, fontFamily = InterFamily, fontSize = 12.sp)
                            Text("Hapus", Modifier.clickable { onDeleteReview(review.id) }.padding(6.dp), color = DeleteActionColor, fontFamily = InterFamily, fontSize = 12.sp)
                        }
                    }
                    Text(review.content, Modifier.padding(top = 12.dp), fontFamily = InterFamily, color = DeepNavyText, fontSize = 13.sp, lineHeight = 19.sp)
                    uiState.reviewReplies.filter { it.reviewId == review.id }.forEach { reply ->
                        ReviewReplyRow(
                            reply = reply,
                            currentUserId = uiState.currentUserId,
                            isDeleting = uiState.deletingReplyId == reply.id,
                            onDelete = { onDeleteReviewReply(reply.id) },
                            isSaving = uiState.isSavingReply,
                            onSaveEdit = { updated -> onEditReviewReply(reply.id, updated) },
                        )
                    }
                    uiState.replyError?.let {
                        Text(it, color = DeleteActionColor, fontFamily = InterFamily, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                    if (replyingReviewId == review.id) {
                        Column(Modifier.fillMaxWidth().padding(start = 18.dp, top = 8.dp)) {
                            TextField(
                                value = replyContent,
                                onValueChange = { replyContent = it },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                                placeholder = { Text("Tulis balasan...", fontFamily = InterFamily, fontSize = 12.sp) },
                                shape = RoundedCornerShape(12.dp),
                                colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFFFFF8F3), unfocusedContainerColor = Color(0xFFFFF8F3), focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                                maxLines = 3
                            )
                            if (uiState.currentUserId == null) {
                                Text("Masuk untuk mengirim balasan.", fontFamily = InterFamily, fontSize = 12.sp, color = DarkGray)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                                Text("Batal", Modifier.clickable { replyingReviewId = null }.padding(8.dp), color = DarkGray, fontFamily = InterFamily, fontSize = 12.sp)
                                Button(
                                    onClick = { onReplyToReview(review.id, replyContent); replyContent = "" },
                                    enabled = uiState.currentUserId != null && !uiState.isSavingReply && replyContent.isNotBlank(),
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPeach, contentColor = GenreChipTextColor)
                                ) { Text(if (uiState.isSavingReply) "Mengirim..." else "Kirim Balasan", fontFamily = InterFamily, fontSize = 12.sp) }
                            }
                        }
                    } else {
                        Text(
                            if (uiState.currentUserId == null) "Masuk untuk membalas" else "Balas ulasan",
                            Modifier.clickable { replyingReviewId = review.id }.padding(top = 10.dp),
                            color = AccentAmberBrown,
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewReplyRow(
    reply: BookReviewReply,
    currentUserId: String?,
    isDeleting: Boolean,
    isSaving: Boolean,
    onDelete: () -> Unit,
    onSaveEdit: (String) -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var isEditing by remember(reply.id) { mutableStateOf(false) }
    var editedContent by remember(reply.id) { mutableStateOf(reply.content) }
    Row(
        Modifier.fillMaxWidth().padding(start = 18.dp, top = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(Modifier.size(28.dp), shape = CircleShape, color = Color(0xFFFFD8C5)) {
            Box(contentAlignment = Alignment.Center) {
                Text(reply.displayName.take(1).uppercase(), fontFamily = InterFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = GenreChipTextColor)
            }
        }
        Column(Modifier.weight(1f).padding(start = 8.dp)) {
            Text(reply.displayName, fontFamily = InterFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = DeepNavyText)
            if (isEditing) {
                TextField(
                    value = editedContent,
                    onValueChange = { editedContent = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFFFFF8F3), unfocusedContainerColor = Color(0xFFFFF8F3), focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent),
                    maxLines = 4,
                )
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    Text("Batal", Modifier.clickable { isEditing = false }.padding(8.dp), fontFamily = InterFamily, fontSize = 11.sp, color = DarkGray)
                    Text(
                        if (isSaving) "Menyimpan..." else "Simpan",
                        Modifier.clickable(enabled = !isSaving && editedContent.isNotBlank()) {
                            onSaveEdit(editedContent)
                            isEditing = false
                        }.padding(8.dp),
                        fontFamily = InterFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentAmberBrown,
                    )
                }
            } else {
                Text(reply.content, Modifier.padding(top = 2.dp), fontFamily = InterFamily, fontSize = 12.sp, lineHeight = 17.sp, color = DeepNavyText)
            }
        }
        if (reply.userId == currentUserId) {
            Box {
                IconButton(onClick = { menuExpanded = true }, enabled = !isDeleting && !isSaving, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Opsi balasan", tint = DarkGray)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit", fontFamily = InterFamily) },
                        onClick = { editedContent = reply.content; isEditing = true; menuExpanded = false },
                    )
                    DropdownMenuItem(
                        text = { Text(if (isDeleting) "Menghapus..." else "Hapus", fontFamily = InterFamily, color = DeleteActionColor) },
                        onClick = { menuExpanded = false; onDelete() },
                        enabled = !isDeleting,
                    )
                }
            }
        }
    }
}

@Preview(name = "Book Detail Screen", showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun BookDetailScreenPreview() {
    MarginaliaTheme {
        BookDetailContent(
            uiState = BookDetailUiState(isInReadingList = false)
        )
    }
}

@Preview(name = "Book Detail Screen (In Bookshelf)", showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun BookDetailScreenSavedPreview() {
    MarginaliaTheme {
        BookDetailContent(
            uiState = BookDetailUiState(isInReadingList = true)
        )
    }
}

@Preview(name = "Rak Buku", showBackground = true, widthDp = 390, heightDp = 420)
@Composable
private fun BookShelfModalBottomSheetPreview() {
    MarginaliaTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFEAEAEA)) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = OffWhiteSurface,
                    shadowElevation = 8.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.size(width = 32.dp, height = 4.dp),
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFE6DCD5)
                            ) {}
                        }
                        BookShelfStatusOptions(
                            selectedStatus = ReadingListStatus.READING,
                            isUpdating = false,
                            onStatusSelected = {},
                            onRemoveFromShelf = {}
                        )
                    }
                }
            }
        }
    }
}


