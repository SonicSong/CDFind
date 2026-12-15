package com.sonicsong.cdfind.ui.window

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AboutWindow() {
    val viewModel: AboutViewModel = viewModel()
    val albums by viewModel.albums.collectAsState()
    val tracks by viewModel.tracks.collectAsState()
    val collection by viewModel.collection.collectAsState()
    val wishlist by viewModel.wishlist.collectAsState()
    var versionTapCount by remember { mutableIntStateOf(0) }
    var debugUnlocked by remember { mutableStateOf(false) }
    var transferMessage by remember { mutableStateOf<String?>(null) }

    val exportCollectionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            transferMessage = "Exporting collection…"
            viewModel.exportCollection(
                it,
                onComplete = { transferMessage = "Collection exported successfully." },
                onError = { error ->
                    transferMessage = "Could not export collection: ${error.message ?: "Unknown error"}"
                }
            )
        }
    }
    val exportWishlistLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let {
            transferMessage = "Exporting wishlist…"
            viewModel.exportWishlist(
                it,
                onComplete = { transferMessage = "Wishlist exported successfully." },
                onError = { error ->
                    transferMessage = "Could not export wishlist: ${error.message ?: "Unknown error"}"
                }
            )
        }
    }
    val importCollectionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            transferMessage = "Importing collection…"
            viewModel.importCollection(
                it,
                onComplete = { count ->
                    transferMessage = "Imported $count records into Collection. Existing entries were kept."
                },
                onError = { error ->
                    transferMessage = "Could not import collection: ${error.message ?: "Unknown error"}"
                }
            )
        }
    }
    val importWishlistLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            transferMessage = "Importing wishlist…"
            viewModel.importWishlist(
                it,
                onComplete = { count ->
                    transferMessage = "Imported $count records into Wishlist. Existing entries were kept."
                },
                onError = { error ->
                    transferMessage = "Could not import wishlist: ${error.message ?: "Unknown error"}"
                }
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("CDFind", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Your personal music collection", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            FeatureHint(
                "Built for collectors",
                "Manage albums you own and albums you want to buy, with room for format, condition, rating, notes, and prices."
            )
        }
        item {
            FeatureHint(
                "Data sources",
                "Album metadata will come from MusicBrainz and cover art from the Cover Art Archive."
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Backup and restore", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Collection and Wishlist use separate CSV files. Imports add entries and keep your existing data.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("Collection", style = MaterialTheme.typography.titleMedium)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { exportCollectionLauncher.launch("cdfind-collection.csv") },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Export Collection to CSV") }
                    OutlinedButton(
                        onClick = { importCollectionLauncher.launch(arrayOf("text/*", "application/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Import Collection from CSV") }
                }
                Text("Wishlist", style = MaterialTheme.typography.titleMedium)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { exportWishlistLauncher.launch("cdfind-wishlist.csv") },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Export Wishlist to CSV") }
                    OutlinedButton(
                        onClick = { importWishlistLauncher.launch(arrayOf("text/*", "application/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Import Wishlist from CSV") }
                }
            }
        }
        item {
            Text(
                text = if (debugUnlocked) "Version 1.0 — Debug unlocked" else "Version 1.0",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable {
                    if (!debugUnlocked) {
                        versionTapCount++
                        if (versionTapCount >= 10) debugUnlocked = true
                    }
                }
            )
        }
        if (debugUnlocked) {
            item {
                Text(
                    "Debug menu — local database",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            item { DebugTableTitle("Albums (${albums.size})") }
            if (albums.isEmpty()) {
                item { DebugEmpty("No album rows") }
            } else {
                items(albums, key = { "debug-album-${it.id}" }) { album ->
                    DebugCard {
                        Text("id: ${album.id} | mbid: ${album.mbid}")
                        Text("title: ${album.title}")
                        Text("artist: ${album.artist} | year: ${album.year}")
                        Text("coverUrl: ${album.coverUrl.ifBlank { "(empty)" }}")
                        Text("coverImage: ${if (album.coverImage.isBlank()) "(empty)" else "Base64 (${album.coverImage.length} characters)"}")
                        Text("label: ${album.label.ifBlank { "(empty)" }} | barcode: ${album.barcode.ifBlank { "(empty)" }}")
                    }
                }

            }
            item { DebugTableTitle("Tracks (${tracks.size})") }
            if (tracks.isEmpty()) {
                item { DebugEmpty("No track rows") }
            } else {
                items(tracks, key = { "debug-track-${it.trackId}" }) { track ->
                    DebugCard {
                        Text("trackId: ${track.trackId} | albumId: ${track.albumId}")
                        Text("${track.number}. ${track.title}")
                        Text("lengthMs: ${track.lengthMs}")
                    }
                }

            }
            item { DebugTableTitle("Collection (${collection.size})") }
            if (collection.isEmpty()) {
                item { DebugEmpty("No collection rows") }
            } else {
                items(collection, key = { "debug-collection-${it.collectionId}" }) { entry ->
                    DebugCard {
                        Text("collectionId: ${entry.collectionId} | albumId: ${entry.albumId}")
                        Text("format: ${entry.format} | condition: ${entry.condition} | rating: ${entry.rating}")
                        Text("notes: ${entry.notes.ifBlank { "(empty)" }}")
                        Text("addedAt: ${entry.addedAt}")
                    }
                }

            }
            item { DebugTableTitle("Wishlist (${wishlist.size})") }
            if (wishlist.isEmpty()) {
                item { DebugEmpty("No wishlist rows") }
            } else {
                items(wishlist, key = { "debug-wishlist-${it.wishlistId}" }) { entry ->
                    DebugCard {
                        Text("wishlistId: ${entry.wishlistId} | albumId: ${entry.albumId}")
                        Text("priority: ${entry.priority} | targetPrice: ${entry.targetPrice}")
                        Text("notes: ${entry.notes.ifBlank { "(empty)" }}")
                        Text("addedAt: ${entry.addedAt}")
                    }
                }
            }

        }
    }

    transferMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { transferMessage = null },
            title = { Text("CSV transfer") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { transferMessage = null }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun DebugTableTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun DebugEmpty(message: String) {
    Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun DebugCard(content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        SelectionContainer {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                content = content
            )
        }
    }
}
