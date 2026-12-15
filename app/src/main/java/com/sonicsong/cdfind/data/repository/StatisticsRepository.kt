package com.sonicsong.cdfind.data.repository

import com.sonicsong.cdfind.data.local.CdfDatabase
import com.sonicsong.cdfind.data.local.CollectionAlbum
import com.sonicsong.cdfind.data.releaseDecade
import kotlinx.coroutines.flow.map

class StatisticsRepository(database: CdfDatabase) {
    val collectionStatistics = database.collectionEntryDao()
        .observeCollectionAlbums()
        .map(::summarizeCollection)
    val wishlistCount = database.wishlistEntryDao().observeWishlistCount()
}

data class CollectionStatistics(
    val albumCount: Int,
    val formatCounts: Map<String, Int>,
    val artistCounts: Map<String, Int>,
    val decadeCounts: Map<String, Int>
)

private fun summarizeCollection(albums: List<CollectionAlbum>): CollectionStatistics =
    CollectionStatistics(
        albumCount = albums.size,
        formatCounts = albums.groupingBy { it.format.ifBlank { "Unknown format" } }.eachCount(),
        artistCounts = albums.groupingBy { it.artist.ifBlank { "Unknown artist" } }.eachCount(),
        decadeCounts = albums.mapNotNull { album ->
            releaseDecade(album.year)?.let { "${it}s" }
        }.groupingBy { it }.eachCount()
    )
