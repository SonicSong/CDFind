package com.sonicsong.cdfind.ui.window

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun AboutWindow() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("CDFind", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Your personal music collection", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            FeatureHint(
                "Built for collectors",
                "Manage albums you own and albums you want to buy, with room for format, condition, rating, notes, and prices."
            )
        }
        item {
            FeatureHint(
                "Data sources",
                "Album metadata will come from MusicBrainz and cover art from the Cover Art Archive."
            )
        }
        item { Text("Version 1.0", color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
