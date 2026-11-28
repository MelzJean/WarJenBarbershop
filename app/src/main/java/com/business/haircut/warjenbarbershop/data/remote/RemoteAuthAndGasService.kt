package com.business.haircut.warjenbarbershop.data.remote

import android.net.Uri
import com.business.haircut.warjenbarbershop.core.network.BackendConfig
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.StaffRole
import com.business.haircut.warjenbarbershop.domain.model.StaffUser
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/**
 * Firebase Auth REST client + SessionStorage persistence.
 */
class FirebaseAuthRepository(
    private val httpClient: JsonHttpClient,
    private val sessionStorage: SessionStorage
) : AuthRepository {

    private val _currentStaff = MutableStateFlow(sessionStorage.loadStaff())
    override val currentStaff: StateFlow<StaffUser?> = _currentStaff.asStateFlow()

    override suspend fun signIn(
        identifier: String,
        pinOrPassword: String,
        isDevMode: Boolean
    ): Result<StaffUser> {
        if (!isDevMode && (identifier.isBlank() || pinOrPassword.isBlank())) {
            return Result.failure(IllegalArgumentException("Enter your barber ID or email and password."))
        }
        val email = identifier.trim().ifBlank { "user@warjen.com" }
        val devStaff = StaffUser("barber-01", email.substringBefore("@"), email, "01", StaffRole.MASTER)
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank()) {
            sessionStorage.saveSession("dev-jwt-token", devStaff)
            _currentStaff.value = devStaff
            return Result.success(devStaff)
        }
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=${BackendConfig.firebaseApiKey}"
        val payload = JSONObject().put("email", email).put("password", pinOrPassword).put("returnSecureToken", true).toString()
        return httpClient.request(url, "POST", payload).map { body ->
            val json = JSONObject(body)
            val jwt = json.optString("idToken", "")
            val refreshToken = json.optString("refreshToken", "")
            val displayName = json.optString("displayName", "").ifBlank { email.substringBefore("@") }
            val staff = StaffUser("barber-01", displayName, email, "01", StaffRole.MASTER)
            sessionStorage.saveSession(jwt, staff, refreshToken)
            _currentStaff.value = staff
            staff
        }.recoverCatching { err ->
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
                    fbMsg.contains("INVALID_EMAIL", true) ->
                        "Enter a valid email address."
                    fbMsg.contains("TOO_MANY_ATTEMPTS", true) ->
                        "Too many failed attempts. Please wait a moment and try again."
                    fbMsg.isNotBlank() -> "Sign in failed: $fbMsg"
                    else -> raw.ifBlank { "Sign in failed." }
                }
            )
        }
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<StaffUser> {
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            return Result.failure(IllegalArgumentException("Enter name, email, and a 6+ character password."))
        }
        val staff = StaffUser("barber-01", name.trim(), email.trim(), "01", StaffRole.MASTER)
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank()) {
            sessionStorage.saveSession("dev-jwt-token", staff)
            _currentStaff.value = staff
            return Result.success(staff)
        }
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=${BackendConfig.firebaseApiKey}"
        val payload = JSONObject().put("email", staff.email).put("password", password).put("returnSecureToken", true).toString()
        return httpClient.request(url, "POST", payload).map { body ->
            val json = JSONObject(body)
            val jwt = json.optString("idToken", "")
            val refreshToken = json.optString("refreshToken", "")
            if (jwt.isNotBlank()) {
                val updateUrl = "https://identitytoolkit.googleapis.com/v1/accounts:update?key=${BackendConfig.firebaseApiKey}"
                val updatePayload = JSONObject().put("idToken", jwt).put("displayName", staff.name).toString()
                httpClient.request(updateUrl, "POST", updatePayload)
            }
            sessionStorage.saveSession(jwt, staff, refreshToken)
            _currentStaff.value = staff
            staff
        }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<StaffUser> {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank()) {
            return Result.failure(IllegalStateException("Google Sign-In requires Credential Manager SDK setup."))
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
            val email = json.optString("email", "staff@warjen.com")
            val displayName = json.optString("displayName", "").ifBlank { json.optString("fullName", "") }.ifBlank { email.substringBefore("@") }
            val staff = StaffUser("barber-01", displayName, email, "01", StaffRole.MASTER)
            sessionStorage.saveSession(jwt, staff, refreshToken)
            _currentStaff.value = staff
            staff
        }.recoverCatching { err ->
            val raw = err.message.orEmpty()
            val fbMsg = runCatching {
                JSONObject(raw.substringAfter("HTTP ").substringAfter(": ")).optJSONObject("error")?.optString("message")
            }.getOrNull()
            throw IllegalStateException(
                when {
                    fbMsg?.contains("OPERATION_NOT_ALLOWED", true) == true ->
                        "Enable Google Sign-In in Firebase Console → Authentication → Sign-in method."
                    fbMsg?.contains("INVALID_IDP_RESPONSE", true) == true ->
                        "Google token rejected by Firebase. Check Web Client ID & SHA-1 in Firebase Console."
                    !fbMsg.isNullOrBlank() -> "Google Sign-In failed: $fbMsg"
                    else -> raw.ifBlank { "Google Sign-In failed." }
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
            httpClient.request(url, "POST", payload).onSuccess { body ->
                val json = JSONObject(body)
                val freshJwt = json.optString("id_token", "")
                val freshRefresh = json.optString("refresh_token", refreshToken)
                if (freshJwt.isNotBlank()) {
                    sessionStorage.saveSession(freshJwt, staff, freshRefresh)
                }
            }
        }
        _currentStaff.value = staff
        return staff
    }

    override suspend fun signOut() {
        _currentStaff.value = null
        sessionStorage.clear()
    }
}

