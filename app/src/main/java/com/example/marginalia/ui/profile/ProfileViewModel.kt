package com.example.marginalia.ui.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.model.CatalogBookOption
import com.example.marginalia.data.model.Profile
import com.example.marginalia.data.model.ProfileBookItem
import com.example.marginalia.data.model.ProfileReadingStats
import com.example.marginalia.data.model.ProfileReviewItem
import com.example.marginalia.data.model.ProfileShowcaseData
import com.example.marginalia.data.model.ProfileThreadItem
import com.example.marginalia.data.repository.ProfileRepository
import com.example.marginalia.ui.book.ReadingListStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProfileActivityTab(val label: String) {
    SHELF("Rak Buku"),
    REVIEWS("Ulasan"),
    THREADS("Thread")
}

data class ProfileUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val isOwnProfile: Boolean = true,
    val selectedActivityTab: ProfileActivityTab = ProfileActivityTab.SHELF,
    val showcase: ProfileShowcaseData? = null
)

data class EditProfileUiState(
    val displayName: String = "",
    val username: String = "",
    val bio: String = "",
    val favoriteQuote: String = "",
    val currentAvatarUrl: String? = null,
    val pendingAvatarUri: Uri? = null,
    val selectedFavorites: List<CatalogBookOption> = emptyList(),
    val draftFavorites: List<CatalogBookOption> = emptyList(),
    val catalogBooks: List<CatalogBookOption> = emptyList(),
    val isCatalogLoading: Boolean = false,
    val catalogError: String? = null,
    val pickerSearchQuery: String = "",
    val pickerMessage: String? = null,
    val displayNameError: String? = null,
    val usernameError: String? = null,
    val formError: String? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false
) {
    val filteredCatalogBooks: List<CatalogBookOption>
        get() {
            val query = pickerSearchQuery.trim()
            if (query.isEmpty()) return catalogBooks
            return catalogBooks.filter { book ->
                book.title.contains(query, ignoreCase = true) ||
                    book.author.contains(query, ignoreCase = true)
            }
        }
}

