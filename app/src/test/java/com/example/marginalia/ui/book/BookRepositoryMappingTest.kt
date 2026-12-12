package com.example.marginalia.ui.book

import com.example.marginalia.data.model.BookGenre
import com.example.marginalia.data.repository.BookRecord
import com.example.marginalia.data.repository.toBookItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookRepositoryMappingTest {
    @Test
    fun mapsDatabaseBookWithoutInventingAggregateMetrics() {
        val book = BookRecord(
            id = "b7f1f332-71ae-4cee-b34f-0c1ba9c4176d",
            title = "Catatan Kota",
            author = "Nadia",
            synopsis = "Catatan tentang kehidupan kota.",
            coverUrl = "https://example.test/cover.jpg",
            genres = listOf("Esai", "Sejarah"),
            publishedYear = 2024,
            pageCount = 180,
            createdAt = "2026-12-01T10:00:00Z",
        ).toBookItem()

        assertEquals("b7f1f332-71ae-4cee-b34f-0c1ba9c4176d", book.id)
        assertEquals("Catatan tentang kehidupan kota.", book.synopsis)
        assertEquals("Catatan tentang kehidupan kota.", book.excerpt)
        assertEquals(listOf(BookGenre.POETRY_ESSAYS, BookGenre.HISTORY), book.genres)
        assertEquals("https://example.test/cover.jpg", book.coverUrl)
        assertEquals("2026-12-01T10:00:00Z", book.createdAt)
        assertNull(book.rating)
        assertNull(book.reviewCount)
        assertNull(book.threadCount)
    }

    @Test
    fun searchMatchesCatalogByTitleAuthorOrGenreIgnoringCase() {
        val book = BookItem(
            id = "book-uuid",
            title = "Catatan Kota",
            author = "Nadia Kusuma",
            genres = listOf(BookGenre.POETRY_ESSAYS),
            excerpt = "",
            rating = null,
            reviewCount = null,
            threadCount = null,
        )

        assertEquals(listOf(book), BookListUiState(searchQuery = "  NADIA ", catalogBooks = listOf(book)).searchResults)
        assertEquals(listOf(book), BookListUiState(searchQuery = "esai", catalogBooks = listOf(book)).searchResults)
        assertEquals(emptyList<BookItem>(), BookListUiState(catalogBooks = listOf(book)).searchResults)
    }
}
