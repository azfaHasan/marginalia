package com.example.marginalia.ui.book

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BookItem(
    val id: String,
    val title: String,
    val author: String,
    val genres: List<String>,
    val excerpt: String,
    val rating: Double,
    val reviewCount: Int,
    val threadCount: Int,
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
            threadCount = 18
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
            threadCount = 14
        ),
        BookItem(
            id = "popular-2",
            title = "Senandung Hujan Pagi",
            author = "Bagus Wijaya",
            genres = listOf("Fiksi Sastra", "Puisi"),
            excerpt = "Diksi puitis tentang pulang ke desa di kaki bukit berkabut.",
            rating = 4.9,
            reviewCount = 41,
            threadCount = 22
        ),
        BookItem(
            id = "popular-3",
            title = "Jejak Rempah & Arsip Lama",
            author = "Hendra Gunawan",
            genres = listOf("Sejarah", "Nonfiksi"),
            excerpt = "Menelusuri peta dagang abad ke-17 lewat catatan pelaut.",
            rating = 4.7,
            reviewCount = 24,
            threadCount = 11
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
            threadCount = 9
        ),
        BookItem(
            id = "new-2",
            title = "Arsitektur Kayu Nusantara",
            author = "Sinta Dewi",
            genres = listOf("Sejarah", "Desain"),
            excerpt = "Dokumentasi rumah panggung dan teknik pasak tradisional.",
            rating = 4.8,
            reviewCount = 26,
            threadCount = 13
        ),
        BookItem(
            id = "new-3",
            title = "Kopi, Hujan, & Sore di Bandung",
            author = "Dimas Putra",
            genres = listOf("Esai", "Memoar"),
            excerpt = "Catatan ringan tentang kedai tua dan percakapan senja.",
            rating = 4.6,
            reviewCount = 15,
            threadCount = 7
        )
    )

    fun createSampleUiState(): BookListUiState = BookListUiState(
        readingListBooks = readingList,
        popularBooks = popularThisWeek,
        newlyUploadedBooks = newlyUploaded
    )
}

class BookViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(BookDummyData.createSampleUiState())
    val uiState: StateFlow<BookListUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
    }
}
