package com.example.marginalia.ui.thread

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun EditThreadScreen(
    threadId: String?,
    viewModel: ThreadViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val existingThread = remember(threadId, uiState.allThreads) {
        viewModel.getThreadById(threadId)
    }

    var title by remember(existingThread) { mutableStateOf(existingThread?.title.orEmpty()) }
    var content by remember(existingThread) { mutableStateOf(existingThread?.body.orEmpty()) }
    var selectedBook by remember(existingThread, uiState.availableBooks) {
        mutableStateOf(
            uiState.availableBooks.find { it.id == existingThread?.bookId }
                ?: existingThread?.books
        )
    }

    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            viewModel.consumeActionSuccess()
            onSuccess()
        }
    }

    ThreadEditorScaffold(
        screenTitle = "Edit Thread",
        title = title,
        onTitleChange = { title = it; viewModel.clearError() },
        content = content,
        onContentChange = { content = it; viewModel.clearError() },
        availableBooks = uiState.availableBooks,
        selectedBook = selectedBook,
        onBookSelect = { selectedBook = it },
        isSubmitting = uiState.isSubmitting,
        errorMessage = uiState.errorMessage,
        onBackClick = {
            viewModel.clearError()
            onBackClick()
        },
        onSubmitClick = {
            if (threadId != null) {
                viewModel.updateThread(
                    threadId = threadId,
                    title = title,
                    body = content,
                    bookId = selectedBook?.id
                )
            }
        }
    )
}