class ProfileViewModel(
    private val repository: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private var activeTargetUserId: String? = null

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _editState = MutableStateFlow(EditProfileUiState())
    val editState: StateFlow<EditProfileUiState> = _editState.asStateFlow()

    fun loadProfile(targetUserId: String? = null, forceRefresh: Boolean = false) {
        val currentUserId = repository.getCurrentUserId()
        val isOwn = targetUserId == null || targetUserId == currentUserId
        activeTargetUserId = targetUserId

        val hasData = _uiState.value.showcase != null && !forceRefresh
        _uiState.update {
            it.copy(
                isLoading = !hasData,
                isRefreshing = hasData,
                errorMessage = null,
                isOwnProfile = isOwn
            )
        }

        viewModelScope.launch {
            repository.getProfileShowcase(targetUserId).fold(
                onSuccess = { data ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                            isOwnProfile = isOwn,
                            showcase = data
                        )
                    }
                },
                onFailure = { error ->
                    val cleanMessage = formatUserFriendlyProfileError(
                        rawMessage = error.message,
                        fallback = "Gagal memuat profil."
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = cleanMessage
                        )
                    }
                }
            )
        }
    }

    fun selectActivityTab(tab: ProfileActivityTab) {
        _uiState.update { it.copy(selectedActivityTab = tab) }
    }

    fun startEditing() {
        val showcase = _uiState.value.showcase ?: return
        val profile = showcase.profile
        val favorites = showcase.favoriteBooks.map {
            CatalogBookOption(
                id = it.bookId,
                title = it.title,
                author = it.author,
                coverUrl = it.coverUrl
            )
        }
        _editState.value = EditProfileUiState(
            displayName = profile.displayName.orEmpty(),
            username = profile.username,
            bio = profile.bio.orEmpty(),
            favoriteQuote = profile.favoriteQuote.orEmpty(),
            currentAvatarUrl = profile.avatarUrl,
            pendingAvatarUri = null,
            selectedFavorites = favorites,
            draftFavorites = favorites,
            catalogBooks = _editState.value.catalogBooks
        )
        loadCatalogBooks()
    }

    fun loadCatalogBooks() {
        if (_editState.value.isCatalogLoading) return
        _editState.update { it.copy(isCatalogLoading = true, catalogError = null) }
        viewModelScope.launch {
            repository.getAllCatalogBooks().fold(
                onSuccess = { books ->
                    _editState.update {
                        it.copy(
                            catalogBooks = books,
                            isCatalogLoading = false,
                            catalogError = null
                        )
                    }
                },
                onFailure = { error ->
                    _editState.update {
                        it.copy(
                            isCatalogLoading = false,
                            catalogError = error.message ?: "Gagal memuat katalog buku."
                        )
                    }
                }
            )
        }
    }

    fun onDisplayNameChange(value: String) {
        _editState.update {
            it.copy(
                displayName = value,
                displayNameError = null,
                formError = null
            )
        }
    }

    fun onUsernameChange(value: String) {
        val normalized = value.removePrefix("@").lowercase()
        _editState.update {
            it.copy(
                username = normalized,
                usernameError = null,
                formError = null
            )
        }
    }

    fun onBioChange(value: String) {
        _editState.update {
            it.copy(
                bio = value.take(BIO_MAX_LENGTH),
                formError = null
            )
        }
    }

    fun onFavoriteQuoteChange(value: String) {
        _editState.update {
            it.copy(
                favoriteQuote = value.take(QUOTE_MAX_LENGTH),
                formError = null
            )
        }
    }

    fun onAvatarSelected(uri: Uri?) {
        if (uri == null) return
        _editState.update { it.copy(pendingAvatarUri = uri, formError = null) }
    }

    fun removeFavorite(bookId: String) {
        _editState.update { state ->
            state.copy(
                selectedFavorites = state.selectedFavorites.filterNot { it.id == bookId },
                formError = null
            )
        }
    }

    fun openFavoritePicker() {
        _editState.update { state ->
            state.copy(
                draftFavorites = state.selectedFavorites,
                pickerSearchQuery = "",
                pickerMessage = null
            )
        }
        if (_editState.value.catalogBooks.isEmpty()) {
            loadCatalogBooks()
        }
    }

    fun onPickerSearchQueryChange(query: String) {
        _editState.update { it.copy(pickerSearchQuery = query, pickerMessage = null) }
    }

    fun toggleDraftFavorite(book: CatalogBookOption) {
        _editState.update { state ->
            val exists = state.draftFavorites.any { it.id == book.id }
            if (exists) {
                state.copy(
                    draftFavorites = state.draftFavorites.filterNot { it.id == book.id },
                    pickerMessage = null
                )
            } else if (state.draftFavorites.size >= MAX_FAVORITE_BOOKS) {
                state.copy(
                    pickerMessage = "Maksimal $MAX_FAVORITE_BOOKS buku favorit dapat dipilih."
                )
            } else {
                state.copy(
                    draftFavorites = state.draftFavorites + book,
                    pickerMessage = null
                )
            }
        }
    }

    fun clearPickerMessage() {
        _editState.update { it.copy(pickerMessage = null) }
    }

    fun applyFavoriteSelection() {
        _editState.update { state ->
            state.copy(
                selectedFavorites = state.draftFavorites.take(MAX_FAVORITE_BOOKS),
                pickerMessage = null
            )
        }
    }

    fun saveProfile(context: Context) {
        val current = _editState.value
        if (current.isSaving) return

        val displayNameError = validateDisplayName(current.displayName)
        val usernameError = validateUsername(current.username)
        if (displayNameError != null || usernameError != null) {
            _editState.update {
                it.copy(
                    displayNameError = displayNameError,
                    usernameError = usernameError
                )
            }
            return
        }

        _editState.update { it.copy(isSaving = true, formError = null, saveSuccess = false) }
        viewModelScope.launch {
            val avatarBytes = current.pendingAvatarUri?.let { uri ->
                compressAvatarUriToJpeg(context, uri)
                    ?: run {
                        _editState.update {
                            it.copy(
                                isSaving = false,
                                formError = "Gagal memproses foto profil yang dipilih."
                            )
                        }
                        return@launch
                    }
            }

            repository.updateProfileAndFavorites(
                displayName = current.displayName,
                username = current.username,
                bio = current.bio,
                favoriteQuote = current.favoriteQuote,
                avatarBytes = avatarBytes,
                selectedFavoriteBookIds = current.selectedFavorites.map { it.id }
            ).fold(
                onSuccess = {
                    _editState.update { it.copy(isSaving = false, saveSuccess = true) }
                    loadProfile(activeTargetUserId, forceRefresh = true)
                },
                onFailure = { error ->
                    val message = formatUserFriendlyProfileError(
                        rawMessage = error.message,
                        fallback = "Gagal menyimpan perubahan profil."
                    )
                    val isUsernameTaken = message.contains("sudah digunakan", ignoreCase = true)
                    _editState.update {
                        it.copy(
                            isSaving = false,
                            usernameError = if (isUsernameTaken) message else null,
                            formError = if (isUsernameTaken) null else message
                        )
                    }
                }
            )
        }
    }

    fun consumeSaveSuccess() {
        _editState.update { it.copy(saveSuccess = false) }
    }

    companion object {
        const val BIO_MAX_LENGTH = 160
        const val QUOTE_MAX_LENGTH = 120
        const val MAX_FAVORITE_BOOKS = 6

        private val USERNAME_REGEX = Regex("^[a-z0-9._]{3,30}$")

        fun validateDisplayName(value: String): String? = when {
            value.trim().isEmpty() -> "Nama tampilan wajib diisi."
            value.trim().length > 50 -> "Nama tampilan maksimal 50 karakter."
            else -> null
        }

        fun validateUsername(value: String): String? {
            val cleaned = value.trim().removePrefix("@")
            return when {
                cleaned.isEmpty() -> "Username wajib diisi."
                cleaned.length < 3 -> "Username minimal 3 karakter."
                !USERNAME_REGEX.matches(cleaned) -> "Gunakan huruf kecil, angka, titik, atau garis bawah."
                else -> null
            }
        }

        fun formatUserFriendlyProfileError(rawMessage: String?, fallback: String): String {
            if (rawMessage.isNullOrBlank()) return fallback
            val firstLine = rawMessage
                .substringBefore("\nURL:")
                .substringBefore("\nHeaders:")
                .lineSequence()
                .firstOrNull()
                ?.trim()
                .orEmpty()
            return when {
                firstLine.contains("row-level security", ignoreCase = true) ->
                    "Gagal menyimpan: kebijakan akses (RLS) pada bucket 'avatars' atau tabel profil belum mengizinkan aksi ini."
                firstLine.isBlank() -> fallback
                else -> firstLine
            }
        }
    }
}

