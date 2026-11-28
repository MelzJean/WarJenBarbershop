package com.business.haircut.warjenbarbershop.core.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Lightweight Dispatchers.IO JSON HTTP client using standard HttpURLConnection.
 */
class JsonHttpClient {

    suspend fun request(
        url: String,
        method: String,
        jsonBody: String? = null,
        bearerToken: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            var currentUrl = url
            var currentMethod = method
            var currentBody = jsonBody
            var redirects = 0
            while (true) {
                val connection = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    requestMethod = currentMethod
                    connectTimeout = 15_000
                    readTimeout = 20_000
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("Accept", "application/json")
                    if (!bearerToken.isNullOrBlank()) {
                        setRequestProperty("Authorization", "Bearer $bearerToken")
                    }
                    extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
                    if (currentBody != null) {
                        doOutput = true
                        OutputStreamWriter(outputStream, Charsets.UTF_8).use { it.write(currentBody) }
                    }
                }
                val code = connection.responseCode
                if (code in listOf(301, 302, 303, 307, 308) && redirects < 5) {
                    val location = connection.getHeaderField("Location")
                    connection.disconnect()
                    if (!location.isNullOrBlank()) {
                        currentUrl = location
                        if (code in listOf(301, 302, 303)) {
                            currentMethod = "GET"
                            currentBody = null
                        }
                        redirects++
                        continue
                    }
                }
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                connection.disconnect()
                if (code !in 200..299) {
                    error("HTTP $code: $body")
                }
                return@runCatching body
            }
            ""
        }
    }
}
