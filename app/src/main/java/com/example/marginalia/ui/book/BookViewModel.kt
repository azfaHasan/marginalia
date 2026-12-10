package com.example.marginalia.ui.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.repository.BookRepository
import com.example.marginalia.data.repository.ReadingListEntry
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
    val genres: List<String>,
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
    val popularBooks: List<BookItem> = emptyList(),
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
                    book.genres.any { it.contains(query, ignoreCase = true) }
            }
        }
}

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
)

object BookDummyData {
    val readingList = listOf(
        BookItem(
            id = "reading-list-1",
            title = "Lelaki dari Pelabuhan Lama",
            author = "Pramana Hadi",
            genres = listOf("Fiksi Sastra", "Sejarah"),
            excerpt = "Bab ketiga memicu 18 tanggapan soal arsip pelabuhan timur.",
            rating = 4.9,
            reviewCount = 34,
            threadCount = 18,
            pageCount = 224,
            publishYear = 2024,
            synopsis = "Kumpulan catatan perjalanan pesisir dan esai singkat tentang seorang penjaga arsip pelabuhan tua yang menelusuri surat-surat kapal dari dekade 1970-an."
        )
    )

    val popularThisWeek = listOf(
        BookItem(
            id = "popular-1",
            title = "Catatan Pinggir Kota",
            author = "Nadia Kusuma",
            genres = listOf("Esai", "Sosial"),
            excerpt = "Observasi keseharian kafe sudut jalan dan ritme warga kota.",
            rating = 4.8,
            reviewCount = 29,
            threadCount = 14,
            pageCount = 196,
            publishYear = 2023,
            synopsis = "Potret kehidupan urban yang dirangkai dari catatan kecil di meja kafe, halte bus, dan ruang publik kota."
        ),
        BookItem(
            id = "popular-2",
            title = "Senandung Hujan Pagi",
            author = "Bagus Wijaya",
            genres = listOf("Fiksi Sastra", "Puisi"),
            excerpt = "Diksi puitis tentang pulang ke desa di kaki bukit berkabut.",
            rating = 4.9,
            reviewCount = 41,
            threadCount = 22,
            pageCount = 168,
            publishYear = 2024,
            synopsis = "Antologi prosa liris dan puisi mengenai ingatan masa kecil, jalanan tanah basah, dan kepulangan yang tenang."
        ),
        BookItem(
            id = "popular-3",
            title = "Jejak Rempah & Arsip Lama",
            author = "Hendra Gunawan",
            genres = listOf("Sejarah", "Nonfiksi"),
            excerpt = "Menelusuri peta dagang abad ke-17 lewat catatan pelaut.",
            rating = 4.7,
            reviewCount = 24,
            threadCount = 11,
            pageCount = 312,
            publishYear = 2022,
            synopsis = "Telisik sejarah jalur rempah Nusantara melalui dokumen pelayaran, buku harian nakhoda, dan peta kuno."
        )
    )

    val newlyUploaded = listOf(
        BookItem(
            id = "new-1",
            title = "Surat dari Lembah Sunyi",
            author = "Raka Pratama",
            genres = listOf("Fiksi Sastra", "Epistoler"),
            excerpt = "Korespondensi rahasia dua sahabat di lereng berkabut.",
            rating = 4.7,
            reviewCount = 19,
            threadCount = 9,
            pageCount = 210,
            publishYear = 2025,
            synopsis = "Novel epistoler yang merangkai puluhan surat tak terkirim antara dua sahabat yang terpisah jarak dan waktu."
        ),
        BookItem(
            id = "new-2",
            title = "Arsitektur Kayu Nusantara",
            author = "Sinta Dewi",
            genres = listOf("Sejarah", "Desain"),
            excerpt = "Dokumentasi rumah panggung dan teknik pasak tradisional.",
            rating = 4.8,
            reviewCount = 26,
            threadCount = 13,
            pageCount = 256,
            publishYear = 2024,
            synopsis = "Kajian visual dan teknis mengenai struktur rumah adat kayu di berbagai pulau Indonesia tanpa penggunaan paku besi."
        ),
        BookItem(
            id = "new-3",
            title = "Kopi, Hujan, & Sore di Bandung",
            author = "Dimas Putra",
            genres = listOf("Esai", "Memoar"),
            excerpt = "Catatan ringan tentang kedai tua dan percakapan senja.",
            rating = 4.6,
            reviewCount = 15,
            threadCount = 7,
            pageCount = 180,
            publishYear = 2025,
            synopsis = "Kumpulan memoar pendek tentang kedai kopi klasik, aroma hujan sore, dan pertemuan tak terduga di sudut Bandung."
        )
    )

    fun createSampleUiState(): BookListUiState = BookListUiState(
        catalogBooks = (readingList + popularThisWeek + newlyUploaded).distinctBy { it.id },
        readingListBooks = readingList,
        readingListItems = listOf(
            ReadingListBook(readingList[0], ReadingListStatus.READING, isFavorite = true),
            ReadingListBook(newlyUploaded[0], ReadingListStatus.FINISHED, isFavorite = true),
            ReadingListBook(popularThisWeek[0], ReadingListStatus.READING, isFavorite = false),
            ReadingListBook(popularThisWeek[1], ReadingListStatus.WANT_TO_READ, isFavorite = false),
            ReadingListBook(newlyUploaded[1], ReadingListStatus.PAUSED, isFavorite = false),
        ),
        popularBooks = popularThisWeek,
        newlyUploadedBooks = newlyUploaded,
        isCatalogLoading = false,
        isReadingListLoading = false,
    )
}

class BookViewModel(
    private val repository: BookRepository = BookRepository(),
) : ViewModel() {
    private val deletedBookIds = mutableSetOf<String>()
    private var catalogLoadJob: Job? = null
    private var readingListLoadJob: Job? = null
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
                    _uiState.update {
                        it.copy(
                            isReadingListLoading = false,
                            readingListError = error.message ?: "Daftar baca gagal dimuat.",
                        )
                    }
                },
            )
        }
    }

    fun createBook(book: BookItem) {
        // TODO: Insert the book into the Supabase `books` table.
    }

    fun updateBook(book: BookItem) {
        // TODO: Update the book record in the Supabase `books` table.
    }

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
                            popularBooks = state.popularBooks.filterNot { it.id == bookId },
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
                    )
                },
                onFailure = { error ->
                    _detailUiState.value = BookDetailUiState(
                        error = error.message ?: "Buku gagal dimuat.",
                    )
                },
            )
        }
    }

    fun setReadingListStatus(bookId: String, status: ReadingListStatus) {
        if (!readingListUpdatesInProgress.add(bookId)) return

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
