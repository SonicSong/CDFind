package com.sonicsong.cdfind.ui.window

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.sonicsong.cdfind.CdfindApplication
import com.sonicsong.cdfind.data.AlbumDraft
import com.sonicsong.cdfind.data.repository.CollectionRepository
import com.sonicsong.cdfind.data.local.CollectionAlbum
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CollectionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CollectionRepository(
        (application as CdfindApplication).database
    )

    val collection: StateFlow<List<CollectionAlbum>> = repository.collection.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    fun addManualAlbum(
        draft: AlbumDraft,
        format: String,
        condition: String,
        onError: (Throwable) -> Unit
    ) {
        viewModelScope.launch {
            runCatching { repository.addToCollection(draft, format, condition) }
                .onFailure(onError)
        }
    }

    fun updateAlbum(
        entry: CollectionAlbum,
        title: String,
        artist: String,
        format: String,
        condition: String,
        rating: Int,
        onError: (Throwable) -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                repository.updateCollection(entry, title, artist, format, condition, rating)
            }.onFailure(onError)
        }
    }

    fun deleteAlbum(entry: CollectionAlbum, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching { repository.deleteFromCollection(entry) }
                .onFailure(onError)
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.AndroidViewModelFactory(application) {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(CollectionViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return CollectionViewModel(application) as T
                    }
                    return super.create(modelClass)
                }
            }
    }
}
