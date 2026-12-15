package com.sonicsong.cdfind.data.remote

import android.os.Build
import androidx.annotation.RequiresApi
import com.sonicsong.cdfind.data.AlbumDraft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MusicBrainzApi {
    enum class SearchType(val endpoint: String, val resultKey: String) {
        ARTIST("release-group", "release-groups"),
        ALBUM("release-group", "release-groups"),
        TRACK("recording", "recordings")
    }

    companion object {
        private const val BASE_HOST = "https://musicbrainz.org/ws/2"
        private const val USER_AGENT = "CDFind/1.0 (contact: https://github.com/SonicSong/CDFind)"
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    suspend fun search(query: String, type: SearchType = SearchType.ALBUM, limit: Int = 25): List<AlbumDraft> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()

        val field = when (type) {
            SearchType.ARTIST -> "artist"
            SearchType.ALBUM -> "releasegroup"
            SearchType.TRACK -> "recording"
        }
        val items = fetchSearchItems(type.endpoint, fieldQuery(field, trimmed), type.resultKey, limit)
        buildList {
            for (i in 0 until items.length()) {
                val item = items.getJSONObject(i)
                if (type == SearchType.TRACK) {
                    val recordingId = item.optString("id")
                    val title = item.optString("title")
                    val artist = artistCredit(item)
                    val releases = item.optJSONArray("releases")
                    val release = if (releases != null && releases.length() > 0) releases.getJSONObject(0) else null
                    val releaseGroup = release?.optJSONObject("release-group")
                    val mbid = releaseGroup?.optString("id").orEmpty().ifBlank { recordingId }
                    val date = release?.optString("date").orEmpty()
                    val coverUrl = if (releaseGroup != null) "https://coverartarchive.org/release-group/$mbid/front-250" else ""
                    if (mbid.isNotBlank() && title.isNotBlank()) add(AlbumDraft(mbid, title, artist, date, coverUrl))
                } else {
                    val mbid = item.optString("id")
                    val title = item.optString("title")
                    val artist = artistCredit(item)
                    val date = item.optString("first-release-date")
                    if (mbid.isNotBlank() && title.isNotBlank()) {
                        add(AlbumDraft(mbid, title, artist, date, "https://coverartarchive.org/release-group/$mbid/front-250"))
                    }
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    suspend fun searchByCatalogNumber(query: String, limit: Int = 25): List<AlbumDraft> =
        searchReleases(query, "catno", limit)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    suspend fun searchByBarcode(query: String, limit: Int = 25): List<AlbumDraft> =
        searchReleases(query, "barcode", limit)

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private suspend fun searchReleases(query: String, field: String, limit: Int): List<AlbumDraft> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return@withContext emptyList()

        val items = fetchSearchItems("release", fieldQuery(field, trimmed), "releases", limit)
        buildList {
            for (i in 0 until items.length()) {
                val release = items.getJSONObject(i)
                val releaseId = release.optString("id")
                val releaseGroup = release.optJSONObject("release-group")
                val mbid = releaseGroup?.optString("id").orEmpty().ifBlank { releaseId }
                val title = release.optString("title")
                val artist = artistCredit(release)
                val date = release.optString("date").ifBlank { release.optString("first-release-date") }
                val coverType = if (releaseGroup != null) "release-group" else "release"
                val coverId = if (releaseGroup != null) mbid else releaseId
                val coverUrl = if (coverId.isNotBlank()) "https://coverartarchive.org/$coverType/$coverId/front-250" else ""
                val barcode = release.optString("barcode")
                if (mbid.isNotBlank() && title.isNotBlank()) {
                    add(AlbumDraft(mbid, title, artist, date, coverUrl, barcode = barcode))
                }
            }
        }.distinctBy { it.mbid }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private suspend fun fetchSearchItems(
        endpoint: String,
        query: String,
        resultKey: String,
        limit: Int
    ): JSONArray = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(query, StandardCharsets.UTF_8)
        repeat(3) { attempt ->
            val connection = (java.net.URL("$BASE_HOST/$endpoint?query=$encoded&fmt=json&limit=$limit").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", USER_AGENT)
                connectTimeout = 15_000
                readTimeout = 20_000
            }

            try {
                val code = connection.responseCode
                if (code == 503 || code == 429) {
                    val retryAfter = connection.getHeaderField("Retry-After")?.toLongOrNull()
                        ?: (attempt + 1).toLong()
                    if (attempt < 2) {
                        delay(retryAfter.coerceIn(1, 10) * 1000)
                        return@repeat
                    }
                    throw IllegalStateException("MusicBrainz is temporarily unavailable (HTTP $code). Try again shortly.")
                }
                if (code !in 200..299) {
                    throw IllegalStateException("MusicBrainz returned HTTP $code")
                }

                val root = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                return@withContext root.optJSONArray(resultKey) ?: JSONArray()
            } finally {
                connection.disconnect()
            }
        }
        throw IllegalStateException("MusicBrainz is temporarily unavailable")
    }

    private fun fieldQuery(field: String, value: String): String {
        val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"")
        return "$field:\"$escaped\""
    }

    private fun artistCredit(item: JSONObject): String {
        val credits = item.optJSONArray("artist-credit") ?: return ""
        return buildString {
            for (i in 0 until credits.length()) {
                val credit = credits.getJSONObject(i)
                if (i > 0) append(credit.optString("joinphrase"))
                append(credit.optString("name").ifBlank {
                    credit.optJSONObject("artist")?.optString("name").orEmpty()
                })
            }
        }
    }
}