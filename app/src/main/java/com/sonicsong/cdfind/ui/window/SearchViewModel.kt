package com.sonicsong.cdfind.ui.window

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sonicsong.cdfind.CdfindApplication
import com.sonicsong.cdfind.data.AlbumDraft
import com.sonicsong.cdfind.data.repository.CollectionRepository
import com.sonicsong.cdfind.data.repository.WishlistRepository
import com.sonicsong.cdfind.data.MusicBrainzAlbumSource
import com.sonicsong.cdfind.data.remote.MusicBrainzApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.SocketException
import java.net.UnknownHostException

class SearchViewModel(application: Application) : AndroidViewModel(application) {
    private val api = MusicBrainzApi()
    private val database = (application as CdfindApplication).database
    private val wishlistRepository = WishlistRepository(database, MusicBrainzAlbumSource())
    private val collectionRepository = CollectionRepository(database, MusicBrainzAlbumSource())

    private var searchGeneration = 0

    private val _results = MutableStateFlow<List<AlbumDraft>>(emptyList())
    val results: StateFlow<List<AlbumDraft>> = _results.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun clearResults() {
        searchGeneration++
        _results.value = emptyList()
        _error.value = null
        _isLoading.value = false
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun search(query: String, type: MusicBrainzApi.SearchType) {
        startSearch(query) { api.search(it, type) }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun searchCatalogNumber(query: String) {
        startSearch(query) { api.searchByCatalogNumber(it) }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun searchBarcode(query: String) {
        startSearch(query) { api.searchByBarcode(it) }
    }

    private fun startSearch(query: String, search: suspend (String) -> List<AlbumDraft>) {
        val requestGeneration = ++searchGeneration
        viewModelScope.launch {
            executeSearch(query, requestGeneration, search)
        }
    }

    private suspend fun executeSearch(
        query: String,
        requestGeneration: Int,
        search: suspend (String) -> List<AlbumDraft>
    ) {
        if (!isOnline()) {
            _results.value = emptyList()
            _error.value = "No connection to the internet"
            _isLoading.value = false
            return
        }

        _isLoading.value = true
        _error.value = null
        try {
            val found = search(query)
            if (requestGeneration == searchGeneration) {
                _results.value = found
            }
        } catch (t: Throwable) {
            if (requestGeneration == searchGeneration) {
                _results.value = emptyList()
                _error.value = when (t) {
                    is UnknownHostException, is SocketException -> "No connection to the internet"
                    else -> t.message ?: "MusicBrainz search failed"
                }
            }
        } finally {
            if (requestGeneration == searchGeneration) {
                _isLoading.value = false
            }
        }
    }

    private fun isOnline(): Boolean {
        val manager = getApplication<Application>().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun addToWishlist(draft: AlbumDraft, onError: (Throwable) -> Unit) {
        viewModelScope.launch {
            runCatching { wishlistRepository.addToWishlist(draft) }.onFailure(onError)
        }
    }

    fun addToCollection(
        draft: AlbumDraft,
        format: String,
        condition: String,
        rating: Int,
        onError: (Throwable) -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                collectionRepository.addToCollection(draft, format, condition, rating)
            }.onFailure(onError)
        }
    }
}
