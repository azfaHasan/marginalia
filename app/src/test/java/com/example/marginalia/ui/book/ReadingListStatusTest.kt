package com.example.marginalia.ui.book

import org.junit.Assert.assertEquals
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
}
