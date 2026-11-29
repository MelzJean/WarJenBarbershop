package com.business.haircut.warjenbarbershop.data.remote

import android.net.Uri
import com.business.haircut.warjenbarbershop.core.network.BackendConfig
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.ClientProfile
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry
import com.business.haircut.warjenbarbershop.domain.model.StaffClockLog
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import org.json.JSONArray
import org.json.JSONObject

/**
 * Firebase Realtime Database REST sync for /shop/chairs/{id} and /shop/settings/queue.
 */
class FirebaseRtdbSyncClient(
    private val httpClient: JsonHttpClient,
    private val sessionStorage: SessionStorage? = null
) {

    private fun authQuery(): String {
        val token = sessionStorage?.getJwtToken().orEmpty()
        return if (token.isNotBlank()) "?auth=${Uri.encode(token)}" else ""
    }

    suspend fun writeChairState(chairId: String, status: String, clientName: String, startTimestamp: Long) {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseRtdbUrl.isBlank()) return
        val safeChair = Uri.encode(chairId)
        val url = "${BackendConfig.firebaseRtdbUrl.trimEnd('/')}/shop/chairs/$safeChair.json${authQuery()}"
        val payload = JSONObject()
            .put("status", status)
            .put("client", clientName)
            .put("start", startTimestamp)
            .toString()
        httpClient.request(url, "PUT", payload)
    }

    suspend fun writeQueueState(
        isOpen: Boolean,
        waitTimeMins: Int,
        waitingCount: Int = 0,
        entries: List<QueueWaitingEntry> = emptyList()
    ) {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseRtdbUrl.isBlank()) return
        val url = "${BackendConfig.firebaseRtdbUrl.trimEnd('/')}/shop/settings/queue.json${authQuery()}"
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(JSONObject().put("id", e.id).put("name", e.customerName).put("joined_at", e.joinedAt).put("cut_style", e.cutStyle))
        }
        val payload = JSONObject()
            .put("queue_open", isOpen)
            .put("wait_time", waitTimeMins)
            .put("waiting_count", waitingCount)
            .put("waiting_entries", arr)
            .toString()
        httpClient.request(url, "PUT", payload)
    }

    suspend fun readQueueState(): Pair<Triple<Boolean, Int, Int>, List<QueueWaitingEntry>>? {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseRtdbUrl.isBlank()) return null
        val url = "${BackendConfig.firebaseRtdbUrl.trimEnd('/')}/shop/settings/queue.json${authQuery()}"
        val body = httpClient.request(url, "GET").getOrNull() ?: return null
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return null
        val arr = json.optJSONArray("waiting_entries")
        val entries = if (arr != null) {
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                QueueWaitingEntry(
                    id = o.optString("id"),
                    customerName = o.optString("name", "Walk-In Guest"),
                    joinedAt = formatTo12Hour(o.optString("joined_at", "")),
                    cutStyle = o.optString("cut_style", "")
                )
            }
        } else emptyList()
        return Triple(
            json.optBoolean("queue_open", true),
            json.optInt("wait_time", 15),
            json.optInt("waiting_count", entries.size)
        ) to entries
    }

    suspend fun writeClockLog(entry: StaffClockLog) {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseRtdbUrl.isBlank()) return
        val safeId = Uri.encode(entry.staffId)
        val url = "${BackendConfig.firebaseRtdbUrl.trimEnd('/')}/shop/clock_logs/$safeId.json${authQuery()}"
        val payload = JSONObject()
            .put("staffId", entry.staffId)
            .put("staffName", entry.staffName)
            .put("roleLabel", entry.roleLabel)
            .put("isClockedIn", entry.isClockedIn)
            .put("clockInTime", entry.clockInTime)
            .put("clockOutTime", entry.clockOutTime)
            .toString()
        httpClient.request(url, "PUT", payload)
    }

    suspend fun readClockLogs(): List<StaffClockLog>? {
        if (!BackendConfig.useRemoteBackend || BackendConfig.firebaseRtdbUrl.isBlank()) return null
        val url = "${BackendConfig.firebaseRtdbUrl.trimEnd('/')}/shop/clock_logs.json${authQuery()}"
        val body = httpClient.request(url, "GET").getOrNull() ?: return null
        if (body.trim() == "null") return emptyList()
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return null
        val keys = json.keys()
        val result = mutableListOf<StaffClockLog>()
        while (keys.hasNext()) {
            val key = keys.next()
            val obj = json.optJSONObject(key) ?: continue
            result += StaffClockLog(
                staffId = obj.optString("staffId", key),
                staffName = obj.optString("staffName", ""),
                roleLabel = obj.optString("roleLabel", ""),
                isClockedIn = obj.optBoolean("isClockedIn", false),
                clockInTime = formatTo12Hour(obj.optString("clockInTime", "")),
                clockOutTime = formatTo12Hour(obj.optString("clockOutTime", ""))
            )
        }
        return result
    }
}