object ProfileDummyData {
    val ownShowcase = ProfileShowcaseData(
        profile = Profile(
            id = "user-raka",
            username = "raka",
            displayName = "Raka Pratama",
            bio = "Pembaca fiksi sastra & esai pesisir. Gemar mengumpulkan arsip lama dan catatan tepi.",
            avatarUrl = null,
            favoriteQuote = "Buku yang baik selalu menyisakan ruang untuk dibaca kembali.",
            role = "client"
        ),
        stats = ProfileReadingStats(
            completedCount = 36,
            readingCount = 4,
            planToReadCount = 17,
            droppedCount = 2,
            reviewCount = 24,
            threadCount = 12
        ),
        favoriteBooks = listOf(
            ProfileBookItem("b1", "Lelaki dari Pelabuhan Lama", "Pramana Hadi", status = ReadingListStatus.READING, isFavorite = true),
            ProfileBookItem("b2", "Catatan Pinggir Kota", "Nadia Kusuma", status = ReadingListStatus.FINISHED, isFavorite = true),
            ProfileBookItem("b3", "Senandung Hujan Pagi", "Bagus Wijaya", status = ReadingListStatus.WANT_TO_READ, isFavorite = true),
            ProfileBookItem("b4", "Jejak Rempah & Arsip Lama", "Hendra Gunawan", status = ReadingListStatus.FINISHED, isFavorite = true)
        ),
        shelfBooks = listOf(
            ProfileBookItem("b4", "Jejak Rempah & Arsip Lama", "Hendra Gunawan", status = ReadingListStatus.FINISHED, isFavorite = true),
            ProfileBookItem("b1", "Lelaki dari Pelabuhan Lama", "Pramana Hadi", status = ReadingListStatus.READING, isFavorite = true),
            ProfileBookItem("b3", "Senandung Hujan Pagi", "Bagus Wijaya", status = ReadingListStatus.WANT_TO_READ, isFavorite = true),
            ProfileBookItem("b5", "Peta Angin di Musim Hujan", "Sinta Dewi", status = ReadingListStatus.PAUSED, isFavorite = false)
        ),
        reviews = listOf(
            ProfileReviewItem(
                id = "r1",
                bookId = "b1",
                bookTitle = "Lelaki dari Pelabuhan Lama",
                rating = 5,
                content = "Bab ketiga tentang arsip pelabuhan timur benar-benar hidup. Detail surat-surat lama terasa sangat dekat.",
                createdAt = "2026-12-10T15:20:00Z"
            ),
            ProfileReviewItem(
                id = "r2",
                bookId = "b2",
                bookTitle = "Catatan Pinggir Kota",
                rating = 4,
                content = "Esai-esainya membuat saya ingin berjalan kaki lagi dan memperhatikan sudut kota yang biasa saya lewati.",
                createdAt = "2026-12-06T10:00:00Z"
            )
        ),
        threads = listOf(
            ProfileThreadItem(
                id = "t1",
                bookId = "b1",
                bookTitle = "Lelaki dari Pelabuhan Lama",
                title = "Membaca ulang bab arsip pelabuhan",
                body = "Apa petunjuk favorit kalian dari surat-surat kapal di bab ketiga?",
                voteScore = 14,
                commentCount = 18,
                createdAt = "2026-12-09T10:00:00Z"
            ),
            ProfileThreadItem(
                id = "t2",
                bookId = "b2",
                bookTitle = "Catatan Pinggir Kota",
                title = "Catatan kecil dari sudut kota",
                body = "Bagian mana yang paling mengingatkan kalian pada kota sendiri?",
                voteScore = 9,
                commentCount = 7,
                createdAt = "2026-12-05T10:00:00Z"
            )
        )
    )

