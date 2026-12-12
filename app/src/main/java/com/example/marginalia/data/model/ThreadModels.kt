package com.example.marginalia.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class ThreadBookSummary(
    val id: String,
    val title: String,
    val genres: List<String> = emptyList()
) {
    val genreLabels: List<String>
        get() = genres.map { raw ->
            BookGenre.entries.find {
                it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true)
            }?.label ?: raw
        }

    val formattedGenres: String
        get() = genreLabels.joinToString(", ").ifBlank { "-" }
}

@Serializable
data class ThreadAuthorSummary(
    val id: String,
    val username: String,
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null
)

@Serializable
data class ThreadItem(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("book_id") val bookId: String? = null,
    val title: String,
    val body: String,
    @SerialName("vote_score") val voteScore: Int = 0,
    @SerialName("comment_count") val commentCount: Int = 0,
    @SerialName("last_activity_at") val lastActivityAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    val books: ThreadBookSummary? = null,
    val profiles: ThreadAuthorSummary? = null,
    @Transient val userVote: Int = 0
)

@Serializable
data class ThreadCommentItem(
    val id: String,
    @SerialName("thread_id") val threadId: String,
    @SerialName("user_id") val userId: String,
    val content: String,
    @SerialName("created_at") val createdAt: String? = null,
    val profiles: ThreadAuthorSummary? = null
)

/**
 * Mengelompokkan 1 komentar utama beserta seluruh balasannya ke dalam 1 frame kartu.
 */
data class CommentGroup(
    val mainComment: ThreadCommentItem,
    val replies: List<ThreadCommentItem> = emptyList()
)

@Serializable
data class CreateCommentPayload(
    @SerialName("thread_id") val threadId: String,
    @SerialName("user_id") val userId: String,
    val content: String
)

@Serializable
data class ThreadVoteDto(
    @SerialName("thread_id") val threadId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("vote_type") val voteType: Int
)

@Serializable
data class ThreadFollowDto(
    @SerialName("thread_id") val threadId: String,
    @SerialName("user_id") val userId: String
)

@Serializable
data class CreateOrUpdateThreadPayload(
    @SerialName("user_id") val userId: String? = null,
    @SerialName("book_id") val bookId: String? = null,
    val title: String,
    val body: String
)

enum class ThreadFilterCategory(val label: String) {
    Top("Top"),
    Terbaru("Terbaru"),
    Ramai("Ramai"),
    Diikuti("Diikuti")
}