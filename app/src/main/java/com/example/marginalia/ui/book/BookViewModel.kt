package com.example.marginalia.ui.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.model.BookGenre
import com.example.marginalia.data.repository.BookRepository
import com.example.marginalia.data.repository.BookReview
import com.example.marginalia.data.repository.BookReviewReply
import com.example.marginalia.data.repository.ReadingListEntry
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookItem(
    val id: String,
    val title: String,
    val author: String,
    val genres: List<BookGenre>,
    val excerpt: String,
    val rating: Double?,
    val reviewCount: Int?,
    val threadCount: Int?,
    val pageCount: Int = 0,
    val publishYear: Int = 0,
    val synopsis: String = "",
    val coverUrl: String? = null,
    val createdAt: String? = null
)

data class BookListUiState(
    val searchQuery: String = "",
    val catalogBooks: List<BookItem> = emptyList(),
    val readingListBooks: List<BookItem> = emptyList(),
    val readingListItems: List<ReadingListBook> = emptyList(),
    val newlyUploadedBooks: List<BookItem> = emptyList(),
    val isCatalogLoading: Boolean = true,
    val isReadingListLoading: Boolean = true,
    val catalogError: String? = null,
    val readingListError: String? = null,
) {
    val searchResults: List<BookItem>
        get() {
            val query = searchQuery.trim()
            if (query.isEmpty()) return emptyList()
            return catalogBooks.filter { book ->
                book.title.contains(query, ignoreCase = true) ||
                    book.author.contains(query, ignoreCase = true) ||
                    book.genres.any { it.label.contains(query, ignoreCase = true) }
            }
        }
}

internal fun BookListUiState.withoutReadingList(isLoading: Boolean = false) = copy(
    readingListBooks = emptyList(),
    readingListItems = emptyList(),
    isReadingListLoading = isLoading,
    readingListError = null,
)

data class ReadingListBook(
    val book: BookItem,
    val status: ReadingListStatus?,
    val isFavorite: Boolean,
    val isUpdatingFavorite: Boolean = false,
    val favoriteError: String? = null,
)

enum class ReadingListStatus(
    val label: String,
    val subtitle: String,
    val databaseValue: String,
) {
    WANT_TO_READ("Ingin Dibaca", "Daftar Tunggu", "plan_to_read"),
    READING("Sedang Dibaca", "Dalam Bacaan", "reading"),
    FINISHED("Tamat", "Selesai Dibaca", "completed"),
    PAUSED("Dijeda", "Berhenti Baca", "dropped");

    companion object {
        fun fromDatabase(value: String): ReadingListStatus? =
            when (value.trim().lowercase().filter { it.isLetter() }) {
                "reading", "currentlyreading", "sedangdibaca" -> READING
                "plantoread", "wanttoread", "wishlist", "ingindibaca" -> WANT_TO_READ
                "finished", "completed", "complete", "tamat", "sudahdibaca" -> FINISHED
                "dropped", "paused", "onhold", "dijeda" -> PAUSED
                else -> null
            }
    }
}

data class BookDetailUiState(
    val book: BookItem? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isInReadingList: Boolean = false,
    val readingListStatus: ReadingListStatus? = null,
    val isUpdatingReadingListStatus: Boolean = false,
    val readingListStatusError: String? = null,
    val isFavorite: Boolean = false,
    val isUpdatingFavorite: Boolean = false,
    val favoriteError: String? = null,
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
    val isDeleted: Boolean = false,
    val reviews: List<BookReview> = emptyList(),
    val currentUserId: String? = null,
    val isSavingReview: Boolean = false,
    val reviewError: String? = null,
    val editingReviewId: String? = null,
    val reviewReplies: List<BookReviewReply> = emptyList(),
    val isSavingReply: Boolean = false,
    val replyError: String? = null,
    val deletingReplyId: String? = null,
)

