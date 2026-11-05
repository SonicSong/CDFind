package com.sonicsong.cdfind.data

data class AlbumDraft(
    val mbid: String,
    val title: String,
    val artist: String,
    val year: String = "",
    val coverUrl: String = "",
    val coverImage: String = "",
    val label: String = "",
    val barcode: String = ""
)

interface AlbumSource {
    suspend fun createAlbum(draft: AlbumDraft): AlbumDraft
}

class ManualAlbumSource : AlbumSource {
    override suspend fun createAlbum(draft: AlbumDraft): AlbumDraft = draft
}
