package com.sonicsong.cdfind.data.repository

import com.sonicsong.cdfind.data.AlbumDraft
import com.sonicsong.cdfind.data.AlbumSource
import com.sonicsong.cdfind.data.ManualAlbumSource
import com.sonicsong.cdfind.data.local.Album
import com.sonicsong.cdfind.data.local.CdfDatabase
import com.sonicsong.cdfind.data.local.CollectionAlbum
import com.sonicsong.cdfind.data.local.CollectionEntry
import java.time.Instant

class CollectionRepository(
    private val database: CdfDatabase,
    private val albumSource: AlbumSource = ManualAlbumSource()
) {
    val collection = database.collectionEntryDao().observeCollectionAlbums()

    suspend fun addToCollection(
        draft: AlbumDraft,
        format: String,
        condition: String,
        rating: Int = 0
    ) {
        val album = albumSource.createAlbum(draft)
        val existingAlbum = database.albumDao().getAlbumByMbid(album.mbid)
        val albumId = existingAlbum?.id ?: database.albumDao().nextId()

        if (existingAlbum == null) {
            database.albumDao().insert(
                Album(
                    id = albumId,
                    mbid = album.mbid,
                    title = album.title,
                    artist = album.artist,
                    year = album.year,
                    coverUrl = album.coverUrl,
                    coverImage = album.coverImage,
                    label = album.label,
                    barcode = album.barcode
                )
            )
        } else if (existingAlbum.coverImage.isBlank() && album.coverImage.isNotBlank()) {
            database.albumDao().upsert(
                existingAlbum.copy(
                    coverUrl = existingAlbum.coverUrl.ifBlank { album.coverUrl },
                    coverImage = album.coverImage
                )
            )
        }

        database.collectionEntryDao().insert(
            CollectionEntry(
                collectionId = database.collectionEntryDao().nextId(),
                albumId = albumId,
                format = format,
                condition = condition,
                rating = rating.coerceIn(0, 5),
                notes = "",
                addedAt = Instant.now().toString()
            )
        )
    }

    suspend fun updateCollection(
        entry: CollectionAlbum,
        title: String,
        artist: String,
        format: String,
        condition: String,
        rating: Int
    ) {
        val album = database.albumDao().getAlbum(entry.albumId)
            ?: error("Album ${entry.albumId} no longer exists")
        database.albumDao().upsert(
            album.copy(title = title, artist = artist)
        )
        database.collectionEntryDao().upsert(
            CollectionEntry(
                collectionId = entry.collectionId,
                albumId = entry.albumId,
                format = format,
                condition = condition,
                rating = rating.coerceIn(0, 5),
                notes = entry.notes,
                addedAt = entry.addedAt
            )
        )
    }

    suspend fun deleteFromCollection(entry: CollectionAlbum) {
        database.collectionEntryDao().delete(
            CollectionEntry(
                collectionId = entry.collectionId,
                albumId = entry.albumId,
                format = entry.format,
                condition = entry.condition,
                rating = entry.rating,
                notes = entry.notes,
                addedAt = entry.addedAt
            )
        )
    }
}
