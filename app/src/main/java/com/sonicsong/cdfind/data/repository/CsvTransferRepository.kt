package com.sonicsong.cdfind.data.repository

import com.sonicsong.cdfind.data.CollectionCsv
import com.sonicsong.cdfind.data.local.Album
import com.sonicsong.cdfind.data.local.CdfDatabase
import com.sonicsong.cdfind.data.local.CollectionCsvRecord
import com.sonicsong.cdfind.data.local.CollectionEntry
import com.sonicsong.cdfind.data.local.WishlistCsvRecord
import com.sonicsong.cdfind.data.local.WishlistEntry

class CsvTransferRepository(private val database: CdfDatabase) {
    suspend fun exportCollection(): String =
        CollectionCsv.exportCollection(database.collectionEntryDao().getCollectionCsvRecords())

    suspend fun exportWishlist(): String =
        CollectionCsv.exportWishlist(database.wishlistEntryDao().getWishlistCsvRecords())

    suspend fun importCollection(csv: String): Int {
        val records = CollectionCsv.importCollection(csv)
        records.forEach { record ->
            val albumId = upsertAlbum(record)
            database.collectionEntryDao().insert(
                CollectionEntry(
                    collectionId = database.collectionEntryDao().nextId(),
                    albumId = albumId,
                    format = record.format,
                    condition = record.condition,
                    rating = record.rating,
                    notes = record.notes,
                    addedAt = record.addedAt
                )
            )
        }
        return records.size
    }

    suspend fun importWishlist(csv: String): Int {
        val records = CollectionCsv.importWishlist(csv)
        records.forEach { record ->
            val albumId = upsertAlbum(record)
            database.wishlistEntryDao().insert(
                WishlistEntry(
                    wishlistId = database.wishlistEntryDao().nextId(),
                    albumId = albumId,
                    priority = record.priority,
                    targetPrice = record.targetPrice,
                    notes = record.notes,
                    addedAt = record.addedAt
                )
            )
        }
        return records.size
    }

    private suspend fun upsertAlbum(record: CollectionCsvRecord): Int =
        upsertAlbum(
            record.mbid, record.title, record.artist, record.year,
            record.coverUrl, record.coverImage, record.label, record.barcode
        )

    private suspend fun upsertAlbum(record: WishlistCsvRecord): Int =
        upsertAlbum(
            record.mbid, record.title, record.artist, record.year,
            record.coverUrl, record.coverImage, record.label, record.barcode
        )

    private suspend fun upsertAlbum(
        mbid: String,
        title: String,
        artist: String,
        year: String,
        coverUrl: String,
        coverImage: String,
        label: String,
        barcode: String
    ): Int {
        val dao = database.albumDao()
        val existing = dao.getAlbumByMbid(mbid)
        val id = existing?.id ?: dao.nextId()
        dao.upsert(
            Album(
                id = id,
                mbid = mbid,
                title = title,
                artist = artist,
                year = year,
                coverUrl = coverUrl,
                coverImage = coverImage,
                label = label,
                barcode = barcode
            )
        )
        return id
    }
}
