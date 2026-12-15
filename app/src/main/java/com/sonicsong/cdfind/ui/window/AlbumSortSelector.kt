package com.sonicsong.cdfind.ui.window

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

enum class AlbumSortOrder(val label: String) {
    TITLE("Title (A–Z)"),
    ARTIST("Artist (A–Z)"),
    NEWEST_YEAR("Newest year"),
    OLDEST_YEAR("Oldest year"),
    HIGHEST_RATING("Rating (highest first)"),
    LOWEST_RATING("Rating (lowest first)")
}

@Composable
fun AlbumSortSelector(
    selectedOrder: AlbumSortOrder,
    includeRating: Boolean = false,
    onOrderSelected: (AlbumSortOrder) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val orders = remember(includeRating) {
        AlbumSortOrder.entries.filter {
            includeRating || (it != AlbumSortOrder.HIGHEST_RATING && it != AlbumSortOrder.LOWEST_RATING)
        }
    }

    androidx.compose.foundation.layout.Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text("Sort: ${selectedOrder.label}")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            orders.forEach { order ->
                DropdownMenuItem(
                    text = { Text(order.label) },
                    onClick = {
                        onOrderSelected(order)
                        expanded = false
                    }
                )
            }
        }
    }
}
