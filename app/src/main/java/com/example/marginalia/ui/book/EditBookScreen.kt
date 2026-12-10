package com.example.marginalia.ui.book

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.ui.auth.AuthViewModel
import com.example.marginalia.ui.theme.SecondaryCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBookScreen(
    book: BookItem? = null,
    authViewModel: AuthViewModel = viewModel(),
    formViewModel: BookFormViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onSaved: () -> Unit = onBackClick
) {
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val formUiState by formViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var title by rememberSaveable(book?.id) { mutableStateOf(book?.title.orEmpty()) }
    var author by rememberSaveable(book?.id) { mutableStateOf(book?.author.orEmpty()) }
    var synopsis by rememberSaveable(book?.id) { mutableStateOf(book?.synopsis.orEmpty()) }
    var coverUrl by rememberSaveable(book?.id) { mutableStateOf(book?.coverUrl.orEmpty()) }
    var genres by rememberSaveable(book?.id) { mutableStateOf(book?.genres?.joinToString(", ").orEmpty()) }
    var publishedYear by rememberSaveable(book?.id) {
        mutableStateOf(book?.publishYear?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var pageCount by rememberSaveable(book?.id) {
        mutableStateOf(book?.pageCount?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var coverImage by remember(book?.id) { mutableStateOf<ByteArray?>(null) }
    var coverExtension by remember(book?.id) { mutableStateOf<String?>(null) }
    var coverError by remember(book?.id) { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val mimeType = context.contentResolver.getType(uri)
            coverExtension = when (mimeType) {
                "image/jpeg" -> "jpg"
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> null
            }
            if (coverExtension == null) {
                coverImage = null
                coverError = "Pilih gambar JPG, PNG, atau WebP."
            } else {
                try {
                    coverImage = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    coverError = if (coverImage == null) "Gambar sampul tidak dapat dibaca." else null
                } catch (error: Exception) {
                    coverImage = null
                    coverError = error.message ?: "Gambar sampul tidak dapat dibaca."
                }
            }
        }
    }

    LaunchedEffect(book?.id) { formViewModel.clearError() }

    Scaffold(
        containerColor = SecondaryCream,
        topBar = {
            TopAppBar(
                title = { Text(if (book == null) "Tambah Buku" else "Edit Buku") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (authUiState.currentProfile?.role != "admin") {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Hanya admin yang dapat mengelola buku.",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(onClick = onBackClick) { Text("Kembali") }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Penulis *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = synopsis,
                    onValueChange = { synopsis = it },
                    label = { Text("Sinopsis") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = genres,
                    onValueChange = { genres = it },
                    label = { Text("Genre") },
                    supportingText = { Text("Pisahkan setiap genre dengan koma") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = publishedYear,
                    onValueChange = { publishedYear = it.filter(Char::isDigit).take(4) },
                    label = { Text("Tahun terbit") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pageCount,
                    onValueChange = { pageCount = it.filter(Char::isDigit) },
                    label = { Text("Jumlah halaman") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = coverUrl,
                    onValueChange = { coverUrl = it },
                    label = { Text("URL sampul") },
                    singleLine = true,
                    enabled = coverImage == null,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { imagePicker.launch("image/*") },
                    enabled = !formUiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (coverImage == null) "Pilih gambar sampul" else "Gambar sampul siap diunggah")
                }
                if (coverImage != null) {
                    Text("Gambar akan diunggah ke penyimpanan sampul buku.")
                }
                (coverError ?: formUiState.errorMessage)?.let { message ->
                    Text(message, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = {
                        formViewModel.saveBook(
                            bookId = book?.id,
                            title = title,
                            author = author,
                            synopsis = synopsis,
                            coverUrl = coverUrl,
                            genresInput = genres,
                            publishedYearInput = publishedYear,
                            pageCountInput = pageCount,
                            coverImage = coverImage,
                            coverExtension = coverExtension,
                            onSaved = onSaved
                        )
                    },
                    enabled = !formUiState.isSaving && coverError == null,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (formUiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text("Simpan")
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
