package com.business.haircut.warjenbarbershop.data.remote

import android.net.Uri
import com.business.haircut.warjenbarbershop.core.network.BackendConfig
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.StaffUser
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/**
 * Firebase Auth REST client + SessionStorage persistence.
 */
class FirebaseAuthRepository(
    private val httpClient: JsonHttpClient,
    private val sessionStorage: SessionStorage,
    sqlApiClient: SqlApiClient? = null
) : AuthRepository {

    private val profileResolver = StaffProfileResolver(sqlApiClient)
    private val _currentStaff = MutableStateFlow(sessionStorage.loadStaff())
    override val currentStaff: StateFlow<StaffUser?> = _currentStaff.asStateFlow()

    override suspend fun signIn(
        identifier: String,
        pinOrPassword: String,
        isDevMode: Boolean
    ): Result<StaffUser> {
        if (identifier.isBlank() || pinOrPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter your email and password."))
        }
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank()) {
            return Result.failure(IllegalStateException(UNAVAILABLE_ERROR))
        }
        val email = identifier.trim()
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${BackendConfig.firebaseApiKey}"
        val payload = JSONObject().put("email", email).put("password", pinOrPassword).put("returnSecureToken", true).toString()
        return httpClient.request(url, "POST", payload).map { body ->
            val json = JSONObject(body)
            val jwt = json.optString("idToken", "")
            val refreshToken = json.optString("refreshToken", "")
            val displayName = json.optString("displayName", "").ifBlank { email.substringBefore("@") }
            val staff = profileResolver.resolve(email, displayName) ?: throw IllegalStateException(STAFF_ACCESS_ERROR)
            sessionStorage.saveSession(jwt, staff, refreshToken)
            _currentStaff.value = staff
            staff
        }.recoverCatching { err ->
            if (err.message == STAFF_ACCESS_ERROR) throw err
            val raw = err.message.orEmpty()
            val fbMsg = runCatching {
                JSONObject(raw.substringAfter("HTTP ").substringAfter(": ")).optJSONObject("error")?.optString("message")
            }.getOrNull().orEmpty()
            throw IllegalStateException(
                when {
                    fbMsg.contains("INVALID_LOGIN_CREDENTIALS", true) ||
                        fbMsg.contains("INVALID_PASSWORD", true) ||
                        fbMsg.contains("EMAIL_NOT_FOUND", true) ->
                        "Incorrect email or PIN. Check your credentials and try again."
                    fbMsg.contains("INVALID_EMAIL", true) -> "Enter a valid email address."
                    fbMsg.contains("TOO_MANY_ATTEMPTS", true) -> "Too many failed attempts. Please wait a moment and try again."
                    else -> "Sign in failed. Please try again."
                }
            )
        }
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<StaffUser> {
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Enter name, email, and a 6+ character password."))
        }
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank()) {
            return Result.failure(IllegalStateException(UNAVAILABLE_ERROR))
        }
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=${BackendConfig.firebaseApiKey}"
        val payload = JSONObject().put("email", cleanEmail).put("password", password).put("returnSecureToken", true).toString()
        return httpClient.request(url, "POST", payload).map { body ->
            val json = JSONObject(body)
            val jwt = json.optString("idToken", "")
            val refreshToken = json.optString("refreshToken", "")
            if (jwt.isNotBlank()) {
                val updateUrl = "https://identitytoolkit.googleapis.com/v1/accounts:update?key=${BackendConfig.firebaseApiKey}"
                val updatePayload = JSONObject().put("idToken", jwt).put("displayName", cleanName).toString()
                httpClient.request(updateUrl, "POST", updatePayload)
            }
            val staff = profileResolver.resolve(cleanEmail, cleanName) ?: throw IllegalStateException(STAFF_ACCESS_ERROR)
            sessionStorage.saveSession(jwt, staff, refreshToken)
            _currentStaff.value = staff
            staff
        }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<StaffUser> {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank()) {
            return Result.failure(IllegalStateException(UNAVAILABLE_ERROR))
        }
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithIdp?key=${BackendConfig.firebaseApiKey}"
        val payload = JSONObject()
            .put("postBody", "id_token=${Uri.encode(idToken)}&providerId=google.com")
            .put("requestUri", "http://localhost")
            .put("returnIdpCredential", true)
            .put("returnSecureToken", true)
            .toString()
        return httpClient.request(url, "POST", payload).map { body ->
            val json = JSONObject(body)
            val jwt = json.optString("idToken", "")
            val refreshToken = json.optString("refreshToken", "")
            val email = json.optString("email", "")
            val displayName = json.optString("displayName", "").ifBlank { json.optString("fullName", "") }.ifBlank { email.substringBefore("@") }
            val staff = profileResolver.resolve(email, displayName) ?: throw IllegalStateException(STAFF_ACCESS_ERROR)
            sessionStorage.saveSession(jwt, staff, refreshToken)
            _currentStaff.value = staff
            staff
        }.recoverCatching { err ->
            if (err.message == STAFF_ACCESS_ERROR) throw err
            val raw = err.message.orEmpty()
            val fbMsg = runCatching {
                JSONObject(raw.substringAfter("HTTP ").substringAfter(": ")).optJSONObject("error")?.optString("message")
            }.getOrNull()
            throw IllegalStateException(
                when {
                    fbMsg?.contains("OPERATION_NOT_ALLOWED", true) == true ->
                        "Google Sign-In is not enabled right now."
                    fbMsg?.contains("INVALID_IDP_RESPONSE", true) == true ->
                        "Google Sign-In could not be verified. Please try again."
                    else -> "Google Sign-In failed. Please try again."
                }
            )
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank()) {
            return Result.success(Unit)
        }
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:sendOobCode?key=${BackendConfig.firebaseApiKey}"
        val payload = JSONObject()
            .put("requestType", "PASSWORD_RESET")
            .put("email", email.trim())
            .toString()
        return httpClient.request(url, "POST", payload).map { }
    }

    override suspend fun restoreSession(): StaffUser? {
        val staff = sessionStorage.loadStaff() ?: return null
        val refreshToken = sessionStorage.getRefreshToken()
        if (BackendConfig.useRemoteBackend && BackendConfig.firebaseApiKey.isNotBlank() && !refreshToken.isNullOrBlank()) {
            val url = "https://securetoken.googleapis.com/v1/token?key=${BackendConfig.firebaseApiKey}"
            val payload = JSONObject()
                .put("grant_type", "refresh_token")
                .put("refresh_token", refreshToken)
                .toString()
            val refreshed = httpClient.request(url, "POST", payload).mapCatching { body ->
                val json = JSONObject(body)
                val freshJwt = json.optString("id_token", "")
                require(freshJwt.isNotBlank()) { "Missing refreshed id_token" }
                val freshRefresh = json.optString("refresh_token", refreshToken)
                freshJwt to freshRefresh
            }.getOrNull()
            if (refreshed == null) {
                sessionStorage.clear()
                _currentStaff.value = null
                return null
            }
            sessionStorage.saveSession(refreshed.first, staff, refreshed.second)
        }
        _currentStaff.value = staff
        return staff
    }

    override suspend fun signOut() {
        _currentStaff.value = null
        sessionStorage.clear()
    }

    override suspend fun deleteAccount(idToken: String): Result<Unit> {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank() || idToken.isBlank()) {
            return Result.success(Unit)
        }
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:delete?key=${BackendConfig.firebaseApiKey}"
        return httpClient.request(url, "POST", JSONObject().put("idToken", idToken).toString()).map { }
    }

    private companion object {
        const val STAFF_ACCESS_ERROR = "This account is not set up for staff access. Ask Admin to check your profile."
        const val UNAVAILABLE_ERROR = "Sign-in is not available right now."
    }
}
