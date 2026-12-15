package com.sonicsong.cdfind.ui.window

import android.app.Activity
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.sonicsong.cdfind.data.AlbumDraft
import com.sonicsong.cdfind.data.remote.MusicBrainzApi

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun SearchWindow() {
    val searchViewModel: SearchViewModel = viewModel()
    val results by searchViewModel.results.collectAsState()
    val isLoading by searchViewModel.isLoading.collectAsState()
    val apiError by searchViewModel.error.collectAsState()
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var catalogNumber by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchType by remember { mutableStateOf(MusicBrainzApi.SearchType.ALBUM) }
    var hasSearched by remember { mutableStateOf(false) }
    var scannerError by remember { mutableStateOf<String?>(null) }
    var selectedAlbum by remember { mutableStateOf<AlbumDraft?>(null) }
    var saveError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Add music to CDFind",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }
        item {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                listOf("MusicBrainz", "Catalog no.", "Barcode").forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            hasSearched = false
                            scannerError = null
                            searchViewModel.clearResults()
                        },
                        text = { Text(title) }
                    )
                }
            }
        }
        when (selectedTab) {
            0 -> {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            hasSearched = false
                            searchViewModel.clearResults()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Album or artist") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = searchType == MusicBrainzApi.SearchType.ARTIST,
                            onClick = {
                                searchType = MusicBrainzApi.SearchType.ARTIST
                                hasSearched = false
                                searchViewModel.clearResults()
                            },
                            label = { Text("Artist") }
                        )
                        FilterChip(
                            selected = searchType == MusicBrainzApi.SearchType.ALBUM,
                            onClick = {
                                searchType = MusicBrainzApi.SearchType.ALBUM
                                hasSearched = false
                                searchViewModel.clearResults()
                            },
                            label = { Text("Album") }
                        )
                        FilterChip(
                            selected = searchType == MusicBrainzApi.SearchType.TRACK,
                            onClick = {
                                searchType = MusicBrainzApi.SearchType.TRACK
                                hasSearched = false
                                searchViewModel.clearResults()
                            },
                            label = { Text("Track") }
                        )
                    }
                }
                item {
                    Button(
                        onClick = {
                            hasSearched = true
                            searchViewModel.search(query, searchType)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = query.isNotBlank() && !isLoading
                    ) { Text("Search MusicBrainz") }
                }
            }
            1 -> {
                item {
                    OutlinedTextField(
                        value = catalogNumber,
                        onValueChange = {
                            catalogNumber = it
                            hasSearched = false
                            searchViewModel.clearResults()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Catalog number") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true
                    )
                }
                item {
                    Button(
                        onClick = {
                            hasSearched = true
                            searchViewModel.searchCatalogNumber(catalogNumber)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = catalogNumber.isNotBlank() && !isLoading
                    ) { Text("Search catalog number") }
                }
            }
            else -> {
                item {
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = {
                            barcode = it
                            hasSearched = false
                            searchViewModel.clearResults()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Barcode") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true
                    )
                }
                item {
                    Button(
                        onClick = {
                            hasSearched = true
                            searchViewModel.searchBarcode(barcode)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = barcode.isNotBlank() && !isLoading
                    ) { Text("Search barcode") }
                }
                item {
                    Button(
                        onClick = {
                            scannerError = null
                            val activity = context as? Activity
                            if (activity == null) {
                                scannerError = "Camera scanner is unavailable."
                            } else {
                                val options = GmsBarcodeScannerOptions.Builder()
                                    .setBarcodeFormats(
                                        Barcode.FORMAT_EAN_13,
                                        Barcode.FORMAT_EAN_8,
                                        Barcode.FORMAT_UPC_A,
                                        Barcode.FORMAT_UPC_E
                                    )
                                    .build()
                                GmsBarcodeScanning.getClient(activity, options)
                                    .startScan()
                                    .addOnSuccessListener { scanned ->
                                        val value = scanned.rawValue
                                        if (value.isNullOrBlank()) {
                                            scannerError = "No barcode was read. Try scanning again."
                                        } else {
                                            barcode = value
                                            hasSearched = true
                                            searchViewModel.searchBarcode(value)
                                        }
                                    }
                                    .addOnFailureListener { error ->
                                        scannerError = error.localizedMessage ?: "Could not scan the barcode."
                                    }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) { Text("Scan with camera") }
                }
                scannerError?.let { message ->
                    item { Text(message, color = MaterialTheme.colorScheme.error) }
                }
            }
        }
        if (isLoading) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
        }
        apiError?.let { message ->
            item { Text(message, color = MaterialTheme.colorScheme.error) }
        }
        if (hasSearched && !isLoading && apiError == null && results.isEmpty()) {
            item { Text("No results found.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(results, key = { "search-musicbrainz-${it.mbid}-${it.title}-${it.artist}" }) { album ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(album.title, style = MaterialTheme.typography.titleMedium)
                        if (album.artist.isNotBlank()) {
                            Text(album.artist, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (album.year.isNotBlank()) {
                            Text(album.year, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { selectedAlbum = album }) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add ${album.title}")
                    }
                }
            }
        }
    }

    selectedAlbum?.let { album ->
        AddSearchResultDialog(
            album = album,
            onDismiss = { selectedAlbum = null },
            onSaveWishlist = {
                searchViewModel.addToWishlist(album) { saveError = it.message }
                selectedAlbum = null
            },
            onSaveCollection = { format, condition, rating ->
                searchViewModel.addToCollection(album, format, condition, rating) {
                    saveError = it.message
                }
                selectedAlbum = null
            }
        )
    }

    saveError?.let { message ->
        AlertDialog(
            onDismissRequest = { saveError = null },
            confirmButton = { Button(onClick = { saveError = null }) { Text("OK") } },
            title = { Text("Could not save album") },
            text = { Text(message ?: "Unknown database error") }
        )
    }
}

@Composable
private fun AddSearchResultDialog(
    album: AlbumDraft,
    onDismiss: () -> Unit,
    onSaveWishlist: () -> Unit,
    onSaveCollection: (String, String, Int) -> Unit
) {
    var destination by remember { mutableStateOf("Collection") }
    var format by remember { mutableStateOf("CD") }
    var condition by remember { mutableStateOf("Good") }
    var rating by remember { mutableFloatStateOf(0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add ${album.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = destination == "Wishlist",
                        onClick = { destination = "Wishlist" },
                        label = { Text("Wishlist") }
                    )
                    FilterChip(
                        selected = destination == "Collection",
                        onClick = { destination = "Collection" },
                        label = { Text("Collection") }
                    )
                }
                if (destination == "Collection") {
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
            }
        },
        confirmButton = {
            Button(onClick = {
                if (destination == "Wishlist") onSaveWishlist()
                else onSaveCollection(format, condition, rating.toInt())
            }) { Text("Add") }
        },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}
