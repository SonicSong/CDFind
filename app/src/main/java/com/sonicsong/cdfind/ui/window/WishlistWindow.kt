package com.sonicsong.cdfind.ui.window

import androidx.compose.runtime.Composable

@Composable
fun WishlistWindow() {
    EmptyWindow(
        title = "Your wishlist is empty",
        message = "Keep track of albums you want to buy, along with notes and target prices.",
        action = "Find an album"
    )
}
