package com.example.marginalia.ui.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

 data class BookFormUiState(
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

class BookFormViewModel(
    private val repository: BookRepository = BookRepository(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookFormUiState())
    val uiState: StateFlow<BookFormUiState> = _uiState.asStateFlow()

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun saveBook(
        bookId: String?,
        title: String,
        author: String,
        synopsis: String,
        coverUrl: String,
        genresInput: String,
        publishedYearInput: String,
        pageCountInput: String,
        coverImage: ByteArray?,
        coverExtension: String?,
        onSaved: () -> Unit
    ) {
        val cleanTitle = title.trim()
        val cleanAuthor = author.trim()
        if (cleanTitle.isEmpty() || cleanAuthor.isEmpty()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Judul dan penulis wajib diisi.")
            return
        }
        val publishedYear = publishedYearInput.trim().takeIf(String::isNotEmpty)?.toIntOrNull()
        if (publishedYearInput.isNotBlank() && (publishedYear == null || publishedYear !in 1..9999)) {
            _uiState.value = _uiState.value.copy(errorMessage = "Tahun terbit harus berupa angka yang valid.")
            return
        }
        val pageCount = pageCountInput.trim().takeIf(String::isNotEmpty)?.toIntOrNull()
        if (pageCountInput.isNotBlank() && (pageCount == null || pageCount <= 0)) {
            _uiState.value = _uiState.value.copy(errorMessage = "Jumlah halaman harus lebih dari 0.")
            return
        }

        val genres = genresInput.split(',').map(String::trim).filter(String::isNotEmpty).distinct()
        viewModelScope.launch {
            _uiState.value = BookFormUiState(isSaving = true)
            repository.saveBook(
                bookId = bookId,
                title = cleanTitle,
                author = cleanAuthor,
                synopsis = synopsis,
                coverUrl = coverUrl,
                genres = genres,
                publishedYear = publishedYear,
                pageCount = pageCount,
                coverImage = coverImage,
                coverExtension = coverExtension
            ).fold(
                onSuccess = {
                    _uiState.value = BookFormUiState()
                    onSaved()
                },
                onFailure = { error ->
                    _uiState.value = BookFormUiState(
                        errorMessage = error.message ?: "Buku gagal disimpan."
                    )
                }
            )
        }
    }
}
