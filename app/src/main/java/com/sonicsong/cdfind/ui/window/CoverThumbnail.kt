package com.sonicsong.cdfind.ui.window

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

@Composable
fun CoverThumbnail(coverImage: String, contentDescription: String?, modifier: Modifier = Modifier) {
    val bitmap = remember(coverImage) {
        if (coverImage.isBlank()) null
        else try {
            val bytes = Base64.decode(coverImage, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(72.dp)
                .clip(RoundedCornerShape(6.dp))
        )
    } else {
        Surface(
            modifier = modifier.size(72.dp),
            shape = RoundedCornerShape(6.dp),
            color = androidx.compose.ui.graphics.Color(0xFFE0E0E0)
        ) {}
    }
}
