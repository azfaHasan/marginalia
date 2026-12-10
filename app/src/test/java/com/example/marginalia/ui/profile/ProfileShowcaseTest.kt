package com.example.marginalia.ui.profile

import com.example.marginalia.data.model.Profile
import com.example.marginalia.data.repository.ProfileBookSummaryRecord
import com.example.marginalia.data.repository.ProfileReadingListRecord
import com.example.marginalia.data.repository.ProfileReviewRecord
import com.example.marginalia.data.repository.ProfileThreadRecord
import com.example.marginalia.data.repository.buildProfileShowcaseData
import com.example.marginalia.ui.book.ReadingListStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class ProfileShowcaseTest {

    @Test
    fun `buildProfileShowcaseData computes stats favorites shelf reviews and threads`() {
        val profile = Profile(
            id = "u1",
            username = "raka",
            displayName = "Raka Pratama",
            bio = "Pembaca fiksi sastra.",
            favoriteQuote = "Buku yang baik selalu menyisakan ruang.",
            role = "client"
        )

        val readingList = (1..7).map { idx ->
            ProfileReadingListRecord(
                id = "rl$idx",
                userId = "u1",
                bookId = "b$idx",
                status = when (idx) {
                    1, 2 -> "completed"
                    3 -> "reading"
                    4, 5 -> "plan_to_read"
                    else -> "dropped"
                },
                isFavorite = true,
                updatedAt = "2026-12-0${idx}T10:00:00Z"
            )
        }

        val reviews = listOf(
            ProfileReviewRecord(
                id = "rev1",
                userId = "u1",
                bookId = "b1",
                rating = 5,
                content = "Sangat berkesan.",
                createdAt = "2026-12-09T10:00:00Z"
            ),
            ProfileReviewRecord(
                id = "rev2",
                userId = "u1",
                bookId = "b2",
                rating = 4,
                content = "Menarik.",
                createdAt = "2026-12-10T10:00:00Z"
            )
        )

        val threads = listOf(
            ProfileThreadRecord(
                id = "th1",
                userId = "u1",
                bookId = "b1",
                title = "Diskusi Bab 3",
                body = "Bagaimana pendapat kalian?",
                commentCount = 12,
                createdAt = "2026-12-08T10:00:00Z"
            ),
            ProfileThreadRecord(
                id = "th2",
                userId = "u1",
                bookId = null,
                title = "Rekomendasi Buku Akhir Tahun",
                body = "Bagikan daftar bacaan kalian.",
                commentCount = 4,
                createdAt = "2026-12-10T12:00:00Z"
            )
        )

        val books = (1..7).associate { idx ->
            "b$idx" to ProfileBookSummaryRecord(
                id = "b$idx",
                title = "Buku $idx",
                author = "Penulis $idx"
            )
        }

        val showcase = buildProfileShowcaseData(
            profile = profile,
            readingEntries = readingList,
            reviewRecords = reviews,
            threadRecords = threads,
            bookSummaries = books
        )

        assertEquals(2, showcase.stats.completedCount)
        assertEquals(1, showcase.stats.readingCount)
        assertEquals(2, showcase.stats.planToReadCount)
        assertEquals(2, showcase.stats.droppedCount)
        assertEquals(2, showcase.stats.reviewCount)
        assertEquals(2, showcase.stats.threadCount)

        // Favorites capped at 6
        assertEquals(6, showcase.favoriteBooks.size)
        // Sorted by updatedAt descending (b7 first)
        assertEquals("b7", showcase.shelfBooks.first().bookId)
        assertEquals(ReadingListStatus.PAUSED, showcase.shelfBooks.first().status)

        // Reviews sorted newest first
        assertEquals("rev2", showcase.reviews.first().id)
        assertEquals("Buku 2", showcase.reviews.first().bookTitle)

        // Threads sorted newest first and handle null bookId
        assertEquals("th2", showcase.threads.first().id)
        assertNull(showcase.threads.first().bookTitle)
        assertEquals("Buku 1", showcase.threads.last().bookTitle)
    }

    @Test
    fun `username and displayName validation rules match profile requirements`() {
        assertNull(ProfileViewModel.validateUsername("raka_pratama.01"))
        assertNotNull(ProfileViewModel.validateUsername(""))
        assertNotNull(ProfileViewModel.validateUsername("ab"))
        assertNotNull(ProfileViewModel.validateUsername("Raka"))
        assertNotNull(ProfileViewModel.validateUsername("raka pratama"))

        assertNull(ProfileViewModel.validateDisplayName("Raka Pratama"))
        assertNotNull(ProfileViewModel.validateDisplayName("   "))
    }

    @Test
    fun `formatRelativeTimeId formats timestamps in Indonesian`() {
        val now = Instant.parse("2026-12-10T15:00:00Z")
        assertEquals("Baru saja", formatRelativeTimeId("2026-12-10T14:59:30Z", now))
        assertEquals("15 menit lalu", formatRelativeTimeId("2026-12-10T14:45:00Z", now))
        assertEquals("2 jam lalu", formatRelativeTimeId("2026-12-10T13:00:00Z", now))
        assertEquals("4 hari lalu", formatRelativeTimeId("2026-12-06T15:00:00Z", now))
        assertEquals("", formatRelativeTimeId(null, now))
    }

    @Test
    fun `formatUserFriendlyProfileError strips raw HTTP headers and translates RLS errors`() {
        val rawRls = "new row violates row-level security policy\nURL: https://example.supabase.co/storage/v1/object/avatars/u1/a.jpg\nHeaders: [Authorization=[Bearer secret]]"
        val formatted = ProfileViewModel.formatUserFriendlyProfileError(rawRls, "Fallback")
        assertEquals(
            "Gagal menyimpan: kebijakan akses (RLS) pada bucket 'avatars' atau tabel profil belum mengizinkan aksi ini.",
            formatted
        )

        val rawOther = "Username @raka sudah digunakan.\nURL: https://example.supabase.co"
        assertEquals(
            "Username @raka sudah digunakan.",
            ProfileViewModel.formatUserFriendlyProfileError(rawOther, "Fallback")
        )
    }
}
