package com.example.marginalia.data.model

import com.example.marginalia.ui.book.ReadingListStatus

data class ProfileReadingStats(
    val completedCount: Int = 0,
    val readingCount: Int = 0,
    val planToReadCount: Int = 0,
    val droppedCount: Int = 0,
    val reviewCount: Int = 0,
    val threadCount: Int = 0
)

data class ProfileBookItem(
    val bookId: String,
    val title: String,
    val author: String,
    val coverUrl: String? = null,
    val status: ReadingListStatus? = null,
    val isFavorite: Boolean = false,
    val updatedAt: String? = null
)

data class ProfileReviewItem(
    val id: String,
    val bookId: String,
    val bookTitle: String,
    val rating: Int,
    val content: String,
    val createdAt: String,
    val updatedAt: String? = null
)

data class ProfileThreadItem(
    val id: String,
    val bookId: String? = null,
    val bookTitle: String? = null,
    val title: String,
    val body: String,
    val voteScore: Int = 0,
    val commentCount: Int = 0,
    val createdAt: String
)

data class ProfileShowcaseData(
    val profile: Profile,
    val stats: ProfileReadingStats,
    val favoriteBooks: List<ProfileBookItem>,
    val shelfBooks: List<ProfileBookItem>,
    val reviews: List<ProfileReviewItem>,
    val threads: List<ProfileThreadItem>
)

data class CatalogBookOption(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String? = null
)
