package com.example.marginalia.ui.book

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.ui.auth.AuthViewModel

@Composable
fun AddBookScreen(
    authViewModel: AuthViewModel = viewModel(),
    formViewModel: BookFormViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onSaved: () -> Unit = onBackClick
) {
    EditBookScreen(
        book = null,
        authViewModel = authViewModel,
        formViewModel = formViewModel,
        onBackClick = onBackClick,
        onSaved = onSaved
    )
}