    val publicShowcase = ownShowcase.copy(
        profile = Profile(
            id = "user-sinta",
            username = "sinta",
            displayName = "Sinta Dewi",
            bio = "Membaca sejarah, arsitektur, dan cerita tentang tempat-tempat yang nyaris dilupakan.",
            avatarUrl = null,
            favoriteQuote = "Setiap tempat punya cerita, jika kita mau berhenti dan mendengar.",
            role = "client"
        ),
        stats = ProfileReadingStats(
            completedCount = 28,
            readingCount = 3,
            planToReadCount = 11,
            droppedCount = 1,
            reviewCount = 8,
            threadCount = 5
        )
    )

    val catalogSample = listOf(
        CatalogBookOption("b1", "Lelaki dari Pelabuhan Lama", "Pramana Hadi"),
        CatalogBookOption("b2", "Catatan Pinggir Kota", "Nadia Kusuma"),
        CatalogBookOption("b3", "Senandung Hujan Pagi", "Bagus Wijaya"),
        CatalogBookOption("b4", "Jejak Rempah & Arsip Lama", "Hendra Gunawan"),
        CatalogBookOption("b5", "Surat dari Lembah Sunyi", "Raka Pratama"),
        CatalogBookOption("b6", "Arsitektur Kayu Nusantara", "Sinta Dewi")
    )
}
