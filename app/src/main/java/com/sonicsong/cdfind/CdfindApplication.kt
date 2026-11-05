package com.sonicsong.cdfind

import android.app.Application
import com.sonicsong.cdfind.data.local.CdfDatabase

class CdfindApplication : Application() {
    val database: CdfDatabase by lazy {
        CdfDatabase.getInstance(this)
    }

    override fun onCreate() {
        super.onCreate()

        // Build the singleton during application startup. Room creates the
        // database file and schema automatically when it is first opened.
        database
    }
}
