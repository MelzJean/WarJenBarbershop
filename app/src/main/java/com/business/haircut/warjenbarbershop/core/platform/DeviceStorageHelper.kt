package com.business.haircut.warjenbarbershop.core.platform

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Safely clears app cache directory off the main thread.
 */
class DeviceStorageHelper(private val context: Context) {

    suspend fun clearAppCache(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            context.cacheDir.deleteRecursively()
        }.getOrDefault(false)
    }
}
