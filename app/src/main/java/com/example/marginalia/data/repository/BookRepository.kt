package com.example.marginalia.data.repository

import com.example.marginalia.data.model.Profile
import com.example.marginalia.data.remote.SupabaseClientProvider
import com.example.marginalia.ui.book.BookItem
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class BookRepository {
    private val supabase = SupabaseClientProvider.client

    suspend fun getBooks(): Result<List<BookItem>> = try {
        val books = supabase.from("books")
            .select()
            .decodeList<BookRecord>()
            .map { it.toBookItem() }
        Result.success(books)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun getReadingListBookIds(): Result<Set<String>> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: return Result.success(emptySet())
        val bookIds = supabase.from("reading_list")
            .select { filter { eq("user_id", userId) } }
            .decodeList<ReadingListRecord>()
            .map { it.bookId }
            .toSet()
        Result.success(bookIds)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun getBookById(bookId: String): Result<BookItem?> = try {
        val book = supabase.from("books")
            .select { filter { eq("id", bookId) } }
            .decodeSingleOrNull<BookRecord>()
            ?.toBookItem()
        Result.success(book)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun deleteBook(bookId: String): Result<Unit> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Silakan masuk dengan akun admin terlebih dahulu.")
        val profile = supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<Profile>()
        check(profile?.role == "admin") { "Hanya admin yang dapat mengelola buku." }

        supabase.from("books").delete {
            filter { eq("id", bookId) }
        }
        Result.success(Unit)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun saveBook(
        bookId: String?,
        title: String,
        author: String,
        synopsis: String,
        genres: List<String>,
        publishedYear: Int?,
        pageCount: Int?,
    ): Result<Unit> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Silakan masuk dengan akun admin terlebih dahulu.")
        val profile = supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<Profile>()
        check(profile?.role == "admin") { "Hanya admin yang dapat mengelola buku." }

        if (bookId == null) {
            supabase.from("books").insert(
                NewBookRecord(
                    title = title.trim(),
                    author = author.trim(),
                    synopsis = synopsis.trim().ifEmpty { null },
                    genres = genres,
                    publishedYear = publishedYear,
                    pageCount = pageCount,
                    createdBy = userId,
                )
            )
        } else {
            supabase.from("books").update(
                BookUpdateRecord(
                    title = title.trim(),
                    author = author.trim(),
                    synopsis = synopsis.trim().ifEmpty { null },
                    genres = genres,
                    publishedYear = publishedYear,
                    pageCount = pageCount
                )
            ) {
                filter { eq("id", bookId) }
            }
        }
        Result.success(Unit)
    } catch (error: Exception) {
        Result.failure(error)
    }
}

@Serializable
internal data class BookRecord(
    val id: String,
    val title: String,
    val author: String,
    val synopsis: String? = null,
    @SerialName("cover_url") val coverUrl: String? = null,
    val genres: List<String> = emptyList(),
    @SerialName("published_year") val publishedYear: Int? = null,
    @SerialName("page_count") val pageCount: Int? = null,
    @SerialName("created_by") val createdBy: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

internal fun BookRecord.toBookItem() = BookItem(
    id = id,
    title = title,
    author = author,
    genres = genres,
    excerpt = synopsis.orEmpty().take(180),
    rating = null,
    reviewCount = null,
    threadCount = null,
    pageCount = pageCount ?: 0,
    publishYear = publishedYear ?: 0,
    synopsis = synopsis.orEmpty(),
    coverUrl = coverUrl,
    createdAt = createdAt,
)

@Serializable
private data class ReadingListRecord(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("book_id") val bookId: String,
    val status: String,
    @SerialName("is_favorite") val isFavorite: Boolean,
    @SerialName("updated_at") val updatedAt: String,
)

@Serializable
private data class NewBookRecord(
    val title: String,
    val author: String,
    val synopsis: String?,
    val genres: List<String>,
    @SerialName("published_year") val publishedYear: Int?,
    @SerialName("page_count") val pageCount: Int?,
    @SerialName("created_by") val createdBy: String,
)

@Serializable
private data class BookUpdateRecord(
    val title: String,
    val author: String,
    val synopsis: String?,
    val genres: List<String>,
    @SerialName("published_year") val publishedYear: Int?,
    @SerialName("page_count") val pageCount: Int?
)
