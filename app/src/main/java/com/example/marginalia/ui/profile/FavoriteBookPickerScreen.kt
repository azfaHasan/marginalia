package com.example.marginalia.ui.profile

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
fun FavoriteBookPickerScreen(
    viewModel: ProfileViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onApplyClick: () -> Unit = {}
) {
    val editState by viewModel.editState.collectAsStateWithLifecycle()

    FavoriteBookPickerContent(
        state = editState,
        onBackClick = onBackClick,
        onSearchQueryChange = viewModel::onPickerSearchQueryChange,
        onClearSearch = { viewModel.onPickerSearchQueryChange("") },
        onToggleBook = viewModel::toggleDraftFavorite,
        onRetryLoadCatalog = viewModel::loadCatalogBooks,
        onApplyClick = {
            viewModel.applyFavoriteSelection()
            onApplyClick()
        }
    )
}

@Composable
fun FavoriteBookPickerContent(
    state: EditProfileUiState,
    onBackClick: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onToggleBook: (CatalogBookOption) -> Unit = {},
    onRetryLoadCatalog: () -> Unit = {},
    onApplyClick: () -> Unit = {}
) {
    val selectedIds = state.draftFavorites.map { it.id }.toSet()
    val filteredBooks = state.filteredCatalogBooks

    Scaffold(
        containerColor = SecondaryCream,
        bottomBar = {
            Surface(
                color = OffWhiteSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = ProfileCardBorder, thickness = 1.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Button(
                            onClick = onApplyClick,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ProfileActivePillColor,
                                contentColor = DeepNavyText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Terapkan Pilihan",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "picker_top_bar") {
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
                        text = "Pilih Buku Favorit",
                        fontFamily = IbmPlexSerifFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        color = DeepNavyText
                    )
                }
            }

            item(key = "picker_info_card") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = OffWhiteSurface,
                    border = BorderStroke(1.dp, ProfileCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${state.draftFavorites.size} dari ${ProfileViewModel.MAX_FAVORITE_BOOKS} buku dipilih",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = ProfileAccentBrown
                        )
                        Text(
                            text = "Ketuk buku untuk memilih atau membatalkan pilihan.",
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = DarkGray
                        )
                        state.pickerMessage?.let { message ->
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = message,
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = TertiaryTerracotta
                            )
                        }
                    }
                }
            }

            item(key = "picker_search_bar") {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = OffWhiteSurface,
                    border = BorderStroke(1.dp, ProfileInputBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ProfileAccentBrown,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (state.pickerSearchQuery.isEmpty()) {
                                Text(
                                    text = "Cari judul atau penulis",
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = DarkGray
                                )
                            }
                            BasicTextField(
                                value = state.pickerSearchQuery,
                                onValueChange = onSearchQueryChange,
                                singleLine = true,
                                cursorBrush = SolidColor(ProfileAccentBrown),
                                textStyle = TextStyle(
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = DeepNavyText
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (state.pickerSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = onClearSearch,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus pencarian",
                                    tint = DarkGray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            item(key = "picker_section_header") {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Katalog Buku",
                    fontFamily = IbmPlexSerifFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = DeepNavyText
                )
            }

            when {
                state.isCatalogLoading && state.catalogBooks.isEmpty() -> {
                    item(key = "picker_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryPeach)
                        }
                    }
                }

                state.catalogError != null && state.catalogBooks.isEmpty() -> {
                    item(key = "picker_error") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = OffWhiteSurface,
                            border = BorderStroke(1.dp, ProfileCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = state.catalogError,
                                    fontFamily = InterFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = TertiaryTerracotta,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = onRetryLoadCatalog,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ProfileActivePillColor,
                                        contentColor = DeepNavyText
                                    )
                                ) {
                                    Text(
                                        text = "Coba Lagi",
                                        fontFamily = InterFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                filteredBooks.isEmpty() -> {
                    item(key = "picker_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = OffWhiteSurface,
                            border = BorderStroke(1.dp, ProfileCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tidak ada buku yang cocok dengan pencarian.",
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = DarkGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                            )
                        }
                    }
                }

                else -> {
                    items(filteredBooks, key = { it.id }) { book ->
                        val isSelected = book.id in selectedIds
                        PickerBookItemCard(
                            book = book,
                            isSelected = isSelected,
                            onClick = { onToggleBook(book) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerBookItemCard(
    book: CatalogBookOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = OffWhiteSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) PrimaryPeach else ProfileCardBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileBookCover(
                coverUrl = book.coverUrl,
                title = book.title,
                width = 44.dp,
                height = 58.dp,
                cornerRadius = 8.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = book.title,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = DeepNavyText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = book.author,
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.5.sp,
                    color = DarkGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Checkbox(
                checked = isSelected,
                onCheckedChange = { onClick() },
                colors = CheckboxDefaults.colors(
                    checkedColor = ProfileAccentBrown,
                    uncheckedColor = DarkGray,
                    checkmarkColor = OffWhiteSurface
                )
            )
        }
    }
}

@Preview(name = "Pilih Buku Favorit", showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun FavoriteBookPickerPreview() {
    MarginaliaTheme {
        FavoriteBookPickerContent(
            state = EditProfileUiState(
                draftFavorites = ProfileDummyData.catalogSample.take(4),
                catalogBooks = ProfileDummyData.catalogSample
            )
        )
    }
}
