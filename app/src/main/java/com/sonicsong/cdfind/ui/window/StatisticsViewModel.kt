package com.sonicsong.cdfind.ui.window

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sonicsong.cdfind.CdfindApplication
import com.sonicsong.cdfind.data.repository.CollectionStatistics
import com.sonicsong.cdfind.data.repository.StatisticsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StatisticsRepository(
        (application as CdfindApplication).database
    )

    val collectionStatistics: StateFlow<CollectionStatistics> = repository.collectionStatistics.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        CollectionStatistics(0, emptyMap(), emptyMap(), emptyMap())
    )

    val wishlistCount: StateFlow<Int> = repository.wishlistCount.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        0
    )

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.AndroidViewModelFactory(application) {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(StatisticsViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return StatisticsViewModel(application) as T
                    }
                    return super.create(modelClass)
                }
            }
    }
}
