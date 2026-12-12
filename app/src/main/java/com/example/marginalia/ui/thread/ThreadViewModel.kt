package com.example.marginalia.ui.thread

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.marginalia.data.model.*
import com.example.marginalia.data.repository.ThreadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ThreadUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val allThreads: List<ThreadItem> = emptyList(),
    val followedThreadIds: Set<String> = emptySet(),
    val selectedCategory: ThreadFilterCategory = ThreadFilterCategory.Top,
    val availableBooks: List<ThreadBookSummary> = emptyList(),
    val currentUserId: String? = null,
    val errorMessage: String? = null,
    val actionSuccess: Boolean = false,
    val searchQuery: String = "",
    val selectedGenreFilter: String = "Semua",
    // State khusus halaman ThreadDetailScreen
    val activeComments: List<ThreadCommentItem> = emptyList(),
    val isCommentsLoading: Boolean = false,
    val isSendingComment: Boolean = false,
    val threadDeleted: Boolean = false
) {
    /**
     * Tab "Diikuti" otomatis mencakup thread yang di-follow DAN thread yang dibuat user sendiri.
     */
    val filteredThreads: List<ThreadItem>
        get() = when (selectedCategory) {
            ThreadFilterCategory.Top -> allThreads.sortedByDescending { it.voteScore }
            ThreadFilterCategory.Terbaru -> allThreads
            ThreadFilterCategory.Ramai -> allThreads.sortedByDescending { it.commentCount }
            ThreadFilterCategory.Diikuti -> allThreads.filter {
                it.id in followedThreadIds || (currentUserId != null && it.userId == currentUserId)
            }
        }

    val searchedThreads: List<ThreadItem>
        get() {
            val query = searchQuery.trim()
            return allThreads.filter { thread ->
                val matchesQuery = query.isEmpty() ||
                        thread.title.contains(query, ignoreCase = true) ||
                        thread.body.contains(query, ignoreCase = true) ||
                        (thread.books?.title?.contains(query, ignoreCase = true) == true)

                val matchesGenre = selectedGenreFilter == "Semua" ||
                        (thread.books?.genreLabels?.any {
                            it.equals(selectedGenreFilter, ignoreCase = true)
                        } == true)

                matchesQuery && matchesGenre
            }
        }

    /**
     * Mengelompokkan komentar utama dengan seluruh balasannya ke dalam 1 frame.
     */
    val groupedComments: List<CommentGroup>
        get() {
            data class MutableGroup(
                val main: ThreadCommentItem,
                val replies: MutableList<ThreadCommentItem> = mutableListOf(),
                val participants: MutableSet<String> = mutableSetOf()
            )

            val groups = mutableListOf<MutableGroup>()

            for (comment in activeComments) {
                val trimmed = comment.content.trim()
                val username = comment.profiles?.username?.lowercase().orEmpty()

                if (trimmed.startsWith("@") && groups.isNotEmpty()) {
                    val mentionedUser = trimmed
                        .substringBefore(" ")
                        .removePrefix("@")
                        .lowercase()

                    val targetGroup = groups.lastOrNull { mentionedUser in it.participants }
                        ?: groups.last()

                    targetGroup.replies.add(comment)
                    if (username.isNotEmpty()) targetGroup.participants.add(username)
                } else {
                    val newGroup = MutableGroup(main = comment)
                    if (username.isNotEmpty()) newGroup.participants.add(username)
                    groups.add(newGroup)
                }
            }

            return groups.map { CommentGroup(mainComment = it.main, replies = it.replies) }
        }
}

