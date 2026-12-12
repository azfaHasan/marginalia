package com.example.marginalia.data.repository

import com.example.marginalia.data.model.*
import com.example.marginalia.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class ThreadRepository {
    private val supabase = SupabaseClientProvider.client

    fun getCurrentUserId(): String? = supabase.auth.currentUserOrNull()?.id

    suspend fun getThreads(): Result<List<ThreadItem>> {
        return try {
            val rawThreads = supabase.from("threads")
                .select(
                    Columns.raw(
                        "id, user_id, book_id, title, body, vote_score, comment_count, last_activity_at, created_at, " +
                                "books(id, title, genres), profiles(id, username, display_name, avatar_url)"
                    )
                ) {
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<ThreadItem>()

            val userId = getCurrentUserId()
            if (userId == null) {
                Result.success(rawThreads)
            } else {
                val userVotes = supabase.from("thread_votes")
                    .select { filter { eq("user_id", userId) } }
                    .decodeList<ThreadVoteDto>()
                    .associateBy({ it.threadId }, { it.voteType })

                val enriched = rawThreads.map { thread ->
                    thread.copy(userVote = userVotes[thread.id] ?: 0)
                }
                Result.success(enriched)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getFollowedThreadIds(): Set<String> {
        val userId = getCurrentUserId() ?: return emptySet()
        return try {
            supabase.from("thread_follows")
                .select { filter { eq("user_id", userId) } }
                .decodeList<ThreadFollowDto>()
                .map { it.threadId }
                .toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    suspend fun toggleFollowThread(threadId: String, currentlyFollowing: Boolean): Result<Unit> {
        val currentUserId = getCurrentUserId()
            ?: return Result.failure(IllegalStateException("Silakan masuk untuk mengikuti thread"))

        return try {
            if (currentlyFollowing) {
                supabase.from("thread_follows").delete {
                    filter {
                        eq("thread_id", threadId)
                        eq("user_id", currentUserId)
                    }
                }
            } else {
                supabase.from("thread_follows").upsert(
                    ThreadFollowDto(
                        threadId = threadId,
                        userId = currentUserId
                    )
                ) {
                    onConflict = "thread_id,user_id"
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBooksForSelection(): Result<List<ThreadBookSummary>> {
        return try {
            val books = supabase.from("books")
                .select(Columns.raw("id, title, genres")) {
                    order("title", Order.ASCENDING)
                }
                .decodeList<ThreadBookSummary>()
            Result.success(books)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createThread(
        title: String,
        body: String,
        bookId: String?
    ): Result<Unit> {
        val currentUserId = getCurrentUserId()
            ?: return Result.failure(IllegalStateException("Silakan masuk terlebih dahulu untuk membuat thread"))

        return try {
            val payload = CreateOrUpdateThreadPayload(
                userId = currentUserId,
                bookId = bookId,
                title = title.trim(),
                body = body.trim()
            )
            supabase.from("threads").insert(payload)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateThread(
        threadId: String,
        title: String,
        body: String,
        bookId: String?
    ): Result<Unit> {
        return try {
            supabase.from("threads").update(
                {
                    set("title", title.trim())
                    set("body", body.trim())
                    set("book_id", bookId)
                }
            ) {
                filter { eq("id", threadId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteThread(threadId: String): Result<Unit> {
        return try {
            supabase.from("threads").delete {
                filter { eq("id", threadId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleVote(threadId: String, targetVote: Int, currentVote: Int): Result<Unit> {
        val currentUserId = getCurrentUserId()
            ?: return Result.failure(IllegalStateException("Silakan masuk untuk memberikan vote"))

        return try {
            if (currentVote == targetVote) {
                supabase.from("thread_votes").delete {
                    filter {
                        eq("thread_id", threadId)
                        eq("user_id", currentUserId)
                    }
                }
            } else {
                supabase.from("thread_votes").upsert(
                    ThreadVoteDto(
                        threadId = threadId,
                        userId = currentUserId,
                        voteType = targetVote
                    )
                ) {
                    onConflict = "thread_id,user_id"
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mengambil seluruh komentar pada satu thread secara kronologis (lama ke baru)
     * agar komentar utama dan balasannya dapat dikelompokkan ke dalam frame masing-masing.
     */
    suspend fun getThreadComments(threadId: String): Result<List<ThreadCommentItem>> {
        return try {
            val comments = supabase.from("thread_comments")
                .select(
                    Columns.raw(
                        "id, thread_id, user_id, content, created_at, " +
                                "profiles(id, username, display_name, avatar_url)"
                    )
                ) {
                    filter { eq("thread_id", threadId) }
                    order("created_at", Order.ASCENDING)
                }
                .decodeList<ThreadCommentItem>()
            Result.success(comments)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addThreadComment(threadId: String, content: String): Result<Unit> {
        val currentUserId = getCurrentUserId()
            ?: return Result.failure(IllegalStateException("Silakan masuk untuk mengirim komentar"))

        return try {
            supabase.from("thread_comments").insert(
                CreateCommentPayload(
                    threadId = threadId,
                    userId = currentUserId,
                    content = content.trim()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteThreadComment(commentId: String): Result<Unit> {
        return try {
            supabase.from("thread_comments").delete {
                filter { eq("id", commentId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}