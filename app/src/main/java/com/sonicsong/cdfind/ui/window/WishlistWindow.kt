package com.sonicsong.cdfind.ui.window

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sonicsong.cdfind.data.AlbumDraft
import java.util.UUID

@Composable
fun WishlistWindow() {
    val wishlistViewModel: WishlistViewModel = viewModel()
    val wishlist by wishlistViewModel.wishlist.collectAsState()
    var showManualEntry by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                    Text(
                        "Wishlist",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                items(wishlist, key = { it.wishlistId }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                        }
                    }
                }
            }
        }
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
