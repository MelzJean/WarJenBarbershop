package com.business.haircut.warjenbarbershop.data.remote

import android.net.Uri
import com.business.haircut.warjenbarbershop.core.network.BackendConfig
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Supabase REST & Storage client for the haircut_gallery table and haircut-gallery bucket.
 */
class RemoteGalleryClient(
    private val httpClient: JsonHttpClient,
    private val sessionStorage: SessionStorage? = null
) {

    private fun restBase(): String? =
        if (BackendConfig.useRemoteBackend && BackendConfig.sqlApiBaseUrl.isNotBlank()) {
            BackendConfig.sqlApiBaseUrl.trimEnd('/')
        } else null

    private fun storageBase(): String? =
        restBase()?.replace("/rest/v1", "/storage/v1")

    private fun headers(): Map<String, String> = buildMap {
        if (BackendConfig.supabaseAnonKey.isNotBlank()) put("apikey", BackendConfig.supabaseAnonKey)
        put("Prefer", "return=representation")
    }

    suspend fun fetchGallery(): String? {
        val base = restBase() ?: return null
        return httpClient.request("$base/haircut_gallery?select=*&order=created_at.desc", "GET", null, null, headers()).getOrNull()
    }

    suspend fun uploadImage(fileName: String, bytes: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val sBase = storageBase() ?: error("Supabase storage URL not configured.")
            val safeFile = Uri.encode(fileName)
            val uploadUrl = "$sBase/object/haircut-gallery/$safeFile"
            val token = BackendConfig.supabaseAnonKey.takeIf { it.isNotBlank() && it.count { ch -> ch == '.' } == 2 }
            val conn = (URL(uploadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 15_000
                doOutput = true
                setRequestProperty("Content-Type", "image/jpeg")
                if (!token.isNullOrBlank()) setRequestProperty("Authorization", "Bearer $token")
                if (BackendConfig.supabaseAnonKey.isNotBlank()) setRequestProperty("apikey", BackendConfig.supabaseAnonKey)
                outputStream.use { it.write(bytes) }
            }
            val code = conn.responseCode
            val err = if (code in 200..299) "" else conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            conn.disconnect()
            if (code !in 200..299) error("Upload failed ($code): $err")
            "$sBase/object/public/haircut-gallery/$safeFile"
        }
    }

    suspend fun insertCut(title: String, category: String, imageUrl: String, barberName: String): Result<String> {
        val base = restBase() ?: return Result.success("[]")
        val payload = JSONObject()
            .put("title", title)
            .put("category", category)
            .put("image_url", imageUrl)
            .put("barber_name", barberName)
            .toString()
        val bearer = BackendConfig.supabaseAnonKey.takeIf { it.isNotBlank() && it.count { ch -> ch == '.' } == 2 }
        return httpClient.request("$base/haircut_gallery", "POST", payload, bearer, headers())
    }

    suspend fun deleteCut(id: String): Result<String> {
        val base = restBase() ?: return Result.success("")
        val bearer = BackendConfig.supabaseAnonKey.takeIf { it.isNotBlank() && it.count { ch -> ch == '.' } == 2 }
        return httpClient.request("$base/haircut_gallery?id=eq.${Uri.encode(id)}", "DELETE", null, bearer, headers())
    }
}
