package com.example.marginalia.ui.book

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
        genresInput: String,
        publishedYearInput: String,
        pageCountInput: String,
        coverUri: Uri?,
        context: Context,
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
        if (bookId == null && coverUri == null) {
            _uiState.value = _uiState.value.copy(errorMessage = "Cover buku wajib dipilih.")
            return
        }
        if (_uiState.value.isSaving) return

        val genres = genresInput.split(',').map(String::trim).filter(String::isNotEmpty).distinct()
        viewModelScope.launch {
            _uiState.value = BookFormUiState(isSaving = true)
            try {
                val cover = coverUri?.let { uri ->
                    withContext(Dispatchers.IO) {
                        val mimeType = resolveCoverMimeType(context, uri)
                            ?: error("File cover harus berupa gambar dengan format yang didukung.")
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                            ?: error("File cover tidak dapat dibaca.")
                        check(bytes.isNotEmpty()) { "File cover kosong." }
                        bytes to mimeType
                    }
                }

                repository.saveBook(
                    bookId = bookId,
                    title = cleanTitle,
                    author = cleanAuthor,
                    synopsis = synopsis,
                    genres = genres,
                    publishedYear = publishedYear,
                    pageCount = pageCount,
                    coverBytes = cover?.first,
                    coverContentType = cover?.second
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
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                _uiState.value = BookFormUiState(
                    errorMessage = error.message ?: "Cover buku gagal diproses."
                )
            }
        }
    }

    private fun resolveCoverMimeType(context: Context, uri: Uri): String? {
        val mimeType = context.contentResolver.getType(uri)?.lowercase()
        if (mimeType?.startsWith("image/") == true && !mimeType.endsWith("/*")) {
            return mimeType
        }

        val extension = context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                    .substringAfterLast('.', "")
                    .lowercase()
            } else {
                null
            }
        }
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?.takeIf { it.startsWith("image/") }
    }
}
