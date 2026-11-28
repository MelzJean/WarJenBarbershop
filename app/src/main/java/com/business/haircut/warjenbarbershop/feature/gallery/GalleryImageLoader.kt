package com.business.haircut.warjenbarbershop.feature.gallery

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private object GalleryImageCache {
    val bitmaps = mutableMapOf<String, ImageBitmap>()
}

@Composable
internal fun rememberRemoteImage(url: String): ImageBitmap? {
    var bitmap by remember(url) { mutableStateOf(GalleryImageCache.bitmaps[url]) }
    LaunchedEffect(url) {
        if (bitmap != null || url.isBlank()) return@LaunchedEffect
        val loaded = withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 10_000
                }
                val bmp = conn.inputStream.use { BitmapFactory.decodeStream(it) }
                conn.disconnect()
                bmp?.asImageBitmap()
            }.getOrNull()
        }
        if (loaded != null) {
            GalleryImageCache.bitmaps[url] = loaded
            bitmap = loaded
        }
    }
    return bitmap
}
