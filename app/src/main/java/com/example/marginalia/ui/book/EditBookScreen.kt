package com.example.marginalia.ui.book

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.ui.auth.AuthViewModel
import com.example.marginalia.ui.profile.rememberLocalUriBitmap
import com.example.marginalia.ui.profile.rememberRemoteImageBitmap
import com.example.marginalia.ui.theme.DarkGray
import com.example.marginalia.ui.theme.DeepNavyText
import com.example.marginalia.ui.theme.IbmPlexSerifFamily
import com.example.marginalia.ui.theme.InterFamily
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.theme.OffWhiteSurface
import com.example.marginalia.ui.theme.PrimaryPeach
import com.example.marginalia.ui.theme.SecondaryCream
import com.example.marginalia.ui.theme.TertiaryTerracotta

private val FormBorderColor = Color(0xFFE3D7CC)
private val GenreChipColor = Color(0xFFFFF1E8)
private val GenreTextColor = Color(0xFF92441E)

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

    Scaffold(
        containerColor = SecondaryCream,
        topBar = { BookFormTopBar(onBackClick = onBackClick) }
    ) { innerPadding ->
        if (authUiState.currentProfile?.role != "admin") {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Hanya admin yang dapat mengelola buku.",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = DeepNavyText
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = onBackClick,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, FormBorderColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = OffWhiteSurface,
                            contentColor = DeepNavyText
                        )
                    ) {
                        Text("Kembali", fontFamily = InterFamily, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            BookFormFields(
                book = book,
                uiState = formUiState,
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                onClearError = formViewModel::clearError,
                onSave = { values ->
                    formViewModel.saveBook(
                        bookId = book?.id,
                        title = values.title,
                        author = values.author,
                        synopsis = values.synopsis,
                        genresInput = values.genres,
                        publishedYearInput = values.publishedYear,
                        pageCountInput = values.pageCount,
                        coverUri = values.coverUri,
                        context = context,
                        onSaved = onSaved
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookFormTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = SecondaryCream),
        title = {},
        navigationIcon = {
            Surface(
                onClick = onBackClick,
                modifier = Modifier.padding(start = 16.dp).size(42.dp),
                shape = CircleShape,
                color = SecondaryCream,
                border = BorderStroke(1.dp, FormBorderColor)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = DeepNavyText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    )
}

private class BookFormValues(
    val title: String,
    val author: String,
    val synopsis: String,
    val genres: String,
    val publishedYear: String,
    val pageCount: String,
    val coverUri: Uri?
)

@Composable
private fun BookFormFields(
    book: BookItem?,
    uiState: BookFormUiState,
    modifier: Modifier = Modifier,
    onClearError: () -> Unit,
    onSave: (BookFormValues) -> Unit
) {
    val context = LocalContext.current
    var title by rememberSaveable(book?.id) { mutableStateOf(book?.title.orEmpty()) }
    var author by rememberSaveable(book?.id) { mutableStateOf(book?.author.orEmpty()) }
    var synopsis by rememberSaveable(book?.id) { mutableStateOf(book?.synopsis.orEmpty()) }
    var genres by rememberSaveable(book?.id) { mutableStateOf(book?.genres?.joinToString(", ").orEmpty()) }
    var publishedYear by rememberSaveable(book?.id) {
        mutableStateOf(book?.publishYear?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var pageCount by rememberSaveable(book?.id) {
        mutableStateOf(book?.pageCount?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var coverFileName by remember(book?.id) { mutableStateOf<String?>(null) }
    var coverUri by remember(book?.id) { mutableStateOf<Uri?>(null) }
    var coverError by remember(book?.id) { mutableStateOf<String?>(null) }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                val fileName = context.contentResolver.getDisplayName(uri)
                val extension = fileName?.substringAfterLast('.', "")?.lowercase()
                val mimeType = context.contentResolver.getType(uri)?.lowercase()
                val isImage = mimeType?.startsWith("image/") == true ||
                    extension in setOf("jpg", "jpeg", "png", "webp")
                if (isImage) {
                    coverFileName = fileName ?: "File cover dipilih"
                    coverUri = uri
                    coverError = null
                } else {
                    coverFileName = null
                    coverUri = null
                    coverError = "Pilih file cover berupa gambar."
                }
            } catch (error: Exception) {
                coverFileName = null
                coverUri = null
                coverError = error.message ?: "File cover tidak dapat diperiksa."
            }
        }
    }

    LaunchedEffect(book?.id) { onClearError() }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (book == null) "Tambahkan buku ke katalog" else "Perbarui informasi buku",
                fontFamily = IbmPlexSerifFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = DeepNavyText
            )
            Text(
                text = "Pilih gambar cover, lalu lengkapi informasi buku.",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = DarkGray
            )
        }
        BookCoverUploadCard(
            selectedFileName = coverFileName,
            selectedUri = coverUri,
            existingCoverUrl = book?.coverUrl,
            emptyMessage = if (book?.coverUrl == null) "Pilih gambar cover" else "Cover saat ini tersedia",
            errorMessage = coverError,
            onSelectFile = { coverPicker.launch(arrayOf("image/*")) },
            onRemoveFile = {
                coverFileName = null
                coverUri = null
                coverError = null
            }
        )

        BookFormTextField(
            value = title,
            onValueChange = { title = it },
            label = "Judul buku *",
            placeholder = "Masukkan judul buku"
        )
        BookFormTextField(
            value = author,
            onValueChange = { author = it },
            label = "Penulis *",
            placeholder = "Masukkan nama penulis"
        )
        BookFormTextField(
            value = synopsis,
            onValueChange = { synopsis = it },
            label = "Sinopsis",
            placeholder = "Ceritakan secara singkat isi buku",
            minLines = 4
        )
        BookGenresField(
            value = genres,
            onValueChange = { genres = it }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BookFormTextField(
                value = publishedYear,
                onValueChange = { publishedYear = it.filter(Char::isDigit).take(4) },
                label = "Tahun terbit",
                placeholder = "Contoh: 2024",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            BookFormTextField(
                value = pageCount,
                onValueChange = { pageCount = it.filter(Char::isDigit) },
                label = "Jumlah halaman",
                placeholder = "Contoh: 240",
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }
        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = TertiaryTerracotta
            )
        }
        Button(
            onClick = {
                onSave(
                    BookFormValues(
                        title = title,
                        author = author,
                        synopsis = synopsis,
                        genres = genres,
                        publishedYear = publishedYear,
                        pageCount = pageCount,
                        coverUri = coverUri
                    )
                )
            },
            enabled = !uiState.isSaving,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryPeach,
                contentColor = OffWhiteSurface,
                disabledContainerColor = PrimaryPeach.copy(alpha = 0.65f),
                disabledContentColor = OffWhiteSurface
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .shadow(
                    elevation = 3.dp,
                    shape = RoundedCornerShape(12.dp),
                    ambientColor = DeepNavyText.copy(alpha = 0.12f),
                    spotColor = DeepNavyText.copy(alpha = 0.16f)
                )
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = OffWhiteSurface,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = if (book == null) "Tambah Buku" else "Simpan Perubahan",
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun BookFormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            fontFamily = InterFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = DeepNavyText
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            placeholder = {
                Text(
                    text = placeholder,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = DarkGray.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            textStyle = TextStyle(
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = DeepNavyText
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = minLines == 1,
            minLines = minLines,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = OffWhiteSurface,
                unfocusedContainerColor = OffWhiteSurface,
                disabledContainerColor = OffWhiteSurface,
                focusedBorderColor = PrimaryPeach,
                unfocusedBorderColor = FormBorderColor,
                disabledBorderColor = FormBorderColor,
                focusedTextColor = DeepNavyText,
                unfocusedTextColor = DeepNavyText,
                disabledTextColor = DarkGray,
                cursorColor = TertiaryTerracotta
            ),
            modifier = Modifier.fillMaxWidth().heightIn(min = if (minLines == 1) 54.dp else 124.dp)
        )
    }
}

@Composable
private fun BookGenresField(value: String, onValueChange: (String) -> Unit) {
    val selectedGenres = value.split(',').map(String::trim).filter(String::isNotEmpty).distinct()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Kategori / genre",
            fontFamily = InterFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = DeepNavyText
        )
        if (selectedGenres.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                selectedGenres.forEach { genre ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GenreChipColor,
                        border = BorderStroke(1.dp, FormBorderColor)
                    ) {
                        Text(
                            text = genre,
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = GenreTextColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    "Contoh: Fiksi Sastra, Sejarah",
                    fontFamily = InterFamily,
                    fontSize = 14.sp,
                    color = DarkGray.copy(alpha = 0.7f)
                )
            },
            textStyle = TextStyle(
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = DeepNavyText
            ),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = OffWhiteSurface,
                unfocusedContainerColor = OffWhiteSurface,
                focusedBorderColor = PrimaryPeach,
                unfocusedBorderColor = FormBorderColor,
                focusedTextColor = DeepNavyText,
                unfocusedTextColor = DeepNavyText,
                cursorColor = TertiaryTerracotta
            ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
        )
        Text(
            text = "Pisahkan beberapa kategori dengan koma.",
            fontFamily = InterFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = DarkGray
        )
    }
}

@Composable
private fun BookCoverUploadCard(
    selectedFileName: String?,
    selectedUri: Uri?,
    existingCoverUrl: String?,
    emptyMessage: String,
    errorMessage: String?,
    onSelectFile: () -> Unit,
    onRemoveFile: () -> Unit
) {
    val localPreview = rememberLocalUriBitmap(selectedUri)
    val savedPreview = rememberRemoteImageBitmap(existingCoverUrl)
    val preview = if (selectedUri != null) localPreview else savedPreview

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = OffWhiteSurface,
        border = BorderStroke(1.dp, if (errorMessage == null) FormBorderColor else TertiaryTerracotta),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GenreChipColor,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.CloudUpload,
                            contentDescription = null,
                            tint = GenreTextColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Cover buku",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = DeepNavyText
                    )
                    Text(
                        text = selectedFileName ?: emptyMessage,
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = if (errorMessage == null) DarkGray else TertiaryTerracotta,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (selectedFileName != null) {
                    IconButton(onClick = onRemoveFile, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus pilihan file",
                            tint = TertiaryTerracotta
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onSelectFile,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        border = BorderStroke(1.dp, PrimaryPeach),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = OffWhiteSurface,
                            contentColor = GenreTextColor
                        )
                    ) {
                        Text("Pilih", fontFamily = InterFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
            if (preview != null) {
                Image(
                    bitmap = preview,
                    contentDescription = "Pratinjau cover buku",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            Text(
                text = "Gambar cover dipilih dari perangkat; file buku PDF tidak disimpan.",
                fontFamily = InterFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = DarkGray
            )
            errorMessage?.let { error ->
                Text(
                    text = error,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TertiaryTerracotta
                )
            }
        }
    }
}

private fun ContentResolver.getDisplayName(uri: Uri): String? =
    query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
        } else {
            null
        }
    }

@Composable
private fun BookFormPreview(book: BookItem?) {
    Scaffold(
        containerColor = SecondaryCream,
        topBar = { BookFormTopBar(onBackClick = {}) }
    ) { innerPadding ->
        BookFormFields(
            book = book,
            uiState = BookFormUiState(),
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            onClearError = {},
            onSave = {}
        )
    }
}

@Preview(name = "Tambah Buku", showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun AddBookScreenPreview() {
    MarginaliaTheme {
        BookFormPreview(book = null)
    }
}

@Preview(name = "Edit Buku", showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun EditBookScreenPreview() {
    MarginaliaTheme {
        BookFormPreview(
            book = BookItem(
                id = "preview-book",
                title = "Catatan Pinggir Kota",
                author = "Nadia Kusuma",
                genres = listOf("Esai", "Sosial"),
                excerpt = "",
                rating = 0.0,
                reviewCount = 0,
                threadCount = 0,
                pageCount = 196,
                publishYear = 2023,
                synopsis = "Potret kehidupan urban yang dirangkai dari catatan kecil di meja kafe dan ruang publik kota."
            )
        )
    }
}