class ThreadViewModel(
    private val repository: ThreadRepository = ThreadRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ThreadUiState())
    val uiState: StateFlow<ThreadUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    currentUserId = repository.getCurrentUserId()
                )
            }

            val books = repository.getBooksForSelection().getOrDefault(emptyList())
            _uiState.update { it.copy(availableBooks = books) }

            val followedIds = repository.getFollowedThreadIds()
            repository.getThreads()
                .onSuccess { threads ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allThreads = threads,
                            followedThreadIds = followedIds,
                            currentUserId = repository.getCurrentUserId()
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Gagal memuat daftar thread"
                        )
                    }
                }
        }
    }

    fun loadBooks() {
        viewModelScope.launch {
            repository.getBooksForSelection()
                .onSuccess { books ->
                    _uiState.update { it.copy(availableBooks = books) }
                }
        }
    }

    fun loadThreadDetail(threadId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCommentsLoading = true,
                    errorMessage = null,
                    currentUserId = repository.getCurrentUserId()
                )
            }

            if (_uiState.value.allThreads.isEmpty()) {
                val threads = repository.getThreads().getOrDefault(emptyList())
                val followed = repository.getFollowedThreadIds()
                _uiState.update { it.copy(allThreads = threads, followedThreadIds = followed) }
            }

            repository.getThreadComments(threadId)
                .onSuccess { comments ->
                    _uiState.update { state ->
                        state.copy(
                            isCommentsLoading = false,
                            activeComments = comments,
                            allThreads = state.allThreads.map { t ->
                                if (t.id == threadId) t.copy(commentCount = comments.size) else t
                            }
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isCommentsLoading = false,
                            errorMessage = error.message ?: "Gagal memuat komentar"
                        )
                    }
                }
        }
    }

    fun selectCategory(category: ThreadFilterCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectSearchGenre(genre: String) {
        _uiState.update { it.copy(selectedGenreFilter = genre) }
    }

    fun getThreadById(threadId: String?): ThreadItem? {
        if (threadId == null) return null
        return _uiState.value.allThreads.find { it.id == threadId }
    }

    fun createThread(title: String, body: String, bookId: String?) {
        if (title.isBlank() || body.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul dan pembahasan wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.createThread(title, body, bookId)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, actionSuccess = true) }
                    loadInitialData()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Gagal membuat thread"
                        )
                    }
                }
        }
    }

    fun updateThread(threadId: String, title: String, body: String, bookId: String?) {
        if (title.isBlank() || body.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Judul dan pembahasan wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.updateThread(threadId, title, body, bookId)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, actionSuccess = true) }
                    loadInitialData()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Gagal memperbarui thread"
                        )
                    }
                }
        }
    }

    fun deleteThread(threadId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository.deleteThread(threadId)
                .onSuccess {
                    _uiState.update { state ->
                        state.copy(
                            isSubmitting = false,
                            threadDeleted = true,
                            allThreads = state.allThreads.filterNot { it.id == threadId }
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "Gagal menghapus thread"
                        )
                    }
                }
        }
    }

    fun toggleFollowThread(threadId: String) {
        if (repository.getCurrentUserId() == null) {
            _uiState.update { it.copy(errorMessage = "Silakan masuk untuk mengikuti thread") }
            return
        }
        val wasFollowing = threadId in _uiState.value.followedThreadIds
        val updatedSet = if (wasFollowing) {
            _uiState.value.followedThreadIds - threadId
        } else {
            _uiState.value.followedThreadIds + threadId
        }
        _uiState.update { it.copy(followedThreadIds = updatedSet) }

        viewModelScope.launch {
            repository.toggleFollowThread(threadId, wasFollowing)
                .onFailure {
                    // Kembalikan state jika gagal
                    val reverted = repository.getFollowedThreadIds()
                    _uiState.update { it.copy(followedThreadIds = reverted) }
                }
        }
    }

    fun onVoteClick(thread: ThreadItem, targetVote: Int) {
        if (repository.getCurrentUserId() == null) {
            _uiState.update { it.copy(errorMessage = "Silakan masuk untuk memberikan vote") }
            return
        }

        val previousVote = thread.userVote
        val nextVote = if (previousVote == targetVote) 0 else targetVote
        val scoreDelta = nextVote - previousVote

        _uiState.update { state ->
            state.copy(
                allThreads = state.allThreads.map { item ->
                    if (item.id == thread.id) {
                        item.copy(
                            userVote = nextVote,
                            voteScore = item.voteScore + scoreDelta
                        )
                    } else item
                }
            )
        }

        viewModelScope.launch {
            repository.toggleVote(thread.id, targetVote, previousVote)
                .onFailure {
                    loadInitialData()
                }
        }
    }

    fun submitComment(threadId: String, rawText: String, replyToUsername: String?) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        if (repository.getCurrentUserId() == null) {
            _uiState.update { it.copy(errorMessage = "Silakan masuk untuk mengirim komentar") }
            return
        }

        val finalContent = if (!replyToUsername.isNullOrBlank()) {
            val tag = "@$replyToUsername"
            if (text.startsWith(tag, ignoreCase = true)) text else "$tag $text"
        } else {
            text
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSendingComment = true, errorMessage = null) }
            repository.addThreadComment(threadId, finalContent)
                .onSuccess {
                    _uiState.update { it.copy(isSendingComment = false) }
                    loadThreadDetail(threadId)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSendingComment = false,
                            errorMessage = error.message ?: "Gagal mengirim komentar"
                        )
                    }
                }
        }
    }

    fun deleteComment(threadId: String, commentId: String) {
        viewModelScope.launch {
            repository.deleteThreadComment(commentId)
                .onSuccess {
                    loadThreadDetail(threadId)
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(errorMessage = error.message ?: "Gagal menghapus komentar")
                    }
                }
        }
    }

    fun consumeActionSuccess() {
        _uiState.update { it.copy(actionSuccess = false) }
    }

    fun consumeThreadDeleted() {
        _uiState.update { it.copy(threadDeleted = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}