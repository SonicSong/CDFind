package com.sonicsong.cdfind.ui.window

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun StatisticsWindow() {
    val statisticsViewModel: StatisticsViewModel = viewModel()
    val collectionStatistics by statisticsViewModel.collectionStatistics.collectAsState()
    val wishlistCount by statisticsViewModel.wishlistCount.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Collection overview", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("A home for collection insights as your library grows.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    "Albums",
                    collectionStatistics.albumCount.toString(),
                    "in collection",
                    Modifier.weight(1f)
                )
                SummaryCard(
                    "Wishlist",
                    wishlistCount.toString(),
                    "to discover",
                    Modifier.weight(1f)
                )
            }
        }
        item { StatisticsBreakdown("Formats", collectionStatistics.formatCounts) }
        item {
            StatisticsBreakdown(
                "Artists (${collectionStatistics.artistCounts.size})",
                collectionStatistics.artistCounts
            )
        }
        item { StatisticsBreakdown("Decades", collectionStatistics.decadeCounts) }
    }
}

@Composable
private fun StatisticsBreakdown(title: String, counts: Map<String, Int>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (counts.isEmpty()) {
                Text("No data yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                counts.toList()
                    .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first })
                    .forEach { (label, count) ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(label, modifier = Modifier.weight(1f))
                            Text(count.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
            }
        }
    }
}
