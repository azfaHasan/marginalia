package com.example.marginalia.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.marginalia.data.model.CatalogBookOption
import com.example.marginalia.ui.theme.DarkGray
import com.example.marginalia.ui.theme.DeepNavyText
import com.example.marginalia.ui.theme.IbmPlexSerifFamily
import com.example.marginalia.ui.theme.InterFamily
import com.example.marginalia.ui.theme.LightGray
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.theme.OffWhiteSurface
import com.example.marginalia.ui.theme.PrimaryPeach
import com.example.marginalia.ui.theme.SecondaryCream
import com.example.marginalia.ui.theme.TertiaryTerracotta

@Composable
fun EditProfileScreen(
    viewModel: ProfileViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onPickFavoriteBooksClick: () -> Unit = {},
    onSaveSuccess: () -> Unit = {}
) {
    val editState by viewModel.editState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.onAvatarSelected(uri)
    }

    LaunchedEffect(editState.saveSuccess) {
        if (editState.saveSuccess) {
            viewModel.consumeSaveSuccess()
            onSaveSuccess()
        }
    }

    EditProfileContent(
        state = editState,
        onBackClick = onBackClick,
        onChangePhotoClick = {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onUsernameChange = viewModel::onUsernameChange,
        onBioChange = viewModel::onBioChange,
        onFavoriteQuoteChange = viewModel::onFavoriteQuoteChange,
        onRemoveFavorite = viewModel::removeFavorite,
        onAddFavoriteBookClick = {
            viewModel.openFavoritePicker()
            onPickFavoriteBooksClick()
        },
        onSaveClick = { viewModel.saveProfile(context) }
    )
}

