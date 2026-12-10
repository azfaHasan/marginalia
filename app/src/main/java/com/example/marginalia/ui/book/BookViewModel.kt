package com.example.marginalia.ui.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookItem(
    val id: String,
    val title: String,
    val author: String,
    val genres: List<String>,
    val excerpt: String,
    val rating: Double,
    val reviewCount: Int,
    val threadCount: Int,
    val pageCount: Int = 0,
    val publishYear: Int = 0,
    val synopsis: String = "",
    val coverUrl: String? = null
)

data class BookListUiState(
    val searchQuery: String = "",
    val readingListBooks: List<BookItem> = emptyList(),
    val popularBooks: List<BookItem> = emptyList(),
    val newlyUploadedBooks: List<BookItem> = emptyList()
) {
    val searchResults: List<BookItem>
        get() {
            val query = searchQuery.trim()
            if (query.isEmpty()) return emptyList()
            val allBooks = (readingListBooks + popularBooks + newlyUploadedBooks).distinctBy { it.id }
            return allBooks.filter { book ->
                book.title.contains(query, ignoreCase = true) ||
                    book.author.contains(query, ignoreCase = true) ||
                    book.genres.any { it.contains(query, ignoreCase = true) }
            }
        }
}

data class BookDetailUiState(
    val book: BookItem? = null,
    val isInReadingList: Boolean = false,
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
        readingListBooks = readingList,
        popularBooks = popularThisWeek,
        newlyUploadedBooks = newlyUploaded
    )
}

class BookViewModel(
    private val repository: BookRepository = BookRepository(),
) : ViewModel() {
    private val deletedBookIds = mutableSetOf<String>()
    private val allBooksCatalog: List<BookItem> =
        (BookDummyData.readingList + BookDummyData.popularThisWeek + BookDummyData.newlyUploaded)
            .distinctBy { it.id }

    private val _uiState = MutableStateFlow(BookDummyData.createSampleUiState())
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    private val _detailUiState = MutableStateFlow(
        BookDetailUiState(
            book = BookDummyData.readingList.firstOrNull(),
            isInReadingList = BookDummyData.readingList.isNotEmpty()
        )
    )
    val detailUiState: StateFlow<BookDetailUiState> = _detailUiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
    }

    fun loadBooks() {
        // TODO: Fetch book records from the Supabase `books` table and publish them to uiState.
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
                    _uiState.update { state ->
                        state.copy(
                            readingListBooks = state.readingListBooks.filterNot { it.id == bookId },
                            popularBooks = state.popularBooks.filterNot { it.id == bookId },
                            newlyUploadedBooks = state.newlyUploadedBooks.filterNot { it.id == bookId },
                        )
                    }
                    _detailUiState.update {
                        it.copy(
                            book = null,
                            isInReadingList = false,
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
        val allBooks = (
            _uiState.value.readingListBooks +
                _uiState.value.popularBooks +
                _uiState.value.newlyUploadedBooks +
                allBooksCatalog
            ).distinctBy { it.id }
            .filterNot { it.id in deletedBookIds }
        val selectedBook = allBooks.find { it.id == bookId }
        val inReadingList = _uiState.value.readingListBooks.any { it.id == bookId }
        _detailUiState.value = BookDetailUiState(
            book = selectedBook,
            isInReadingList = inReadingList
        )
    }

    fun toggleReadingList(bookId: String) {
        val targetBook = (
            _uiState.value.readingListBooks +
                _uiState.value.popularBooks +
                _uiState.value.newlyUploadedBooks +
                allBooksCatalog
            ).find { it.id == bookId } ?: return

        _uiState.update { state ->
            val exists = state.readingListBooks.any { it.id == bookId }
            val updatedReadingList = if (exists) {
                state.readingListBooks.filterNot { it.id == bookId }
            } else {
                listOf(targetBook) + state.readingListBooks
            }
            state.copy(readingListBooks = updatedReadingList)
        }

        if (_detailUiState.value.book?.id == bookId) {
            val isNowInReadingList = _uiState.value.readingListBooks.any { it.id == bookId }
            _detailUiState.update { it.copy(isInReadingList = isNowInReadingList) }
        }
    }
}
