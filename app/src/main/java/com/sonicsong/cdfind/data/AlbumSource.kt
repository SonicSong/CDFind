package com.sonicsong.cdfind.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import java.net.HttpURLConnection
import java.net.URL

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

class MusicBrainzAlbumSource : AlbumSource {
    override suspend fun createAlbum(draft: AlbumDraft): AlbumDraft {
        if (draft.coverImage.isNotBlank()) return draft
        if (draft.coverUrl.isBlank()) return draft

        val bytes = withContext(Dispatchers.IO) { downloadCover(draft.coverUrl) } ?: return draft
        val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        return draft.copy(coverImage = base64)
    }

    private fun downloadCover(urlString: String): ByteArray? {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", "CDFind/1.0 (contact: https://github.com/SonicSong/CDFind)")
            connectTimeout = 15_000
            readTimeout = 20_000
        }
        return try {
            if (connection.responseCode in 200..299) {
                connection.inputStream.use { it.readBytes() }.takeIf { it.isNotEmpty() }
            } else null
        } catch (_: FileNotFoundException) {
            null
        } catch (_: Exception) {
            null
        } finally {
            connection.disconnect()
        }
    }
}
