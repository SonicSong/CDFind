package com.sonicsong.cdfind

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sonicsong.cdfind.ui.theme.CDFindTheme
import com.sonicsong.cdfind.ui.window.CDFindApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CDFindTheme {
                CDFindApp()
            }
        }
    }
}