/**
 * Supabase PostgREST client for appointments, client_profiles, ledger_transactions, and shop_services.
 */
class SqlApiClient(
    private val httpClient: JsonHttpClient,
    private val sessionStorage: SessionStorage
) {
    private fun baseUrl(): String? =
        if (BackendConfig.useRemoteBackend && BackendConfig.sqlApiBaseUrl.isNotBlank()) {
            BackendConfig.sqlApiBaseUrl.trimEnd('/')
        } else null

    private fun supabaseHeaders(): Map<String, String> = buildMap {
        if (BackendConfig.supabaseAnonKey.isNotBlank()) {
            put("apikey", BackendConfig.supabaseAnonKey)
        }
        put("Prefer", "return=minimal")
    }

    private fun supabaseBearer(): String? =
        BackendConfig.supabaseAnonKey.takeIf { it.isNotBlank() && it.count { ch -> ch == '.' } == 2 }

    suspend fun insertAppointment(appointment: Appointment): Result<String> {
        val base = baseUrl() ?: return Result.success("")
        val payload = JSONObject()
            .put("id", appointment.id)
            .put("barber_id", appointment.barberId)
            .put("client_id", appointment.clientId)
            .put("client_name", appointment.clientName)
            .put("service_title", appointment.serviceTitle)
            .put("price_amount", appointment.priceAmount)
            .put("start_time", appointment.startTime)
            .put("end_time", appointment.endTime)
            .put("status", appointment.status.name)
            .apply { if (appointment.note.isNotBlank()) put("note", appointment.note) }
            .toString()
        return httpClient.request("$base/appointments", "POST", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun fetchAppointments(): String? {
        val base = baseUrl() ?: return null
        return httpClient.request("$base/appointments?select=*", "GET", null, supabaseBearer(), supabaseHeaders()).getOrNull()
    }

    suspend fun rescheduleAppointment(appointmentId: String, newStartTime: String) {
        val base = baseUrl() ?: return
        val payload = JSONObject().put("start_time", newStartTime).toString()
        httpClient.request("$base/appointments?id=eq.${Uri.encode(appointmentId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus, startTime: String? = null) {
        val base = baseUrl() ?: return
        val payload = JSONObject().put("status", status.name).apply {
            if (!startTime.isNullOrBlank()) put("start_time", startTime)
        }.toString()
        httpClient.request("$base/appointments?id=eq.${Uri.encode(appointmentId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun updateAppointmentRating(appointmentId: String, stars: Int) {
        val base = baseUrl() ?: return
        val payload = JSONObject().put("rating_stars", stars).toString()
        httpClient.request("$base/appointments?id=eq.${Uri.encode(appointmentId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun updateAppointmentNote(appointmentId: String, note: String) {
        val base = baseUrl() ?: return
        val payload = JSONObject().put("note", note).toString()
        httpClient.request("$base/appointments?id=eq.${Uri.encode(appointmentId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun insertClientProfile(profile: ClientProfile) {
        val base = baseUrl() ?: return
        val payload = JSONObject()
            .put("client_id", profile.clientId)
            .put("initials", profile.initials)
            .put("name", profile.name)
            .put("phone", profile.phone)
            .put("cut_formula", profile.cutFormula)
            .put("reliability_score", profile.reliabilityScore)
            .put("total_visits", profile.totalVisits)
            .put("no_shows", profile.noShows)
            .put("last_seen_label", profile.lastSeenLabel)
            .put("is_vip", profile.isVip)
            .toString()
        httpClient.request("$base/client_profiles", "POST", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun updateClientFormula(clientId: String, formula: String) {
        val base = baseUrl() ?: return
        val payload = JSONObject().put("cut_formula", formula).toString()
        httpClient.request("$base/client_profiles?client_id=eq.${Uri.encode(clientId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun patchClientBoolean(clientId: String, column: String, value: Boolean) {
        val base = baseUrl() ?: return
        val payload = JSONObject().put(column, value).toString()
        httpClient.request("$base/client_profiles?client_id=eq.${Uri.encode(clientId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun deleteClientProfile(clientId: String): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        return httpClient.request("$base/client_profiles?client_id=eq.${Uri.encode(clientId)}", "DELETE", null, supabaseBearer(), supabaseHeaders()).map { }
    }

    suspend fun deleteUserProfileByEmail(email: String): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val safeEmail = Uri.encode(email.trim().lowercase())
        return httpClient.request("$base/user_profiles?email=eq.$safeEmail", "DELETE", null, supabaseBearer(), supabaseHeaders()).map { }
    }

    suspend fun deleteUserProfileById(userId: String): Result<String> {
        val base = baseUrl() ?: return Result.success("")
        return httpClient.request("$base/user_profiles?id=eq.${Uri.encode(userId)}", "DELETE", null, supabaseBearer(), supabaseHeaders())
    }

    suspend fun patchStaffUser(barberId: String, fields: Map<String, Any>) {
        val base = baseUrl() ?: return
        val payload = JSONObject(fields).toString()
        httpClient.request("$base/staff_users?barber_id=eq.${Uri.encode(barberId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun fetchUserProfileByEmail(email: String): String? {
        val base = baseUrl() ?: return null
        val safeEmail = Uri.encode(email.trim().lowercase())
        return httpClient.request("$base/user_profiles?email=eq.$safeEmail&select=*", "GET", null, supabaseBearer(), supabaseHeaders()).getOrNull()
    }

    suspend fun insertCustomerProfile(email: String, fullName: String): Result<String> {
        val base = baseUrl() ?: return Result.success("")
        val payload = JSONObject()
            .put("email", email)
            .put("full_name", fullName)
            .put("role", "customer")
            .toString()
        return httpClient.request("$base/user_profiles", "POST", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun fetchUserDirectory(): String? {
        val base = baseUrl() ?: return null
        return httpClient.request("$base/user_profiles?select=*&order=created_at.desc", "GET", null, supabaseBearer(), supabaseHeaders()).getOrNull()
    }

    suspend fun patchUserRole(userId: String, roleDbValue: String, assignedChair: Int?): Result<String> {
        val base = baseUrl() ?: return Result.success("")
        val payload = JSONObject().put("role", roleDbValue).apply {
            if (assignedChair != null) put("assigned_chair", assignedChair) else put("assigned_chair", JSONObject.NULL)
        }.toString()
        return httpClient.request("$base/user_profiles?id=eq.${Uri.encode(userId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun insertLedgerTransaction(barberId: String, gross: Double, tip: Double, method: PaymentMethod) {
        val base = baseUrl() ?: return
        val payload = JSONObject()
            .put("barber_id", barberId)
            .put("gross_amount", gross)
            .put("tip_amount", tip)
            .put("payment_method", method.name)
            .toString()
        httpClient.request("$base/ledger_transactions", "POST", payload, supabaseBearer(), supabaseHeaders())
    }

    suspend fun fetchActiveServices(): String? {
        val base = baseUrl() ?: return null
        return httpClient.request("$base/shop_services?is_active=eq.true", "GET", null, supabaseBearer(), supabaseHeaders()).getOrNull()
    }

    suspend fun updateService(serviceId: String, price: Double, durationDetail: String) {
        val base = baseUrl() ?: return
        val payload = JSONObject()
            .put("price", price)
            .put("duration_detail", durationDetail)
            .toString()
        httpClient.request("$base/shop_services?service_id=eq.${Uri.encode(serviceId)}", "PATCH", payload, supabaseBearer(), supabaseHeaders())
    }
}