@Composable
fun EditProfileContent(
    state: EditProfileUiState,
    onBackClick: () -> Unit = {},
    onChangePhotoClick: () -> Unit = {},
    onDisplayNameChange: (String) -> Unit = {},
    onUsernameChange: (String) -> Unit = {},
    onBioChange: (String) -> Unit = {},
    onFavoriteQuoteChange: (String) -> Unit = {},
    onRemoveFavorite: (String) -> Unit = {},
    onAddFavoriteBookClick: () -> Unit = {},
    onSaveClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = SecondaryCream,
        bottomBar = {
            Surface(
                color = OffWhiteSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = ProfileCardBorder, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onBackClick,
                            enabled = !state.isSaving,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, PrimaryPeach),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = OffWhiteSurface,
                                contentColor = DeepNavyText
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Text(
                                text = "Batal",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Button(
                            onClick = onSaveClick,
                            enabled = !state.isSaving,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ProfileActivePillColor,
                                contentColor = DeepNavyText,
                                disabledContainerColor = ProfileActivePillColor.copy(alpha = 0.6f),
                                disabledContentColor = DeepNavyText.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    color = DeepNavyText,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Menyimpan...",
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Simpan Perubahan",
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileCircleBackButton(onClick = onBackClick)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Edit Profil",
                    fontFamily = IbmPlexSerifFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = DeepNavyText
                )
            }

            // Card 1: Foto Profil + Form Identitas
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = OffWhiteSurface,
                border = BorderStroke(1.dp, ProfileCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Foto Profil Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ProfileAvatar(
                            avatarUrl = state.currentAvatarUrl,
                            localUri = state.pendingAvatarUri,
                            displayName = state.displayName.ifBlank { state.username },
                            size = 60.dp
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Foto Profil",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = DeepNavyText
                            )
                            Text(
                                text = "JPG atau PNG",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = DarkGray
                            )
                        }

                        OutlinedButton(
                            onClick = onChangePhotoClick,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.2.dp, PrimaryPeach),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = OffWhiteSurface,
                                contentColor = ProfileAccentBrown
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = null,
                                tint = ProfileAccentBrown,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ganti Foto",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }

                    // Nama Tampilan
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Nama Tampilan",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DeepNavyText
                        )
                        OutlinedTextField(
                            value = state.displayName,
                            onValueChange = onDisplayNameChange,
                            singleLine = true,
                            isError = state.displayNameError != null,
                            placeholder = {
                                Text(
                                    text = "Nama tampilan",
                                    fontFamily = InterFamily,
                                    fontSize = 14.5.sp,
                                    color = LightGray
                                )
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.5.sp,
                                color = DeepNavyText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = profileTextFieldColors(hasError = state.displayNameError != null),
                            modifier = Modifier.fillMaxWidth()
                        )
                        state.displayNameError?.let { error ->
                            Text(
                                text = error,
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = TertiaryTerracotta
                            )
                        }
                    }

                    // Username
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Username",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DeepNavyText
                        )
                        OutlinedTextField(
                            value = state.username,
                            onValueChange = onUsernameChange,
                            singleLine = true,
                            isError = state.usernameError != null,
                            prefix = {
                                Text(
                                    text = "@ ",
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = ProfileAccentBrown
                                )
                            },
                            placeholder = {
                                Text(
                                    text = "username",
                                    fontFamily = InterFamily,
                                    fontSize = 14.5.sp,
                                    color = LightGray
                                )
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.5.sp,
                                color = DeepNavyText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = profileTextFieldColors(hasError = state.usernameError != null),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = state.usernameError ?: "Huruf kecil, angka, titik, atau garis bawah.",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (state.usernameError != null) TertiaryTerracotta else DarkGray
                        )
                    }

                    // Bio
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Bio",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DeepNavyText
                        )
                        OutlinedTextField(
                            value = state.bio,
                            onValueChange = onBioChange,
                            minLines = 3,
                            maxLines = 5,
                            placeholder = {
                                Text(
                                    text = "Tulis bio singkat tentang minat bacamu...",
                                    fontFamily = InterFamily,
                                    fontSize = 14.5.sp,
                                    color = LightGray
                                )
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                                color = DeepNavyText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = profileTextFieldColors(hasError = false),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Ceritakan sedikit tentang dirimu.",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = DarkGray
                            )
                            Text(
                                text = "${state.bio.length}/${ProfileViewModel.BIO_MAX_LENGTH}",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = DarkGray
                            )
                        }
                    }

                    // Kutipan Favorit
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Kutipan Favorit",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DeepNavyText
                        )
                        OutlinedTextField(
                            value = state.favoriteQuote,
                            onValueChange = onFavoriteQuoteChange,
                            minLines = 2,
                            maxLines = 4,
                            placeholder = {
                                Text(
                                    text = "Tambahkan kutipan favoritmu...",
                                    fontFamily = InterFamily,
                                    fontSize = 14.5.sp,
                                    color = LightGray
                                )
                            },
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                                color = DeepNavyText
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = profileTextFieldColors(hasError = false),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Opsional",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = DarkGray
                            )
                            Text(
                                text = "${state.favoriteQuote.length}/${ProfileViewModel.QUOTE_MAX_LENGTH}",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = DarkGray
                            )
                        }
                    }
                }
            }

            // Card 2: Buku Favorit
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = OffWhiteSurface,
                border = BorderStroke(1.dp, ProfileCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Buku Favorit",
                            fontFamily = IbmPlexSerifFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = DeepNavyText
                        )

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ProfileBadgeBackground
                        ) {
                            Text(
                                text = "${state.selectedFavorites.size} / ${ProfileViewModel.MAX_FAVORITE_BOOKS}",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ProfileAccentBrown,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Pilih hingga ${ProfileViewModel.MAX_FAVORITE_BOOKS} buku untuk ditampilkan di profil.",
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = DarkGray
                    )

                    state.selectedFavorites.forEach { book ->
                        FavoriteBookDraftRow(
                            book = book,
                            onRemove = { onRemoveFavorite(book.id) }
                        )
                    }

                    OutlinedButton(
                        onClick = onAddFavoriteBookClick,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.2.dp, PrimaryPeach),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = OffWhiteSurface,
                            contentColor = ProfileAccentBrown
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = ProfileAccentBrown,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tambah Buku",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            state.formError?.let { error ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ProfileRemoveBg,
                    border = BorderStroke(1.dp, ProfileRemoveBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = error,
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = TertiaryTerracotta,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FavoriteBookDraftRow(
    book: CatalogBookOption,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ProfileInnerSurface,
        border = BorderStroke(1.dp, ProfileCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileBookCover(
                coverUrl = book.coverUrl,
                title = book.title,
                width = 38.dp,
                height = 52.dp,
                cornerRadius = 6.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = book.title,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = DeepNavyText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = DarkGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = onRemove,
                shape = CircleShape,
                color = ProfileRemoveBg,
                border = BorderStroke(1.dp, ProfileRemoveBorder),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus ${book.title}",
                        tint = TertiaryTerracotta,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun profileTextFieldColors(hasError: Boolean) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ProfileInnerSurface,
    unfocusedContainerColor = ProfileInnerSurface,
    errorContainerColor = ProfileInnerSurface,
    focusedBorderColor = if (hasError) TertiaryTerracotta else PrimaryPeach,
    unfocusedBorderColor = if (hasError) TertiaryTerracotta else ProfileInputBorder,
    errorBorderColor = TertiaryTerracotta,
    cursorColor = ProfileAccentBrown
)

@Preview(name = "Edit Profil", showBackground = true, widthDp = 390, heightDp = 1100)
@Composable
private fun EditProfilePreview() {
    MarginaliaTheme {
        EditProfileContent(
            state = EditProfileUiState(
                displayName = "Raka Pratama",
                username = "raka",
                bio = "Pembaca fiksi sastra & esai pesisir. Gemar mengumpulkan arsip lama dan catatan tepi.",
                favoriteQuote = "Buku yang baik selalu menyisakan ruang untuk dibaca kembali.",
                selectedFavorites = ProfileDummyData.catalogSample.take(4)
            )
        )
    }
}
