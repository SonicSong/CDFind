package com.sonicsong.cdfind.ui.window

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sonicsong.cdfind.CdfindApplication
import com.sonicsong.cdfind.data.local.Album
import com.sonicsong.cdfind.data.local.CollectionEntry
import com.sonicsong.cdfind.data.local.Track
import com.sonicsong.cdfind.data.local.WishlistEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AboutViewModel(application: Application) : AndroidViewModel(application) {
    private val database = (application as CdfindApplication).database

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
}
