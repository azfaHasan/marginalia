package com.example.marginalia.data.repository

import com.example.marginalia.data.model.Profile
import com.example.marginalia.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

class BookRepository {
    private val supabase = SupabaseClientProvider.client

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
        coverUrl: String,
        genres: List<String>,
        publishedYear: Int?,
        pageCount: Int?,
        coverImage: ByteArray?,
        coverExtension: String?,
    ): Result<Unit> = try {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Silakan masuk dengan akun admin terlebih dahulu.")
        val profile = supabase.from("profiles")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<Profile>()
        check(profile?.role == "admin") { "Hanya admin yang dapat mengelola buku." }

        val resolvedCoverUrl = if (coverImage != null) {
            val extension = coverExtension ?: error("Format sampul tidak didukung.")
            val path = "books/${UUID.randomUUID()}.$extension"
            supabase.storage.from("book-covers").upload(path, coverImage)
            supabase.storage.from("book-covers").publicUrl(path)
        } else {
            coverUrl.trim().ifEmpty { null }
        }

        if (bookId == null) {
            supabase.from("books").insert(
                NewBookRecord(
                    title = title.trim(),
                    author = author.trim(),
                    synopsis = synopsis.trim().ifEmpty { null },
                    coverUrl = resolvedCoverUrl,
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
                    coverUrl = resolvedCoverUrl,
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
private data class NewBookRecord(
    val title: String,
    val author: String,
    val synopsis: String?,
    @SerialName("cover_url") val coverUrl: String?,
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
    @SerialName("cover_url") val coverUrl: String?,
    val genres: List<String>,
    @SerialName("published_year") val publishedYear: Int?,
    @SerialName("page_count") val pageCount: Int?
)
