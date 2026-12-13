package com.example.marginalia.ui.book

import com.example.marginalia.data.model.BookGenre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ReadingListStatusTest {
    @Test
    fun mapsPersistedStatusesToShelfChoices() {
        val statuses = mapOf(
            "plan_to_read" to ReadingListStatus.WANT_TO_READ,
            "reading" to ReadingListStatus.READING,
            "completed" to ReadingListStatus.FINISHED,
            "dropped" to ReadingListStatus.PAUSED,
        )

        statuses.forEach { (databaseValue, status) ->
            assertEquals(status, ReadingListStatus.fromDatabase(databaseValue))
            assertEquals(databaseValue, status.databaseValue)
        }
    }

    @Test
    fun unknownStatusDoesNotBecomeAValidShelfChoice() {
        assertNull(ReadingListStatus.fromDatabase("archived"))
    }

    @Test
    fun clearingReadingListPreservesCatalogAndBookDetails() {
        val book = BookItem(
            id = "book-1",
            title = "Catatan Kota",
            author = "Nadia",
            genres = emptyList<BookGenre>(),
            excerpt = "",
            rating = null,
            reviewCount = null,
            threadCount = null,
        )
        val listState = BookListUiState(
            catalogBooks = listOf(book),
            readingListBooks = listOf(book),
            readingListItems = listOf(ReadingListBook(book, ReadingListStatus.READING, isFavorite = true)),
            isCatalogLoading = false,
            isReadingListLoading = true,
            readingListError = "failed",
        ).withoutReadingList()
        val detailState = BookDetailUiState(
            book = book,
            isInReadingList = true,
            readingListStatus = ReadingListStatus.READING,
            isFavorite = true,
        ).withoutReadingList()

        assertEquals(listOf(book), listState.catalogBooks)
        assertEquals(emptyList<BookItem>(), listState.readingListBooks)
        assertEquals(emptyList<ReadingListBook>(), listState.readingListItems)
        assertFalse(listState.isReadingListLoading)
        assertNull(listState.readingListError)
        assertEquals(book, detailState.book)
        assertFalse(detailState.isInReadingList)
        assertNull(detailState.readingListStatus)
        assertFalse(detailState.isFavorite)
    }
}