internal fun BookDetailUiState.withoutReadingList() = copy(
    isInReadingList = false,
    readingListStatus = null,
    isUpdatingReadingListStatus = false,
    readingListStatusError = null,
    isFavorite = false,
    isUpdatingFavorite = false,
    favoriteError = null,
)

class BookViewModel(
    private val repository: BookRepository = BookRepository(),
) : ViewModel() {
    private val deletedBookIds = mutableSetOf<String>()
    private var catalogLoadJob: Job? = null
    private var readingListLoadJob: Job? = null
    private var sessionUserId: String? = repository.currentUserId()
    private var readingListRequestGeneration = 0L
    private var readingListBookIds: Set<String> = emptySet()
    private var readingListEntries: List<ReadingListEntry> = emptyList()
    private val favoriteUpdatesInProgress = mutableSetOf<String>()
    private val readingListUpdatesInProgress = mutableSetOf<String>()

    private val _uiState = MutableStateFlow(BookListUiState())
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    private val _detailUiState = MutableStateFlow(BookDetailUiState())
    val detailUiState: StateFlow<BookDetailUiState> = _detailUiState.asStateFlow()

    init {
        loadBooks()
        viewModelScope.launch {
            repository.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Authenticated -> {
                        val userId = repository.currentUserId()
                        if (userId != sessionUserId) {
                            sessionUserId = userId
                            clearReadingList(isLoading = userId != null)
                            if (userId != null) loadBooks()
                        }
                    }
                    is SessionStatus.NotAuthenticated -> {
                        sessionUserId = null
                        clearReadingList()
                    }
                    else -> Unit
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
    }

    fun loadBooks() {
        catalogLoadJob?.cancel()
        readingListLoadJob?.cancel()
        val requestGeneration = ++readingListRequestGeneration
        val requestUserId = repository.currentUserId()
        readingListBookIds = emptySet()
        readingListEntries = emptyList()
        _uiState.update {
            it.copy(
                isCatalogLoading = true,
                isReadingListLoading = true,
                catalogError = null,
                readingListError = null,
            )
        }
        catalogLoadJob = viewModelScope.launch {
            repository.getBooks().fold(
                onSuccess = { books ->
                    val catalog = books
                        .filterNot { it.id in deletedBookIds }
                        .sortedByDescending { it.createdAt.orEmpty() }
                    _uiState.update { state ->
                        state.copy(
                            catalogBooks = catalog,
                            readingListBooks = catalog.filter { it.id in readingListBookIds },
                            readingListItems = mapReadingListItems(catalog, readingListEntries),
                            newlyUploadedBooks = catalog,
                            isCatalogLoading = false,
                            catalogError = null,
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isCatalogLoading = false,
                            catalogError = error.message ?: "Katalog buku gagal dimuat.",
                        )
                    }
                },
            )
        }

        readingListLoadJob = viewModelScope.launch {
            repository.getReadingListEntries().fold(
                onSuccess = { entries ->
                    if (!isCurrentReadingListRequest(requestGeneration, requestUserId)) return@fold
                    readingListEntries = entries
                    readingListBookIds = entries.map { it.bookId }.toSet()
                    _uiState.update { state ->
                        state.copy(
                            readingListBooks = state.catalogBooks.filter { it.id in readingListBookIds },
                            readingListItems = mapReadingListItems(state.catalogBooks, entries),
                            isReadingListLoading = false,
                            readingListError = null,
                        )
                    }
                    _detailUiState.update { detail ->
                        val bookId = detail.book?.id ?: return@update detail
                        val entry = entries.firstOrNull { it.bookId == bookId }
                        detail.copy(
                            isInReadingList = entry != null,
                            readingListStatus = entry?.status?.let(ReadingListStatus::fromDatabase),
                            isFavorite = entry?.isFavorite == true,
                        )
                    }
                },
                onFailure = { error ->
                    if (!isCurrentReadingListRequest(requestGeneration, requestUserId)) return@fold
                    _uiState.update {
                        it.copy(
                            isReadingListLoading = false,
                            readingListError = error.message ?: "Daftar baca gagal dimuat."
                        )
                    }
                },
            )
        }
    }

    private fun clearReadingList(isLoading: Boolean = false) {
        readingListRequestGeneration++
        readingListLoadJob?.cancel()
        readingListBookIds = emptySet()
        readingListEntries = emptyList()
        favoriteUpdatesInProgress.clear()
        readingListUpdatesInProgress.clear()
        _uiState.update { it.withoutReadingList(isLoading) }
        _detailUiState.update { it.withoutReadingList() }
    }

    private fun isCurrentReadingListRequest(generation: Long, userId: String?): Boolean =
        generation == readingListRequestGeneration && userId == repository.currentUserId()

    fun deleteBook(bookId: String) {
        if (_detailUiState.value.isDeleting) return

        _detailUiState.update { it.copy(isDeleting = true, deleteError = null, isDeleted = false) }
        viewModelScope.launch {
            repository.deleteBook(bookId).fold(
                onSuccess = {
                    deletedBookIds.add(bookId)
                    readingListBookIds = readingListBookIds - bookId
                    _uiState.update { state ->
                        state.copy(
                            catalogBooks = state.catalogBooks.filterNot { it.id == bookId },
                            readingListBooks = state.readingListBooks.filterNot { it.id == bookId },
                            newlyUploadedBooks = state.newlyUploadedBooks.filterNot { it.id == bookId },
                        )
                    }
                    readingListEntries = readingListEntries.filterNot { it.bookId == bookId }
                    _detailUiState.update {
                        it.copy(
                            book = null,
                            isInReadingList = false,
                            readingListStatus = null,
                            isUpdatingReadingListStatus = false,
                            readingListStatusError = null,
                            isFavorite = false,
                            isUpdatingFavorite = false,
                            favoriteError = null,
                            isDeleting = false,
                            deleteError = null,
                            isDeleted = true,
                        )
                    }
                },
                onFailure = { error ->
                    _detailUiState.update {
                        it.copy(
                            isDeleting = false,
                            deleteError = error.message ?: "Buku gagal dihapus.",
                        )
                    }
                },
            )
        }
    }

    fun selectBook(bookId: String) {
        _detailUiState.value = BookDetailUiState(isLoading = true)
        viewModelScope.launch {
            repository.getBookById(bookId).fold(
                onSuccess = { book ->
                    _detailUiState.value = BookDetailUiState(
                        book = book?.takeUnless { it.id in deletedBookIds },
                        error = if (book == null) "Buku tidak ditemukan." else null,
                        isInReadingList = bookId in readingListBookIds,
                        readingListStatus = readingListEntries.firstOrNull { it.bookId == bookId }
                            ?.status?.let(ReadingListStatus::fromDatabase),
                        isFavorite = readingListEntries.firstOrNull { it.bookId == bookId }?.isFavorite == true,
                        currentUserId = repository.currentUserId(),
                    )
                    if (book != null) loadBookReviews(bookId)
                },
                onFailure = { error ->
                    _detailUiState.value = BookDetailUiState(
                        error = error.message ?: "Buku gagal dimuat.",
                    )
                },
            )
        }
    }

    fun loadBookReviews(bookId: String) {
        viewModelScope.launch {
            repository.getBookReviews(bookId).fold(
                onSuccess = { reviews ->
                    _detailUiState.update { if (it.book?.id == bookId) it.copy(reviews = reviews, reviewError = null) else it }
                    repository.getReviewReplies(reviews.map { it.id }).fold(
                        onSuccess = { replies -> _detailUiState.update { if (it.book?.id == bookId) it.copy(reviewReplies = replies, replyError = null) else it } },
                        onFailure = { error -> _detailUiState.update { if (it.book?.id == bookId) it.copy(replyError = error.message ?: "Balasan gagal dimuat.") else it } },
                    )
                },
                onFailure = { error -> _detailUiState.update { if (it.book?.id == bookId) it.copy(reviewError = error.message ?: "Ulasan gagal dimuat.") else it } },
            )
        }
    }

    fun editReview(review: BookReview) {
        _detailUiState.update { it.copy(editingReviewId = review.id, reviewError = null) }
    }

    fun cancelReviewEdit() { _detailUiState.update { it.copy(editingReviewId = null, reviewError = null) } }

    fun saveReview(rating: Int, content: String) {
        val bookId = _detailUiState.value.book?.id ?: return
        if (_detailUiState.value.isSavingReview) return
        _detailUiState.update { it.copy(isSavingReview = true, reviewError = null) }
        viewModelScope.launch {
            repository.saveBookReview(bookId, rating, content, _detailUiState.value.editingReviewId).fold(
                onSuccess = {
                    _detailUiState.update { it.copy(isSavingReview = false, editingReviewId = null) }
                    loadBookReviews(bookId)
                    refreshBookReviewStats(bookId)
                },
                onFailure = { error -> _detailUiState.update { it.copy(isSavingReview = false, reviewError = error.message ?: "Ulasan gagal disimpan.") } },
            )
        }
    }

    fun deleteReview(reviewId: String) {
        val bookId = _detailUiState.value.book?.id ?: return
        viewModelScope.launch {
            repository.deleteBookReview(reviewId).fold(
                onSuccess = { loadBookReviews(bookId); refreshBookReviewStats(bookId) },
                onFailure = { error -> _detailUiState.update { it.copy(reviewError = error.message ?: "Ulasan gagal dihapus.") } },
            )
        }
    }

    fun addReviewReply(reviewId: String, content: String) {
        if (_detailUiState.value.isSavingReply) return
        _detailUiState.update { it.copy(isSavingReply = true, replyError = null) }
        viewModelScope.launch {
            repository.addReviewReply(reviewId, content).fold(
                onSuccess = {
                    _detailUiState.update { it.copy(isSavingReply = false) }
                    _detailUiState.value.book?.id?.let(::loadBookReviews)
                },
                onFailure = { error -> _detailUiState.update { it.copy(isSavingReply = false, replyError = error.message ?: "Balasan gagal dikirim.") } },
            )
        }
    }

    fun deleteReviewReply(replyId: String) {
        if (_detailUiState.value.deletingReplyId != null) return
        _detailUiState.update { it.copy(deletingReplyId = replyId, replyError = null) }
        viewModelScope.launch {
            repository.deleteReviewReply(replyId).fold(
                onSuccess = {
                    _detailUiState.update { state ->
                        state.copy(
                            deletingReplyId = null,
                            reviewReplies = state.reviewReplies.filterNot { it.id == replyId },
                        )
                    }
                },
                onFailure = { error ->
                    _detailUiState.update {
                        it.copy(deletingReplyId = null, replyError = error.message ?: "Balasan gagal dihapus.")
                    }
                },
            )
        }
    }

    fun updateReviewReply(replyId: String, content: String) {
        if (_detailUiState.value.isSavingReply) return
        _detailUiState.update { it.copy(isSavingReply = true, replyError = null) }
        viewModelScope.launch {
            repository.updateReviewReply(replyId, content).fold(
                onSuccess = {
                    _detailUiState.update { state ->
                        state.copy(
                            isSavingReply = false,
                            reviewReplies = state.reviewReplies.map { reply ->
                                if (reply.id == replyId) reply.copy(content = content.trim()) else reply
                            },
                        )
                    }
                },
                onFailure = { error ->
                    _detailUiState.update { it.copy(isSavingReply = false, replyError = error.message ?: "Balasan gagal diperbarui.") }
                },
            )
        }
    }

    private fun refreshBookReviewStats(bookId: String) {
        viewModelScope.launch {
            repository.getBookById(bookId).getOrNull()?.let { refreshed ->
                _uiState.update { state ->
                    fun update(items: List<BookItem>) = items.map { if (it.id == bookId) refreshed else it }
                    state.copy(
                        catalogBooks = update(state.catalogBooks),
                        readingListBooks = update(state.readingListBooks),
                        newlyUploadedBooks = update(state.newlyUploadedBooks),
                        readingListItems = state.readingListItems.map { item ->
                            if (item.book.id == bookId) item.copy(book = refreshed) else item
                        },
                    )
                }
                _detailUiState.update { state -> if (state.book?.id == bookId) state.copy(book = refreshed) else state }
            }
        }
    }

    fun setReadingListStatus(bookId: String, status: ReadingListStatus) {
        if (!readingListUpdatesInProgress.add(bookId)) return
        val requestGeneration = readingListRequestGeneration
        val requestUserId = repository.currentUserId()

        _detailUiState.update {
            if (it.book?.id == bookId) {
                it.copy(isUpdatingReadingListStatus = true, readingListStatusError = null)
            } else {
                it
            }
        }
        viewModelScope.launch {
            repository.setReadingListStatus(bookId, status).fold(
                onSuccess = {
                    if (!isCurrentReadingListRequest(requestGeneration, requestUserId)) return@fold
                    readingListUpdatesInProgress.remove(bookId)
                    val existingEntry = readingListEntries.firstOrNull { it.bookId == bookId }
                    readingListEntries = if (existingEntry == null) {
                        readingListEntries + ReadingListEntry(
                            bookId = bookId,
                            status = status.databaseValue,
                            isFavorite = false,
                            updatedAt = "",
                        )
                    } else {
                        readingListEntries.map { entry ->
                            if (entry.bookId == bookId) entry.copy(status = status.databaseValue) else entry
                        }
                    }
                    readingListBookIds = readingListBookIds + bookId
                    refreshReadingListUi()
                    _detailUiState.update {
                        if (it.book?.id == bookId) {
                            it.copy(
                                isInReadingList = true,
                                readingListStatus = status,
                                isFavorite = existingEntry?.isFavorite ?: false,
                                isUpdatingReadingListStatus = false,
                                readingListStatusError = null,
                            )
                        } else {
                            it
                        }
                    }
                },
                onFailure = { error ->
                    if (!isCurrentReadingListRequest(requestGeneration, requestUserId)) return@fold
                    readingListUpdatesInProgress.remove(bookId)
                    _detailUiState.update {
                        if (it.book?.id == bookId) {
                            it.copy(
                                isUpdatingReadingListStatus = false,
                                readingListStatusError = error.message ?: "Status rak gagal diperbarui.",
                            )
                        } else {
                            it
                        }
                    }
                },
            )
        }
    }

    fun removeBookFromReadingList(bookId: String) {
        if (bookId !in readingListBookIds || !readingListUpdatesInProgress.add(bookId)) return
        val requestGeneration = readingListRequestGeneration
        val requestUserId = repository.currentUserId()

        _detailUiState.update {
            if (it.book?.id == bookId) {
                it.copy(isUpdatingReadingListStatus = true, readingListStatusError = null)
            } else {
                it
            }
        }
        viewModelScope.launch {
            repository.removeFromReadingList(bookId).fold(
                onSuccess = {
                    if (!isCurrentReadingListRequest(requestGeneration, requestUserId)) return@fold
                    readingListUpdatesInProgress.remove(bookId)
                    readingListEntries = readingListEntries.filterNot { it.bookId == bookId }
                    readingListBookIds = readingListBookIds - bookId
                    refreshReadingListUi()
                    _detailUiState.update {
                        if (it.book?.id == bookId) {
                            it.copy(
                                isInReadingList = false,
                                readingListStatus = null,
                                isFavorite = false,
                                isUpdatingReadingListStatus = false,
                                readingListStatusError = null,
                            )
                        } else {
                            it
                        }
                    }
                },
                onFailure = { error ->
                    if (!isCurrentReadingListRequest(requestGeneration, requestUserId)) return@fold
                    readingListUpdatesInProgress.remove(bookId)
                    _detailUiState.update {
                        if (it.book?.id == bookId) {
                            it.copy(
                                isUpdatingReadingListStatus = false,
                                readingListStatusError = error.message ?: "Buku gagal dikeluarkan dari rak.",
                            )
                        } else {
                            it
                        }
                    }
                },
            )
        }
    }

    fun toggleFavorite(bookId: String) {
        val entry = readingListEntries.firstOrNull { it.bookId == bookId } ?: return
        if (!favoriteUpdatesInProgress.add(bookId)) return
        val requestGeneration = readingListRequestGeneration
        val requestUserId = repository.currentUserId()

        val isFavorite = !entry.isFavorite
        _uiState.update { state ->
            state.copy(
                readingListItems = state.readingListItems.map { item ->
                    if (item.book.id == bookId) {
                        item.copy(isUpdatingFavorite = true, favoriteError = null)
                    } else {
                        item
                    }
                }
            )
        }
        _detailUiState.update {
            if (it.book?.id == bookId) it.copy(isUpdatingFavorite = true, favoriteError = null) else it
        }
        viewModelScope.launch {
            repository.setReadingListFavorite(bookId, isFavorite).fold(
                onSuccess = {
                    if (!isCurrentReadingListRequest(requestGeneration, requestUserId)) return@fold
                    favoriteUpdatesInProgress.remove(bookId)
                    readingListEntries = readingListEntries.map { entry ->
                        if (entry.bookId == bookId) entry.copy(isFavorite = isFavorite) else entry
                    }
                    _uiState.update { state ->
                        state.copy(
                            readingListItems = state.readingListItems.map { item ->
                                if (item.book.id == bookId) {
                                    item.copy(
                                        isFavorite = isFavorite,
                                        isUpdatingFavorite = false,
                                        favoriteError = null,
                                    )
                                } else {
                                    item
                                }
                            }
                        )
                    }
                    _detailUiState.update {
                        if (it.book?.id == bookId) {
                            it.copy(
                                isFavorite = isFavorite,
                                isUpdatingFavorite = false,
                                favoriteError = null,
                            )
                        } else {
                            it
                        }
                    }
                },
                onFailure = { error ->
                    if (!isCurrentReadingListRequest(requestGeneration, requestUserId)) return@fold
                    favoriteUpdatesInProgress.remove(bookId)
                    val message = error.message ?: "Favorit gagal diperbarui."
                    _uiState.update { state ->
                        state.copy(
                            readingListItems = state.readingListItems.map { item ->
                                if (item.book.id == bookId) {
                                    item.copy(isUpdatingFavorite = false, favoriteError = message)
                                } else {
                                    item
                                }
                            }
                        )
                    }
                    _detailUiState.update {
                        if (it.book?.id == bookId) {
                            it.copy(isUpdatingFavorite = false, favoriteError = message)
                        } else {
                            it
                        }
                    }
                },
            )
        }
    }

    private fun mapReadingListItems(
        catalog: List<BookItem>,
        entries: List<ReadingListEntry>,
    ): List<ReadingListBook> {
        val booksById = catalog.associateBy { it.id }
        return entries.mapNotNull { entry ->
            booksById[entry.bookId]?.let { book ->
                ReadingListBook(
                    book = book,
                    status = ReadingListStatus.fromDatabase(entry.status),
                    isFavorite = entry.isFavorite,
                )
            }
        }
    }

    private fun refreshReadingListUi() {
        _uiState.update { state ->
            state.copy(
                readingListBooks = state.catalogBooks.filter { it.id in readingListBookIds },
                readingListItems = mapReadingListItems(state.catalogBooks, readingListEntries),
            )
        }
    }
}
