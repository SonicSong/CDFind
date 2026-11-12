package com.sonicsong.cdfind.data.repository

import com.sonicsong.cdfind.data.local.CdfDatabase

class StatisticsRepository(database: CdfDatabase) {
    val collectionCount = database.collectionEntryDao().observeCollectionCount()
    val wishlistCount = database.wishlistEntryDao().observeWishlistCount()
}
