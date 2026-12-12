package com.example.marginalia.data.repository

import com.example.marginalia.BuildConfig
import com.example.marginalia.data.model.BookGenre
import com.example.marginalia.data.model.Profile
import com.example.marginalia.data.remote.SupabaseClientProvider
import com.example.marginalia.ui.book.BookItem
import com.example.marginalia.ui.book.ReadingListStatus
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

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
        Result.success(getReadingListEntries().getOrThrow().map { it.bookId }.toSet())
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun getReadingListEntries(): Result<List<ReadingListEntry>> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: return Result.success(emptyList())
        val entries = supabase.from("reading_list")
            .select { filter { eq("user_id", userId) } }
            .decodeList<ReadingListRecord>()
            .map { ReadingListEntry(it.bookId, it.status, it.isFavorite, it.updatedAt) }
        Result.success(entries)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun setReadingListFavorite(bookId: String, isFavorite: Boolean): Result<Unit> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Silakan masuk untuk mengubah favorit.")
        supabase.from("reading_list").update(ReadingListFavoriteUpdate(isFavorite)) {
            filter {
                eq("user_id", userId)
                eq("book_id", bookId)
            }
        }
        Result.success(Unit)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun setReadingListStatus(bookId: String, status: ReadingListStatus): Result<Unit> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Silakan masuk untuk mengubah status rak.")
        val existingEntry = supabase.from("reading_list")
            .select {
                filter {
                    eq("user_id", userId)
                    eq("book_id", bookId)
                }
            }
            .decodeSingleOrNull<ReadingListRecord>()

        if (existingEntry == null) {
            supabase.from("reading_list").insert(
                NewReadingListEntry(
                    userId = userId,
                    bookId = bookId,
                    status = status.databaseValue,
                )
            )
        } else {
            supabase.from("reading_list").update(ReadingListStatusUpdate(status.databaseValue)) {
                filter {
                    eq("user_id", userId)
                    eq("book_id", bookId)
                }
            }
        }
        Result.success(Unit)
    } catch (error: Exception) {
        Result.failure(error)
    }

    suspend fun removeFromReadingList(bookId: String): Result<Unit> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Silakan masuk untuk mengubah rak buku.")
        supabase.from("reading_list").delete {
            filter {
                eq("user_id", userId)
                eq("book_id", bookId)
            }
        }
        Result.success(Unit)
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
        coverBytes: ByteArray? = null,
        coverContentType: String? = null,
    ): Result<Unit> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Silakan masuk dengan akun admin terlebih dahulu.")
        val profile = supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<Profile>()
        check(profile?.role == "admin") { "Hanya admin yang dapat mengelola buku." }
        require((coverBytes == null) == (coverContentType == null)) {
            "Data cover tidak lengkap."
        }
        require(bookId != null || coverBytes != null) { "Cover wajib dipilih untuk buku baru." }

        val uploadedCoverUrl = if (coverBytes != null) {
            val mimeType = requireNotNull(coverContentType)
            require(mimeType.startsWith("image/")) { "File cover harus berupa gambar." }
            val extension = mimeType.substringAfter('/').substringBefore('+')
                .filter { it.isLetterOrDigit() || it == '-' }
                .ifBlank { "img" }
            val storagePath = "books/${UUID.randomUUID()}.$extension"
            val bucket = supabase.storage.from("book-covers")
            bucket.upload(path = storagePath, data = coverBytes) {
                upsert = false
                contentType = ContentType.parse(mimeType)
            }
            bucket.publicUrl(storagePath)
        } else {
            null
        }

        if (bookId == null) {
            supabase.from("books").insert(
                NewBookRecord(
                    title = title.trim(),
                    author = author.trim(),
                    synopsis = synopsis.trim().ifEmpty { null },
                    coverUrl = requireNotNull(uploadedCoverUrl),
                    genres = genres,
                    publishedYear = publishedYear,
                    pageCount = pageCount,
                    createdBy = userId,
                )
            )
        } else if (uploadedCoverUrl == null) {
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
        } else {
            supabase.from("books").update(
                BookUpdateWithCoverRecord(
                    title = title.trim(),
                    author = author.trim(),
                    synopsis = synopsis.trim().ifEmpty { null },
                    coverUrl = uploadedCoverUrl,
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

data class ReadingListEntry(
    val bookId: String,
    val status: String,
    val isFavorite: Boolean,
    val updatedAt: String,
)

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
    genres = genres.mapNotNull(BookGenre::fromDatabase).distinct(),
    excerpt = synopsis.orEmpty().take(180),
    rating = null,
    reviewCount = null,
    threadCount = null,
    pageCount = pageCount ?: 0,
    publishYear = publishedYear ?: 0,
    synopsis = synopsis.orEmpty(),
    coverUrl = coverUrl?.let(::normalizeBookCoverUrl),
    createdAt = createdAt,
)

private fun normalizeBookCoverUrl(rawUrl: String): String {
    val url = rawUrl.trim()
    if (url.startsWith("http://") || url.startsWith("https://")) return url

    val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
    val path = url.trimStart('/')
        .removePrefix("book-covers/")
        .removePrefix("storage/v1/object/public/book-covers/")

    return if (path.isBlank()) {
        ""
    } else {
        "$baseUrl/storage/v1/object/public/book-covers/$path"
    }
}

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
private data class ReadingListFavoriteUpdate(
    @SerialName("is_favorite") val isFavorite: Boolean,
)

@Serializable
private data class ReadingListStatusUpdate(
    val status: String,
)

@Serializable
private data class NewReadingListEntry(
    @SerialName("user_id") val userId: String,
    @SerialName("book_id") val bookId: String,
    val status: String,
)

@Serializable
private data class NewBookRecord(
    val title: String,
    val author: String,
    val synopsis: String?,
    @SerialName("cover_url") val coverUrl: String,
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

@Serializable
private data class BookUpdateWithCoverRecord(
    val title: String,
    val author: String,
    val synopsis: String?,
    @SerialName("cover_url") val coverUrl: String,
    val genres: List<String>,
    @SerialName("published_year") val publishedYear: Int?,
    @SerialName("page_count") val pageCount: Int?
)
