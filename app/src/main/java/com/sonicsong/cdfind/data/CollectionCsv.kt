package com.sonicsong.cdfind.data

import com.sonicsong.cdfind.data.local.CollectionCsvRecord
import com.sonicsong.cdfind.data.local.WishlistCsvRecord

object CollectionCsv {
    private const val VERSION = "1"
    private const val MARKER = "#CDFIND"

    private val commonColumns = listOf(
        "mbid", "title", "artist", "year", "coverUrl", "coverImage", "label", "barcode"
    )
    private val collectionColumns = commonColumns + listOf(
        "format", "condition", "rating", "notes", "addedAt"
    )
    private val wishlistColumns = commonColumns + listOf(
        "priority", "targetPrice", "notes", "addedAt"
    )

    fun exportCollection(records: List<CollectionCsvRecord>): String = buildString {
        appendRecord(listOf(MARKER, "collection", VERSION))
        appendRecord(collectionColumns)
        records.forEach { record ->
            appendRecord(
                commonValues(
                    record.mbid, record.title, record.artist, record.year,
                    record.coverUrl, record.coverImage, record.label, record.barcode
                ) + listOf(
                    record.format, record.condition, record.rating.toString(),
                    record.notes, record.addedAt
                )
            )
        }
    }

    fun exportWishlist(records: List<WishlistCsvRecord>): String = buildString {
        appendRecord(listOf(MARKER, "wishlist", VERSION))
        appendRecord(wishlistColumns)
        records.forEach { record ->
            appendRecord(
                commonValues(
                    record.mbid, record.title, record.artist, record.year,
                    record.coverUrl, record.coverImage, record.label, record.barcode
                ) + listOf(
                    record.priority.toString(), record.targetPrice.toString(),
                    record.notes, record.addedAt
                )
            )
        }
    }

    fun importCollection(csv: String): List<CollectionCsvRecord> {
        val rows = parse(csv)
        validateFile(rows, "collection", collectionColumns)
        return rows.drop(2).mapIndexed { index, row ->
            CollectionCsvRecord(
                mbid = row[0],
                title = row[1],
                artist = row[2],
                year = row[3],
                coverUrl = row[4],
                coverImage = row[5],
                label = row[6],
                barcode = row[7],
                format = row[8],
                condition = row[9],
                rating = row[10].toIntOrNull()?.takeIf { it in 0..5 }
                    ?: invalidValue(index, "rating must be between 0 and 5"),
                notes = row[11],
                addedAt = row[12]
            ).also {
                if (it.mbid.isBlank() || it.title.isBlank() || it.artist.isBlank()) {
                    invalidValue(index, "mbid, title and artist must not be empty")
                }
            }
        }
    }

    fun importWishlist(csv: String): List<WishlistCsvRecord> {
        val rows = parse(csv)
        validateFile(rows, "wishlist", wishlistColumns)
        return rows.drop(2).mapIndexed { index, row ->
            WishlistCsvRecord(
                mbid = row[0],
                title = row[1],
                artist = row[2],
                year = row[3],
                coverUrl = row[4],
                coverImage = row[5],
                label = row[6],
                barcode = row[7],
                priority = row[8].toIntOrNull()
                    ?: invalidValue(index, "priority must be an integer"),
                targetPrice = row[9].toIntOrNull()?.takeIf { it >= 0 }
                    ?: invalidValue(index, "targetPrice must be a non-negative integer"),
                notes = row[10],
                addedAt = row[11]
            ).also {
                if (it.mbid.isBlank() || it.title.isBlank() || it.artist.isBlank()) {
                    invalidValue(index, "mbid, title and artist must not be empty")
                }
            }
        }
    }

    private fun validateFile(rows: List<List<String>>, type: String, columns: List<String>) {
        require(rows.size >= 2) { "CSV file is empty or incomplete" }
        require(rows[0] == listOf(MARKER, type, VERSION)) {
            "This is not a CDFind $type CSV file (or its version is unsupported)"
        }
        require(rows[1] == columns) { "CSV columns do not match the $type format" }
        rows.drop(2).forEachIndexed { index, row ->
            require(row.size == columns.size) {
                "CSV row ${index + 3} has ${row.size} columns; expected ${columns.size}"
            }
        }
    }

    private fun invalidValue(rowIndex: Int, message: String): Nothing =
        throw IllegalArgumentException("Invalid value in CSV row ${rowIndex + 3}: $message")

    private fun commonValues(
        mbid: String,
        title: String,
        artist: String,
        year: String,
        coverUrl: String,
        coverImage: String,
        label: String,
        barcode: String
    ) = listOf(mbid, title, artist, year, coverUrl, coverImage, label, barcode)

    private fun StringBuilder.appendRecord(fields: List<String>) {
        append(fields.joinToString(",") { value ->
            if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
                "\"${value.replace("\"", "\"\"")}\""
            } else {
                value
            }
        })
        append('\n')
    }

    private fun parse(csv: String): List<List<String>> {
        val input = csv.removePrefix("\uFEFF")
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var index = 0

        while (index < input.length) {
            val char = input[index]
            if (quoted) {
                when {
                    char == '"' && input.getOrNull(index + 1) == '"' -> {
                        field.append('"')
                        index += 2
                    }
                    char == '"' -> {
                        quoted = false
                        index++
                    }
                    char == '\r' && input.getOrNull(index + 1) == '\n' -> {
                        field.append('\n')
                        index += 2
                    }
                    else -> {
                        field.append(char)
                        index++
                    }
                }
            } else {
                when (char) {
                    '"' -> {
                        require(field.isEmpty()) { "Unexpected quote in CSV" }
                        quoted = true
                        index++
                    }
                    ',' -> {
                        row += field.toString()
                        field.clear()
                        index++
                    }
                    '\n', '\r' -> {
                        row += field.toString()
                        if (row.any(String::isNotEmpty)) rows += row.toList()
                        row.clear()
                        field.clear()
                        if (char == '\r' && input.getOrNull(index + 1) == '\n') index += 2
                        else index++
                    }
                    else -> {
                        field.append(char)
                        index++
                    }
                }
            }
        }

        require(!quoted) { "CSV contains an unclosed quoted field" }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row += field.toString()
            if (row.any(String::isNotEmpty)) rows += row.toList()
        }
        return rows
    }
}
