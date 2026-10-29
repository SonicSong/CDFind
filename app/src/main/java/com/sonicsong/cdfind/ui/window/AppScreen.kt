package com.sonicsong.cdfind.ui.window

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppScreen(
    val title: String,
    val label: String,
    val icon: ImageVector
) {
    Collection("Collection", "Collection", Icons.Outlined.LibraryMusic),
    Wishlist("Wishlist", "Wishlist", Icons.Outlined.FavoriteBorder),
    Search("Find an album", "Search", Icons.Outlined.Search),
    Statistics("Statistics", "Stats", Icons.Outlined.ShowChart),
    About("About CDFind", "About", Icons.Outlined.Info)
}
