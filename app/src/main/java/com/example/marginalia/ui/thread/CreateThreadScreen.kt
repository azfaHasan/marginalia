package com.example.marginalia.ui.thread

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.marginalia.R
import com.example.marginalia.data.model.ThreadBookSummary
import com.example.marginalia.ui.theme.*

@Composable
fun CreateThreadScreen(
    viewModel: ThreadViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedBook by remember { mutableStateOf<ThreadBookSummary?>(null) }

    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) {
            viewModel.consumeActionSuccess()
            onSuccess()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.clearError()
        viewModel.loadBooks()
    }

    ThreadEditorScaffold(
        screenTitle = "Buat Thread",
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
            viewModel.createThread(
                title = title,
                body = content,
                bookId = selectedBook?.id
            )
        }
    )
}

@Composable
internal fun ThreadEditorScaffold(
    screenTitle: String,
    title: String,
    onTitleChange: (String) -> Unit,
    content: String,
    onContentChange: (String) -> Unit,
    availableBooks: List<ThreadBookSummary>,
    selectedBook: ThreadBookSummary?,
    onBookSelect: (ThreadBookSummary?) -> Unit,
    isSubmitting: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    var bookDropdownExpanded by remember { mutableStateOf(false) }
    val canSubmit = title.isNotBlank() && content.isNotBlank() && !isSubmitting

    Scaffold(
        containerColor = SecondaryCream,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Kembali",
                        tint = DeepNavyText
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = screenTitle,
                    style = MarginaliaTextStyles.Body18Bold,
                    color = DeepNavyText,
                    modifier = Modifier.weight(1f)
                )

                // Tombol "Selesai" di pojok kanan atas
                Button(
                    onClick = onSubmitClick,
                    enabled = canSubmit,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryPeach,
                        contentColor = OffWhiteSurface,
                        disabledContainerColor = PrimaryPeach.copy(alpha = 0.55f),
                        disabledContentColor = OffWhiteSurface
                    ),
                    modifier = Modifier.height(38.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = OffWhiteSurface,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Selesai",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Dropdown Pemilih Buku: "Apakah perlu buku untuk dibahas?"
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = OffWhiteSurface,
                    border = BorderStroke(1.dp, LightGray),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { bookDropdownExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedBook?.title ?: "Apakah perlu buku untuk dibahas?",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (selectedBook != null) DeepNavyText else LightGray
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_expand_more),
                            contentDescription = "Pilih Buku",
                            tint = DeepNavyText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = bookDropdownExpanded,
                    onDismissRequest = { bookDropdownExpanded = false },
                    containerColor = OffWhiteSurface,
                    modifier = Modifier.fillMaxWidth(0.88f)
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Tanpa buku spesifik (-)",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                color = DarkGray
                            )
                        },
                        onClick = {
                            onBookSelect(null)
                            bookDropdownExpanded = false
                        }
                    )
                    availableBooks.forEach { book ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = book.title,
                                        fontFamily = InterFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavyText
                                    )
                                    if (book.formattedGenres != "-") {
                                        Text(
                                            text = book.formattedGenres,
                                            fontFamily = InterFamily,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = DarkGray
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onBookSelect(book)
                                bookDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input Judul (IBM Plex Serif dengan garis bawah)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (title.isEmpty()) {
                    Text(
                        text = "Judul",
                        fontFamily = IbmPlexSerifFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        color = DarkGray
                    )
                }
                BasicTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    textStyle = MarginaliaTextStyles.Heading24Normal.copy(color = DeepNavyText),
                    cursorBrush = SolidColor(TertiaryTerracotta),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 1.dp, color = DeepNavyText)
            Spacer(modifier = Modifier.height(16.dp))

            // Pesan Error jika ada
            errorMessage?.let { error ->
                Text(
                    text = error,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TertiaryTerracotta
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Input Pembahasan Multi-line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopStart
            ) {
                if (content.isEmpty()) {
                    Text(
                        text = "Ketik pembahasan di sini",
                        style = MarginaliaTextStyles.Body16Normal,
                        color = DarkGray
                    )
                }
                BasicTextField(
                    value = content,
                    onValueChange = onContentChange,
                    textStyle = MarginaliaTextStyles.Body16Normal.copy(
                        lineHeight = 22.sp,
                        color = DeepNavyText
                    ),
                    cursorBrush = SolidColor(TertiaryTerracotta),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}