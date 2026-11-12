package com.sonicsong.cdfind.data.repository

import com.sonicsong.cdfind.data.AlbumDraft
import com.sonicsong.cdfind.data.AlbumSource
import com.sonicsong.cdfind.data.local.Album
import com.sonicsong.cdfind.data.local.CdfDatabase
import com.sonicsong.cdfind.data.local.WishlistEntry
import java.time.Instant

class WishlistRepository(
    private val database: CdfDatabase,
    private val albumSource: AlbumSource
) {
    val wishlist = database.wishlistEntryDao().observeWishlistAlbums()

    suspend fun addToWishlist(draft: AlbumDraft) {
        val album = albumSource.createAlbum(draft)
        val existingAlbum = database.albumDao().getAlbumByMbid(album.mbid)
        val albumId = existingAlbum?.id ?: database.albumDao().nextId()
        val wishlistId = database.wishlistEntryDao().nextId()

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
        }
        database.wishlistEntryDao().insert(
            WishlistEntry(
                wishlistId = wishlistId,
                albumId = albumId,
                priority = 0,
                targetPrice = 0,
                notes = "",
                addedAt = Instant.now().toString()
            )
        )
    }
}
