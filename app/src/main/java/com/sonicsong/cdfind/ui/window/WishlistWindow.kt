package com.sonicsong.cdfind.ui.window

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Slider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonicsong.cdfind.data.AlbumDraft
import com.sonicsong.cdfind.data.releaseDecade
import com.sonicsong.cdfind.data.releaseYear
import java.util.UUID

@Composable
fun WishlistWindow() {
    val wishlistViewModel: WishlistViewModel = viewModel()
    val wishlist by wishlistViewModel.wishlist.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedDecade by remember { mutableStateOf<Int?>(null) }
    var sortOrder by remember { mutableStateOf(AlbumSortOrder.TITLE) }
    var showManualEntry by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var menuEntry by remember { mutableStateOf<com.sonicsong.cdfind.data.local.WishlistAlbum?>(null) }
    var moveEntry by remember { mutableStateOf<com.sonicsong.cdfind.data.local.WishlistAlbum?>(null) }
    var deleteEntry by remember { mutableStateOf<com.sonicsong.cdfind.data.local.WishlistAlbum?>(null) }

    val availableDecades = remember(wishlist) {
        wishlist.mapNotNull { releaseDecade(it.year) }.distinct().sortedDescending()
    }
    val filteredWishlist = remember(wishlist, searchQuery, selectedDecade, sortOrder) {
        val query = searchQuery.trim()
        val matches = wishlist.filter { album ->
            (query.isBlank() ||
                album.title.contains(query, ignoreCase = true) ||
                album.artist.contains(query, ignoreCase = true) ||
                album.year.contains(query, ignoreCase = true)) &&
                (selectedDecade == null || releaseDecade(album.year) == selectedDecade)
        }
        when (sortOrder) {
            AlbumSortOrder.TITLE -> matches.sortedBy { it.title.lowercase() }
            AlbumSortOrder.ARTIST -> matches.sortedBy { it.artist.lowercase() }
            AlbumSortOrder.NEWEST_YEAR -> matches.sortedWith(
                compareByDescending<com.sonicsong.cdfind.data.local.WishlistAlbum> {
                    releaseYear(it.year) ?: Int.MIN_VALUE
                }.thenBy { it.title.lowercase() }
            )
            AlbumSortOrder.OLDEST_YEAR -> matches.sortedWith(
                compareBy<com.sonicsong.cdfind.data.local.WishlistAlbum> {
                    releaseYear(it.year) ?: Int.MAX_VALUE
                }.thenBy { it.title.lowercase() }
            )
            AlbumSortOrder.HIGHEST_RATING,
            AlbumSortOrder.LOWEST_RATING -> matches
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showManualEntry = true }) {
                Text("+")
            }
        }
    ) { contentPadding ->
        if (wishlist.isEmpty()) {
            EmptyWindow(
                title = "Your wishlist is empty",
                message = "Keep track of albums you want to buy, along with notes and target prices.",
                action = "Add an album manually",
                onAction = { showManualEntry = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Search wishlist") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true
                    )
                }
                item {
                    AlbumSortSelector(sortOrder) { sortOrder = it }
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
                item {
                    Text(
                        "${filteredWishlist.size} of ${wishlist.size} albums",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (filteredWishlist.isEmpty()) {
                    item {
                        Text(
                            "No albums match the current search and filters.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(filteredWishlist, key = { "wishlist-${it.wishlistId}" }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CoverThumbnail(item.coverImage, item.title)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    item.artist,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (item.year.isNotBlank()) {
                                    Text(
                                        item.year,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Box {
                                IconButton(onClick = { menuEntry = item }) {
                                    Icon(Icons.Outlined.MoreVert, contentDescription = "Wishlist entry actions")
                                }
                                DropdownMenu(
                                    expanded = menuEntry?.wishlistId == item.wishlistId,
                                    onDismissRequest = { menuEntry = null }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Move to collection") },
                                        onClick = {
                                            moveEntry = item
                                            menuEntry = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Remove") },
                                        onClick = {
                                            deleteEntry = item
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

    moveEntry?.let { entry ->
        MoveWishlistDialog(
            entry = entry,
            onDismiss = { moveEntry = null },
            onMove = { format, condition, rating ->
                wishlistViewModel.moveToCollection(entry, format, condition, rating) {
                    errorMessage = it.message
                }
                moveEntry = null
            }
        )
    }

    deleteEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleteEntry = null },
            title = { Text("Remove wishlist entry?") },
            text = { Text("Remove ${entry.title} from your wishlist?") },
            confirmButton = {
                Button(onClick = {
                    wishlistViewModel.deleteAlbum(entry) { errorMessage = it.message }
                    deleteEntry = null
                }) { Text("Remove") }
            },
            dismissButton = { Button(onClick = { deleteEntry = null }) { Text("Cancel") } }
        )
    }

    if (showManualEntry) {
        ManualAlbumDialog(
            onDismiss = { showManualEntry = false },
            onSave = { draft ->
                wishlistViewModel.addManualAlbum(draft) { errorMessage = it.message }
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
}

@Composable
private fun MoveWishlistDialog(
    entry: com.sonicsong.cdfind.data.local.WishlistAlbum,
    onDismiss: () -> Unit,
    onMove: (String, String, Int) -> Unit
) {
    var format by remember(entry) { mutableStateOf("CD") }
    var condition by remember(entry) { mutableStateOf("Good") }
    var rating by remember(entry) { mutableFloatStateOf(0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Move ${entry.title} to collection") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Format", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(listOf("CD", "Vinyl"), listOf("Cassette", "Digital")).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowItems.forEach {
                                FilterChip(selected = format == it, onClick = { format = it }, label = { Text(it) })
                            }
                        }
                    }
                }
                Text("Condition", style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(listOf("Mint", "Excellent", "Good"), listOf("Fair", "Poor")).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowItems.forEach {
                                FilterChip(selected = condition == it, onClick = { condition = it }, label = { Text(it) })
                            }
                        }
                    }
                }
                Text("Rating: ${rating.toInt()} / 5")
                Slider(
                    value = rating,
                    onValueChange = { rating = it },
                    valueRange = 0f..5f,
                    steps = 4
                )
            }
        },
        confirmButton = { Button(onClick = { onMove(format, condition, rating.toInt()) }) { Text("Move") } },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ManualAlbumDialog(
    onDismiss: () -> Unit,
    onSave: (AlbumDraft) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var mbid by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add album manually") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Album title") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Artist") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = mbid,
                    onValueChange = { mbid = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("MusicBrainz ID (optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AlbumDraft(
                            mbid = mbid.ifBlank { "manual-${UUID.randomUUID()}" },
                            title = title.trim(),
                            artist = artist.trim()
                        )
                    )
                },
                enabled = title.isNotBlank() && artist.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
