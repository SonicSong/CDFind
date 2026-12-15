package com.sonicsong.cdfind

import com.sonicsong.cdfind.data.CollectionCsv
import com.sonicsong.cdfind.data.local.CollectionCsvRecord
import com.sonicsong.cdfind.data.local.WishlistCsvRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CollectionCsvTest {
    @Test
    fun collectionRoundTripsCsvEscapingAndMetadata() {
        val record = CollectionCsvRecord(
            mbid = "mbid-1",
            title = "A \"quoted\", title",
            artist = "Artist\nName",
            year = "1999-01-01",
            coverUrl = "https://example.test/cover",
            coverImage = "base64==",
            label = "Label",
            barcode = "1234",
            format = "Vinyl",
            condition = "Excellent",
            rating = 5,
            notes = "Line 1,\nLine 2",
            addedAt = "2026-01-01T12:00:00Z"
        )

        assertEquals(listOf(record), CollectionCsv.importCollection(CollectionCsv.exportCollection(listOf(record))))
    }

    @Test
    fun wishlistRoundTripsItsOwnEntryFields() {
        val record = WishlistCsvRecord(
            mbid = "mbid-2",
            title = "Album",
            artist = "Artist",
            year = "2001",
            coverUrl = "",
            coverImage = "",
            label = "",
            barcode = "",
            priority = 2,
            targetPrice = 2500,
            notes = "Want it",
            addedAt = "2026-01-02T12:00:00Z"
        )

        assertEquals(listOf(record), CollectionCsv.importWishlist(CollectionCsv.exportWishlist(listOf(record))))
    }

    @Test
    fun collectionCsvCannotBeImportedAsWishlistOrViceVersa() {
        val collectionCsv = CollectionCsv.exportCollection(emptyList())
        val wishlistCsv = CollectionCsv.exportWishlist(emptyList())

        assertThrows(IllegalArgumentException::class.java) {
            CollectionCsv.importWishlist(collectionCsv)
        }
        assertThrows(IllegalArgumentException::class.java) {
            CollectionCsv.importCollection(wishlistCsv)
        }
    }
}
