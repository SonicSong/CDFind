package com.sonicsong.cdfind.ui.window

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonicsong.cdfind.data.AlbumDraft
import com.sonicsong.cdfind.data.releaseDecade
import com.sonicsong.cdfind.data.releaseYear
import java.util.UUID

@Composable
fun CollectionWindow() {
    val collectionViewModel: CollectionViewModel = viewModel()
    val collection by collectionViewModel.collection.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFormat by remember { mutableStateOf<String?>(null) }
    var selectedDecade by remember { mutableStateOf<Int?>(null) }
    var sortOrder by remember { mutableStateOf(AlbumSortOrder.TITLE) }
    var showManualEntry by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var menuEntry by remember { mutableStateOf<com.sonicsong.cdfind.data.local.CollectionAlbum?>(null) }
    var editEntry by remember { mutableStateOf<com.sonicsong.cdfind.data.local.CollectionAlbum?>(null) }
    var deleteEntry by remember { mutableStateOf<com.sonicsong.cdfind.data.local.CollectionAlbum?>(null) }

    val availableFormats = remember(collection) {
        collection.map { it.format.ifBlank { "Unknown format" } }.distinct().sorted()
    }
    val availableDecades = remember(collection) {
        collection.mapNotNull { releaseDecade(it.year) }.distinct().sortedDescending()
    }
    val filteredCollection = remember(
        collection, searchQuery, selectedFormat, selectedDecade, sortOrder
    ) {
        val query = searchQuery.trim()
        val matches = collection.filter { album ->
            (query.isBlank() ||
                album.title.contains(query, ignoreCase = true) ||
                album.artist.contains(query, ignoreCase = true) ||
                album.year.contains(query, ignoreCase = true) ||
                album.format.contains(query, ignoreCase = true)) &&
                (selectedFormat == null || album.format.ifBlank { "Unknown format" } == selectedFormat) &&
                (selectedDecade == null || releaseDecade(album.year) == selectedDecade)
        }
        when (sortOrder) {
            AlbumSortOrder.TITLE -> matches.sortedBy { it.title.lowercase() }
            AlbumSortOrder.ARTIST -> matches.sortedBy { it.artist.lowercase() }
            AlbumSortOrder.NEWEST_YEAR -> matches.sortedWith(
                compareByDescending<com.sonicsong.cdfind.data.local.CollectionAlbum> {
                    releaseYear(it.year) ?: Int.MIN_VALUE
                }.thenBy { it.title.lowercase() }
            )
            AlbumSortOrder.OLDEST_YEAR -> matches.sortedWith(
                compareBy<com.sonicsong.cdfind.data.local.CollectionAlbum> {
                    releaseYear(it.year) ?: Int.MAX_VALUE
                }.thenBy { it.title.lowercase() }
            )
            AlbumSortOrder.HIGHEST_RATING -> matches.sortedWith(
                compareByDescending<com.sonicsong.cdfind.data.local.CollectionAlbum> { it.rating }
                    .thenBy { it.title.lowercase() }
            )
            AlbumSortOrder.LOWEST_RATING -> matches.sortedWith(
                compareBy<com.sonicsong.cdfind.data.local.CollectionAlbum> { it.rating }
                    .thenBy { it.title.lowercase() }
            )
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showManualEntry = true }) {
                Text("+")
            }
        }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(contentPadding),
            contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Text(
                        "Your music, in one place",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Albums you own will appear here.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Search collection") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    singleLine = true
                )
            }
            item {
                AlbumSortSelector(sortOrder, includeRating = true) { sortOrder = it }
            }
            if (availableFormats.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedFormat == null,
                            onClick = { selectedFormat = null },
                            label = { Text("All formats") }
                        )
                        availableFormats.forEach { format ->
                            FilterChip(
                                selected = selectedFormat == format,
                                onClick = { selectedFormat = format },
                                label = { Text(format) }
                            )
                        }
                    }
                }
            }
            if (availableDecades.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedDecade == null,
                            onClick = { selectedDecade = null },
                            label = { Text("All decades") }
                        )
                        availableDecades.forEach { decade ->
                            FilterChip(
                                selected = selectedDecade == decade,
                                onClick = { selectedDecade = decade },
                                label = { Text("${decade}s") }
                            )
                        }
                    }
                }
            }
            if (collection.isEmpty()) {
                item {
                    SummaryCard("Collection", "0 albums", "No albums added yet")
                }
                item { EmptyActionCard("Start building your collection") }
            } else if (filteredCollection.isEmpty()) {
                item {
                    Text(
                        "No albums match the current search and filters.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                item {
                    Text(
                        "${filteredCollection.size} of ${collection.size} albums",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(filteredCollection, key = { "collection-${it.collectionId}" }) { album ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp)) {
                            CoverThumbnail(album.coverImage, album.title)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(album.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    album.artist,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (album.year.isNotBlank()) {
                                    Text(
                                        album.year,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    "${album.format} • ${album.condition}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "Rating: ${album.rating} / 5",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box {
                                androidx.compose.material3.IconButton(
                                    onClick = { menuEntry = album }
                                ) {
                                    Icon(
                                        Icons.Outlined.MoreVert,
                                        contentDescription = "Entry actions"
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuEntry?.collectionId == album.collectionId,
                                    onDismissRequest = { menuEntry = null }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit") },
                                        onClick = {
                                            editEntry = album
                                            menuEntry = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete") },
                                        onClick = {
                                            deleteEntry = album
                                            menuEntry = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManualEntry) {
        ManualCollectionDialog(
            onDismiss = { showManualEntry = false },
            onSave = { draft, format, condition ->
                collectionViewModel.addManualAlbum(
                    draft,
                    format,
                    condition
                ) { errorMessage = it.message }
                showManualEntry = false
            }
        )
    }

    errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            confirmButton = {
                Button(onClick = { errorMessage = null }) { Text("OK") }
            },
            title = { Text("Could not save album") },
            text = { Text(message ?: "Unknown database error") }
        )
    }

    editEntry?.let { entry ->
        EditCollectionDialog(
            entry = entry,
            onDismiss = { editEntry = null },
            onSave = { title, artist, format, condition, rating ->
                collectionViewModel.updateAlbum(
                    entry, title, artist, format, condition, rating
                ) { errorMessage = it.message }
                editEntry = null
            }
        )
    }

    deleteEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleteEntry = null },
            title = { Text("Delete collection entry?") },
            text = { Text("Remove ${entry.title} from your collection?") },
            confirmButton = {
                Button(
                    onClick = {
                        collectionViewModel.deleteAlbum(entry) { errorMessage = it.message }
                        deleteEntry = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                Button(onClick = { deleteEntry = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ManualCollectionDialog(
    onDismiss: () -> Unit,
    onSave: (AlbumDraft, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var mbid by remember { mutableStateOf("") }
    var format by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add album to collection") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Album title") })
                OutlinedTextField(artist, { artist = it }, label = { Text("Artist") })
                OutlinedTextField(format, { format = it }, label = { Text("Format") })
                OutlinedTextField(condition, { condition = it }, label = { Text("Condition") })
                OutlinedTextField(mbid, { mbid = it }, label = { Text("MusicBrainz ID (optional)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AlbumDraft(
                            mbid.ifBlank { "manual-${UUID.randomUUID()}" },
                            title.trim(),
                            artist.trim()
                        ),
                        format.trim(),
                        condition.trim()
                    )
                },
                enabled = title.isNotBlank() &&
                    artist.isNotBlank() &&
                    format.isNotBlank() &&
                    condition.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditCollectionDialog(
    entry: com.sonicsong.cdfind.data.local.CollectionAlbum,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int) -> Unit
) {
    var title by remember(entry) { mutableStateOf(entry.title) }
    var artist by remember(entry) { mutableStateOf(entry.artist) }
    var format by remember(entry) { mutableStateOf(entry.format) }
    var condition by remember(entry) { mutableStateOf(entry.condition) }
    var rating by remember(entry) { mutableFloatStateOf(entry.rating.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit collection entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Album title") })
                OutlinedTextField(artist, { artist = it }, label = { Text("Artist") })
                OutlinedTextField(format, { format = it }, label = { Text("Format") })
                OutlinedTextField(condition, { condition = it }, label = { Text("Condition") })
                Text("Rating: ${rating.toInt()} / 5")
                Slider(
                    value = rating,
                    onValueChange = { rating = it },
                    valueRange = 0f..5f,
                    steps = 4
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(title.trim(), artist.trim(), format.trim(), condition.trim(), rating.toInt())
                },
                enabled = title.isNotBlank() &&
                    artist.isNotBlank() &&
                    format.isNotBlank() &&
                    condition.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}
