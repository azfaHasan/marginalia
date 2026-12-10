package com.example.marginalia.data.repository

import com.example.marginalia.data.model.CatalogBookOption
import com.example.marginalia.data.model.Profile
import com.example.marginalia.data.model.ProfileBookItem
import com.example.marginalia.data.model.ProfileReadingStats
import com.example.marginalia.data.model.ProfileReviewItem
import com.example.marginalia.data.model.ProfileShowcaseData
import com.example.marginalia.data.model.ProfileThreadItem
import com.example.marginalia.data.remote.SupabaseClientProvider
import com.example.marginalia.ui.book.ReadingListStatus
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class ProfileRepository {
    private val supabase = SupabaseClientProvider.client

    fun getCurrentUserId(): String? = supabase.auth.currentUserOrNull()?.id

    suspend fun getProfileShowcase(targetUserId: String? = null): Result<ProfileShowcaseData> = try {
        val userId = targetUserId ?: getCurrentUserId()
            ?: error("Silakan masuk untuk melihat profil.")

        val profile = supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<Profile>()
            ?: error("Profil pengguna tidak ditemukan.")

        val (readingEntries, reviewRecords, threadRecords) = coroutineScope {
            val readingDeferred = async {
                supabase.from("reading_list")
                    .select { filter { eq("user_id", userId) } }
                    .decodeList<ProfileReadingListRecord>()
            }
            val reviewsDeferred = async {
                supabase.from("reviews")
                    .select { filter { eq("user_id", userId) } }
                    .decodeList<ProfileReviewRecord>()
            }
            val threadsDeferred = async {
                supabase.from("threads")
                    .select { filter { eq("user_id", userId) } }
                    .decodeList<ProfileThreadRecord>()
            }
            Triple(
                readingDeferred.await(),
                reviewsDeferred.await(),
                threadsDeferred.await()
            )
        }

        val allBookIds = buildSet {
            readingEntries.forEach { add(it.bookId) }
            reviewRecords.forEach { add(it.bookId) }
            threadRecords.forEach { record -> record.bookId?.let(::add) }
        }.toList()

        val bookSummaries = if (allBookIds.isNotEmpty()) {
            supabase.from("books")
                .select(Columns.list("id", "title", "author", "cover_url")) {
                    filter { isIn("id", allBookIds) }
                }
                .decodeList<ProfileBookSummaryRecord>()
                .associateBy { it.id }
        } else {
            emptyMap()
        }

        val showcase = buildProfileShowcaseData(
            profile = profile,
            readingEntries = readingEntries,
            reviewRecords = reviewRecords,
            threadRecords = threadRecords,
            bookSummaries = bookSummaries
        )
        Result.success(showcase)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun getAllCatalogBooks(): Result<List<CatalogBookOption>> = try {
        val books = supabase.from("books")
            .select(Columns.list("id", "title", "author", "cover_url"))
            .decodeList<ProfileBookSummaryRecord>()
            .sortedBy { it.title.lowercase() }
            .map {
                CatalogBookOption(
                    id = it.id,
                    title = it.title,
                    author = it.author,
                    coverUrl = it.coverUrl
                )
            }
        Result.success(books)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun updateProfileAndFavorites(
        displayName: String,
        username: String,
        bio: String?,
        favoriteQuote: String?,
        avatarBytes: ByteArray?,
        selectedFavoriteBookIds: List<String>
    ): Result<Profile> = try {
        val userId = getCurrentUserId()
            ?: error("Sesi login tidak ditemukan. Silakan masuk kembali.")

        val cleanUsername = username.trim().lowercase()
        val cleanDisplayName = displayName.trim().ifEmpty { null }
        val cleanBio = bio?.trim()?.ifEmpty { null }
        val cleanQuote = favoriteQuote?.trim()?.ifEmpty { null }

        val conflictingUsers = supabase.from("profiles")
            .select(Columns.list("id")) {
                filter {
                    eq("username", cleanUsername)
                    neq("id", userId)
                }
            }
            .decodeList<ProfileIdOnly>()
        if (conflictingUsers.isNotEmpty()) {
            error("Username @$cleanUsername sudah digunakan.")
        }

        val uploadedAvatarUrl = if (avatarBytes != null) {
            val storagePath = "$userId/avatar_${System.currentTimeMillis()}.jpg"
            val bucket = supabase.storage.from("avatars")
            bucket.upload(path = storagePath, data = avatarBytes) {
                upsert = false
                contentType = ContentType.Image.JPEG
            }
            bucket.publicUrl(storagePath)
        } else {
            null
        }

        if (uploadedAvatarUrl != null) {
            supabase.from("profiles").update(
                ProfileWithAvatarUpdatePayload(
                    username = cleanUsername,
                    displayName = cleanDisplayName,
                    bio = cleanBio,
                    favoriteQuote = cleanQuote,
                    avatarUrl = uploadedAvatarUrl
                )
            ) {
                filter { eq("id", userId) }
            }
        } else {
            supabase.from("profiles").update(
                ProfileUpdatePayload(
                    username = cleanUsername,
                    displayName = cleanDisplayName,
                    bio = cleanBio,
                    favoriteQuote = cleanQuote
                )
            ) {
                filter { eq("id", userId) }
            }
        }

        val targetFavoriteIds = selectedFavoriteBookIds.distinct().take(MAX_FAVORITE_BOOKS)
        val existingEntries = supabase.from("reading_list")
            .select { filter { eq("user_id", userId) } }
            .decodeList<ProfileReadingListRecord>()

        val existingByBookId = existingEntries.associateBy { it.bookId }
        val toUnfavorite = existingEntries
            .filter { it.isFavorite && it.bookId !in targetFavoriteIds }
            .map { it.bookId }
        val toMarkFavorite = existingEntries
            .filter { !it.isFavorite && it.bookId in targetFavoriteIds }
            .map { it.bookId }
        val toInsertFavorite = targetFavoriteIds.filter { it !in existingByBookId }

        if (toUnfavorite.isNotEmpty()) {
            supabase.from("reading_list").update(FavoriteFlagUpdatePayload(false)) {
                filter {
                    eq("user_id", userId)
                    isIn("book_id", toUnfavorite)
                }
            }
        }
        if (toMarkFavorite.isNotEmpty()) {
            supabase.from("reading_list").update(FavoriteFlagUpdatePayload(true)) {
                filter {
                    eq("user_id", userId)
                    isIn("book_id", toMarkFavorite)
                }
            }
        }
        if (toInsertFavorite.isNotEmpty()) {
            supabase.from("reading_list").insert(
                toInsertFavorite.map { bookId ->
                    NewFavoriteReadingListPayload(
                        userId = userId,
                        bookId = bookId,
                        status = ReadingListStatus.WANT_TO_READ.databaseValue,
                        isFavorite = true
                    )
                }
            )
        }

        val updatedProfile = supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<Profile>()
            ?: error("Gagal memuat ulang profil setelah pembaruan.")

        Result.success(updatedProfile)
    } catch (error: Exception) {
        Result.failure(error)
    }

    companion object {
        const val MAX_FAVORITE_BOOKS = 6
    }
}

internal fun buildProfileShowcaseData(
    profile: Profile,
    readingEntries: List<ProfileReadingListRecord>,
    reviewRecords: List<ProfileReviewRecord>,
    threadRecords: List<ProfileThreadRecord>,
    bookSummaries: Map<String, ProfileBookSummaryRecord>
): ProfileShowcaseData {
    val shelfBooks = readingEntries
        .sortedByDescending { it.updatedAt }
        .map { entry ->
            val book = bookSummaries[entry.bookId]
            ProfileBookItem(
                bookId = entry.bookId,
                title = book?.title ?: "Buku",
                author = book?.author ?: "Penulis tidak diketahui",
                coverUrl = book?.coverUrl,
                status = ReadingListStatus.fromDatabase(entry.status),
                isFavorite = entry.isFavorite,
                updatedAt = entry.updatedAt
            )
        }

    val favoriteBooks = shelfBooks
        .filter { it.isFavorite }
        .take(ProfileRepository.MAX_FAVORITE_BOOKS)

    val reviews = reviewRecords
        .sortedByDescending { it.createdAt }
        .map { review ->
            ProfileReviewItem(
                id = review.id,
                bookId = review.bookId,
                bookTitle = bookSummaries[review.bookId]?.title ?: "Buku",
                rating = review.rating,
                content = review.content,
                createdAt = review.createdAt,
                updatedAt = review.updatedAt
            )
        }

    val threads = threadRecords
        .sortedByDescending { it.createdAt }
        .map { thread ->
            ProfileThreadItem(
                id = thread.id,
                bookId = thread.bookId,
                bookTitle = thread.bookId?.let { id -> bookSummaries[id]?.title },
                title = thread.title,
                body = thread.body,
                voteScore = thread.voteScore,
                commentCount = thread.commentCount,
                createdAt = thread.createdAt
            )
        }

    val stats = ProfileReadingStats(
        completedCount = shelfBooks.count { it.status == ReadingListStatus.FINISHED },
        readingCount = shelfBooks.count { it.status == ReadingListStatus.READING },
        planToReadCount = shelfBooks.count { it.status == ReadingListStatus.WANT_TO_READ },
        droppedCount = shelfBooks.count { it.status == ReadingListStatus.PAUSED },
        reviewCount = reviews.size,
        threadCount = threads.size
    )

    return ProfileShowcaseData(
        profile = profile,
        stats = stats,
        favoriteBooks = favoriteBooks,
        shelfBooks = shelfBooks,
        reviews = reviews,
        threads = threads
    )
}

@Serializable
internal data class ProfileReadingListRecord(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("book_id") val bookId: String,
    val status: String,
    @SerialName("is_favorite") val isFavorite: Boolean = false,
    @SerialName("updated_at") val updatedAt: String = ""
)

@Serializable
internal data class ProfileReviewRecord(
    val id: String,
    @SerialName("user_id") val userId: String = "",
    @SerialName("book_id") val bookId: String,
    val rating: Int,
    val content: String,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
internal data class ProfileThreadRecord(
    val id: String,
    @SerialName("user_id") val userId: String = "",
    @SerialName("book_id") val bookId: String? = null,
    val title: String,
    val body: String,
    @SerialName("vote_score") val voteScore: Int = 0,
    @SerialName("comment_count") val commentCount: Int = 0,
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
internal data class ProfileBookSummaryRecord(
    val id: String,
    val title: String,
    val author: String,
    @SerialName("cover_url") val coverUrl: String? = null
)

@Serializable
private data class ProfileIdOnly(
    val id: String
)

@Serializable
private data class ProfileUpdatePayload(
    val username: String,
    @SerialName("display_name") val displayName: String?,
    val bio: String?,
    @SerialName("favorite_quote") val favoriteQuote: String?
)

@Serializable
private data class ProfileWithAvatarUpdatePayload(
    val username: String,
    @SerialName("display_name") val displayName: String?,
    val bio: String?,
    @SerialName("favorite_quote") val favoriteQuote: String?,
    @SerialName("avatar_url") val avatarUrl: String
)

@Serializable
private data class FavoriteFlagUpdatePayload(
    @SerialName("is_favorite") val isFavorite: Boolean
)

@Serializable
private data class NewFavoriteReadingListPayload(
    @SerialName("user_id") val userId: String,
    @SerialName("book_id") val bookId: String,
    val status: String,
    @SerialName("is_favorite") val isFavorite: Boolean
)
