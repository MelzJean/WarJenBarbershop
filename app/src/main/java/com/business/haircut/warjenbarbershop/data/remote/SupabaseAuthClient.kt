package com.business.haircut.warjenbarbershop.data.remote

import com.business.haircut.warjenbarbershop.core.network.BackendConfig
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import org.json.JSONObject

/**
 * Silent Supabase anonymous Auth REST client (no password/email UI).
 */
class SupabaseAuthClient(
    private val httpClient: JsonHttpClient,
    private val sessionStorage: SessionStorage
) {
    private fun authBaseUrl(): String? {
        if (!BackendConfig.useRemoteBackend || BackendConfig.sqlApiBaseUrl.isBlank() || BackendConfig.supabaseAnonKey.isBlank()) {
            return null
        }
        val sql = BackendConfig.sqlApiBaseUrl.trimEnd('/')
        return if (sql.endsWith("/rest/v1")) "${sql.removeSuffix("/rest/v1")}/auth/v1" else "$sql/auth/v1"
    }

    private fun authHeaders(): Map<String, String> = mapOf("apikey" to BackendConfig.supabaseAnonKey)

    suspend fun ensureAnonymousSession(fullName: String): Result<String> {
        val existingUid = sessionStorage.getSupabaseUid()
        val existingToken = sessionStorage.getSupabaseAccessToken()
        val existingRefresh = sessionStorage.getSupabaseRefreshToken()
        if (!existingUid.isNullOrBlank() && !existingRefresh.isNullOrBlank()) {
            val refreshed = refreshSession(fullName)
            if (refreshed.isSuccess || !isTerminalAuthFailure(refreshed.exceptionOrNull())) {
                return refreshed
            }
        } else if (!existingUid.isNullOrBlank() || !existingToken.isNullOrBlank() || !existingRefresh.isNullOrBlank()) {
            sessionStorage.clear()
        }
        val savedRefresh = sessionStorage.loadSavedRefreshTokenForName(fullName)
        if (!savedRefresh.isNullOrBlank()) {
            val restored = refreshSession(fullName, overrideRefreshToken = savedRefresh)
            if (restored.isSuccess || !isTerminalAuthFailure(restored.exceptionOrNull())) {
                return restored
            }
            sessionStorage.removeSavedAuthForName(fullName)
        }
        val authBase = authBaseUrl() ?: return Result.failure(IllegalStateException("Sign-in is not available right now."))
        val result = httpClient.request("$authBase/signup", "POST", "{}", null, authHeaders())
        return parseAndPersist(result, fullName)
    }

    suspend fun refreshSession(overrideName: String? = null, overrideRefreshToken: String? = null): Result<String> {
        val authBase = authBaseUrl() ?: return Result.failure(IllegalStateException("Sign-in is not available right now."))
        val refreshToken = overrideRefreshToken?.takeIf { it.isNotBlank() } ?: sessionStorage.getSupabaseRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            sessionStorage.clear()
            return Result.failure(IllegalStateException("Missing refresh token."))
        }
        val payload = JSONObject().put("refresh_token", refreshToken).toString()
        val result = httpClient.request("$authBase/token?grant_type=refresh_token", "POST", payload, null, authHeaders())
        val parsed = parseAndPersist(result, overrideName ?: sessionStorage.getSupabaseFullName().orEmpty())
        if (parsed.isFailure && isTerminalAuthFailure(parsed.exceptionOrNull())) {
            sessionStorage.clear()
        }
        return parsed
    }

    private fun isTerminalAuthFailure(error: Throwable?): Boolean {
        val msg = error?.message.orEmpty()
        return msg.startsWith("HTTP 400") ||
            msg.startsWith("HTTP 401") ||
            msg.startsWith("HTTP 403") ||
            msg.contains("Missing refresh token")
    }

    private suspend fun parseAndPersist(response: Result<String>, fullName: String): Result<String> = response.mapCatching { body ->
        val json = JSONObject(body)
        val accessToken = json.optString("access_token", "").trim()
        val refreshToken = json.optString("refresh_token", "").trim()
        val uid = json.optJSONObject("user")?.optString("id", "")?.trim().orEmpty()
        require(accessToken.isNotBlank() && refreshToken.isNotBlank() && uid.isNotBlank()) {
            "Incomplete Supabase anonymous auth response"
        }
        sessionStorage.saveSupabaseSession(uid, accessToken, refreshToken, fullName)
        uid
    }
}
