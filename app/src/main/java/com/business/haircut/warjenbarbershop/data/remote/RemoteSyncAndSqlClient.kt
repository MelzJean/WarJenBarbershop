package com.business.haircut.warjenbarbershop.data.remote

import android.net.Uri
import com.business.haircut.warjenbarbershop.core.network.BackendConfig
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.ClientProfile
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import org.json.JSONObject

/**
 * Supabase PostgREST client preferring verified session tokens and blocking unauthenticated writes.
 */
class SqlApiClient(
    private val httpClient: JsonHttpClient,
    private val sessionStorage: SessionStorage
) {
    val shopClient = ShopSqlClient(httpClient, sessionStorage)
    private fun baseUrl(): String? =
        if (BackendConfig.useRemoteBackend && BackendConfig.sqlApiBaseUrl.isNotBlank()) {
            BackendConfig.sqlApiBaseUrl.trimEnd('/')
        } else null

    private fun supabaseHeaders(prefer: String = "return=minimal"): Map<String, String> = buildMap {
        if (BackendConfig.supabaseAnonKey.isNotBlank()) put("apikey", BackendConfig.supabaseAnonKey)
        if (prefer.isNotBlank()) put("Prefer", prefer)
    }

    private fun verifiedUserBearer(): String? =
        sessionStorage.getSupabaseAccessToken()?.takeIf { it.isNotBlank() }

    private fun supabaseBearer(): String? =
        verifiedUserBearer()
            ?: BackendConfig.supabaseAnonKey.takeIf { it.isNotBlank() && it.count { ch -> ch == '.' } == 2 }

    suspend fun insertAppointment(appointment: Appointment): Result<String> {
        val base = baseUrl() ?: return Result.success("")
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject()
            .put("id", appointment.id).put("barber_id", appointment.barberId)
            .put("client_id", appointment.clientId).put("client_name", appointment.clientName)
            .put("service_title", appointment.serviceTitle).put("price_amount", appointment.priceAmount)
            .put("start_time", appointment.startTime).put("end_time", appointment.endTime)
            .put("status", appointment.status.name)
            .apply { if (appointment.note.isNotBlank()) put("note", appointment.note) }.toString()
        return httpClient.request("$base/appointments", "POST", payload, bearer, supabaseHeaders())
    }

    suspend fun fetchAppointments(): String? {
        val base = baseUrl() ?: return null
        return httpClient.request("$base/appointments?select=*", "GET", null, supabaseBearer(), supabaseHeaders()).getOrNull()
    }

    suspend fun rescheduleAppointment(appointmentId: String, newStartTime: String): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("start_time", newStartTime).toString()
        return httpClient.request("$base/appointments?id=eq.${Uri.encode(appointmentId)}", "PATCH", payload, bearer, supabaseHeaders()).map { }
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus, startTime: String? = null): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("status", status.name).apply {
            if (!startTime.isNullOrBlank()) put("start_time", startTime)
        }.toString()
        return httpClient.request("$base/appointments?id=eq.${Uri.encode(appointmentId)}", "PATCH", payload, bearer, supabaseHeaders()).map { }
    }

    suspend fun updateAppointmentRating(appointmentId: String, stars: Int): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("rating_stars", stars).toString()
        return httpClient.request("$base/appointments?id=eq.${Uri.encode(appointmentId)}", "PATCH", payload, bearer, supabaseHeaders()).map { }
    }

    suspend fun updateAppointmentNote(appointmentId: String, note: String): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("note", note).toString()
        return httpClient.request("$base/appointments?id=eq.${Uri.encode(appointmentId)}", "PATCH", payload, bearer, supabaseHeaders()).map { }
    }

    suspend fun insertClientProfile(profile: ClientProfile): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject()
            .put("client_id", profile.clientId).put("initials", profile.initials)
            .put("name", profile.name).put("phone", profile.phone)
            .put("cut_formula", profile.cutFormula).put("reliability_score", profile.reliabilityScore)
            .put("total_visits", profile.totalVisits).put("no_shows", profile.noShows)
            .put("is_vip", profile.isVip).toString()
        return httpClient.request("$base/client_profiles", "POST", payload, bearer, supabaseHeaders()).map { }
    }

    suspend fun fetchClientProfileById(clientId: String): String? {
        val base = baseUrl() ?: return null
        val bearer = verifiedUserBearer() ?: return null
        return httpClient.request("$base/client_profiles?client_id=eq.${Uri.encode(clientId.trim())}&select=*", "GET", null, bearer, supabaseHeaders()).getOrNull()
    }

    suspend fun updateClientFormula(clientId: String, formula: String): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("cut_formula", formula).toString()
        return httpClient.request("$base/client_profiles?client_id=eq.${Uri.encode(clientId)}", "PATCH", payload, bearer, supabaseHeaders()).map { }
    }

    suspend fun patchClientBoolean(clientId: String, column: String, value: Boolean): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put(column, value).toString()
        return httpClient.request("$base/client_profiles?client_id=eq.${Uri.encode(clientId)}", "PATCH", payload, bearer, supabaseHeaders()).map { }
    }

    suspend fun deleteClientProfile(clientId: String): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        return httpClient.request("$base/client_profiles?client_id=eq.${Uri.encode(clientId)}", "DELETE", null, bearer, supabaseHeaders()).map { }
    }

    suspend fun deleteUserProfileByEmail(email: String): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val safeEmail = Uri.encode(email.trim().lowercase())
        return httpClient.request("$base/user_profiles?email=eq.$safeEmail", "DELETE", null, bearer, supabaseHeaders()).map { }
    }

    suspend fun deleteUserProfileById(userId: String): Result<String> {
        val base = baseUrl() ?: return Result.success("")
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        return httpClient.request("$base/user_profiles?id=eq.${Uri.encode(userId)}", "DELETE", null, bearer, supabaseHeaders())
    }

    suspend fun patchStaffUser(barberId: String, fields: Map<String, Any>): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject(fields).toString()
        return httpClient.request("$base/staff_users?barber_id=eq.${Uri.encode(barberId)}", "PATCH", payload, bearer, supabaseHeaders()).map { }
    }

    suspend fun fetchUserProfileByUid(uid: String): String? {
        val base = baseUrl() ?: return null
        val bearer = verifiedUserBearer() ?: return null
        return httpClient.request("$base/user_profiles?id=eq.${Uri.encode(uid.trim())}&select=*", "GET", null, bearer, supabaseHeaders()).getOrNull()
    }

    suspend fun insertCustomerProfileForUid(uid: String, fullName: String): Result<String> {
        val base = baseUrl() ?: return Result.failure(IllegalStateException("Supabase URL missing."))
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("id", uid.trim()).put("full_name", fullName.trim()).put("role", "customer").toString()
        return httpClient.request("$base/user_profiles", "POST", payload, bearer, supabaseHeaders())
    }

    suspend fun deviceSignIn(deviceId: String, fullName: String): Result<String> {
        val base = baseUrl() ?: return Result.failure(IllegalStateException("Supabase URL missing."))
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("p_device_id", deviceId.trim()).put("p_full_name", fullName.trim()).toString()
        return httpClient.request("$base/rpc/device_sign_in", "POST", payload, bearer, supabaseHeaders(prefer = ""))
    }

    suspend fun fetchUserDirectory(): String? {
        val base = baseUrl() ?: return null
        val bearer = verifiedUserBearer() ?: return null
        return httpClient.request("$base/user_profiles?select=*&order=created_at.desc", "GET", null, bearer, supabaseHeaders()).getOrNull()
    }

    suspend fun patchUserRole(userId: String, roleDbValue: String, assignedChair: Int?): Result<String> {
        val base = baseUrl() ?: return Result.success("")
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("role", roleDbValue).apply {
            if (assignedChair != null) put("assigned_chair", assignedChair) else put("assigned_chair", JSONObject.NULL)
        }.toString()
        return httpClient.request("$base/user_profiles?id=eq.${Uri.encode(userId)}", "PATCH", payload, bearer, supabaseHeaders())
    }

    suspend fun insertLedgerTransaction(barberId: String, gross: Double, tip: Double, method: PaymentMethod): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = verifiedUserBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("barber_id", barberId).put("gross_amount", gross)
            .put("tip_amount", tip).put("payment_method", method.name).toString()
        return httpClient.request("$base/ledger_transactions", "POST", payload, bearer, supabaseHeaders()).map { }
    }
}
