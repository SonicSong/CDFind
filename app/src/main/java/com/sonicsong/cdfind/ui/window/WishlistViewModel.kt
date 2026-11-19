package com.sonicsong.cdfind.ui.window

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sonicsong.cdfind.CdfindApplication
import com.sonicsong.cdfind.data.AlbumDraft
import com.sonicsong.cdfind.data.MusicBrainzAlbumSource
import com.sonicsong.cdfind.data.repository.WishlistRepository
import com.sonicsong.cdfind.data.local.WishlistAlbum
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WishlistViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = WishlistRepository(
        (application as CdfindApplication).database,
        MusicBrainzAlbumSource()
    )

    val wishlist: StateFlow<List<WishlistAlbum>> = repository.wishlist.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun addManualAlbum(draft: AlbumDraft, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching { repository.addToWishlist(draft) }
                .onFailure(onError)
        }
    }

    fun deleteAlbum(entry: WishlistAlbum, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching { repository.deleteFromWishlist(entry) }.onFailure(onError)
        }
    }

    fun moveToCollection(
        entry: WishlistAlbum,
        format: String,
        condition: String,
        rating: Int,
        onError: (Throwable) -> Unit
    ) {
        viewModelScope.launch {
            runCatching { repository.moveToCollection(entry, format, condition, rating) }
                .onFailure(onError)
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.AndroidViewModelFactory(application) {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(WishlistViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return WishlistViewModel(application) as T
                    }
                    return super.create(modelClass)
                }
            }
    }
}