/**
 * Google Apps Script (doPost -> GmailApp) email engine client.
 */
class GasEmailEngineService(
    private val httpClient: JsonHttpClient
) : EmailEngineService {

    override suspend fun sendPinResetCode(email: String, code: String, name: String): Result<Unit> =
        postToGas(
            JSONObject()
                .put("email", email)
                .put("code", code)
                .put("name", name)
                .put("action", "RESET_PIN")
        )

    override suspend fun sendPayoutStatement(barberId: String, amount: Double, destination: String): Result<Unit> =
        postToGas(
            JSONObject()
                .put("barber_id", barberId)
                .put("amount", amount)
                .put("destination", destination)
                .put("action", "PAYOUT_STATEMENT")
        )

    override suspend fun sendNoShowWarning(clientId: String): Result<Unit> =
        postToGas(JSONObject().put("client_id", clientId).put("action", "NO_SHOW_WARNING"))

    override suspend fun sendBookingConfirmation(
        clientEmail: String,
        clientName: String,
        serviceTitle: String,
        barberName: String,
        appointmentTime: String,
        price: String
    ): Result<Unit> =
        postToGas(
            JSONObject()
                .put("action", "CUSTOMER_BOOKING_CONFIRMATION")
                .put("clientEmail", clientEmail)
                .put("clientName", clientName)
                .put("serviceTitle", serviceTitle)
                .put("barberName", barberName)
                .put("appointmentTime", appointmentTime)
                .put("price", price)
        )

    override suspend fun sendCancellationOrReschedule(email: String, service: String, newSlot: String): Result<Unit> =
        postToGas(JSONObject().put("email", email).put("service", service).put("slot", newSlot).put("action", "BOOKING_RESCHEDULE"))

    override suspend fun sendAccountDeletionNotice(email: String): Result<Unit> =
        postToGas(JSONObject().put("email", email).put("action", "ACCOUNT_DELETED"))

    override suspend fun toggleDailyReport(barberId: String, enabled: Boolean): Result<Unit> =
        postToGas(JSONObject().put("barber_id", barberId).put("enabled", enabled).put("action", "TOGGLE_DAILY_REPORT"))

    suspend fun deleteFirebaseAccount(idToken: String): Result<Unit> {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseApiKey.isBlank() || idToken.isBlank()) {
            return Result.success(Unit)
        }
        val url = "https://identitytoolkit.googleapis.com/v1/accounts:delete?key=${BackendConfig.firebaseApiKey}"
        return httpClient.request(url, "POST", JSONObject().put("idToken", idToken).toString()).map { }
    }

    private suspend fun postToGas(payload: JSONObject): Result<Unit> {
        if (!BackendConfig.useRemoteBackend || BackendConfig.gasWebhookUrl.isBlank()) {
            return Result.success(Unit)
        }
        return httpClient.request(BackendConfig.gasWebhookUrl, "POST", payload.toString()).mapCatching { body ->
            val trimmed = body.trimStart()
            if (trimmed.startsWith("<")) {
                error("Email script blocked request. Redeploy Google Apps Script with 'Execute as: Me' and 'Who has access: Anyone'.")
            }
            val json = runCatching { JSONObject(trimmed) }.getOrNull()
            if (json != null && (json.optBoolean("ok", true) == false || json.optString("status").equals("error", true))) {
                error(json.optString("error").ifBlank { json.optString("message", "Email script failed to send code.") })
            }
        }
    }
}
