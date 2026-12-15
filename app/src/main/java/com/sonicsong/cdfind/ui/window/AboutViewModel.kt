package com.sonicsong.cdfind.ui.window

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sonicsong.cdfind.CdfindApplication
import com.sonicsong.cdfind.data.repository.CsvTransferRepository
import com.sonicsong.cdfind.data.local.Album
import com.sonicsong.cdfind.data.local.CollectionEntry
import com.sonicsong.cdfind.data.local.Track
import com.sonicsong.cdfind.data.local.WishlistEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AboutViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as CdfindApplication
    private val database = app.database
    private val csvTransferRepository = CsvTransferRepository(database)

    val albums: StateFlow<List<Album>> = database.albumDao().observeAlbums().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val tracks: StateFlow<List<Track>> = database.trackDao().observeTracks().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val collection: StateFlow<List<CollectionEntry>> = database.collectionEntryDao().observeCollection().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val wishlist: StateFlow<List<WishlistEntry>> = database.wishlistEntryDao().observeWishlist().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    fun exportCollection(uri: Uri, onComplete: () -> Unit, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val csv = csvTransferRepository.exportCollection()
                val output = app.contentResolver.openOutputStream(uri)
                    ?: error("Could not open the selected file for writing")
                output.bufferedWriter(Charsets.UTF_8).use { it.write(csv) }
            }.onSuccess { onComplete() }.onFailure(onError)
        }
    }

    fun exportWishlist(uri: Uri, onComplete: () -> Unit, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val csv = csvTransferRepository.exportWishlist()
                val output = app.contentResolver.openOutputStream(uri)
                    ?: error("Could not open the selected file for writing")
                output.bufferedWriter(Charsets.UTF_8).use { it.write(csv) }
            }.onSuccess { onComplete() }.onFailure(onError)
        }
    }

    fun importCollection(uri: Uri, onComplete: (Int) -> Unit, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val input = app.contentResolver.openInputStream(uri)
                    ?: error("Could not open the selected file for reading")
                input.bufferedReader(Charsets.UTF_8).use { csvTransferRepository.importCollection(it.readText()) }
            }.onSuccess(onComplete).onFailure(onError)
        }
    }

    fun importWishlist(uri: Uri, onComplete: (Int) -> Unit, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val input = app.contentResolver.openInputStream(uri)
                    ?: error("Could not open the selected file for reading")
                input.bufferedReader(Charsets.UTF_8).use { csvTransferRepository.importWishlist(it.readText()) }
            }.onSuccess(onComplete).onFailure(onError)
        }
    }
}
