package com.business.haircut.warjenbarbershop.data.remote

import android.net.Uri
import com.business.haircut.warjenbarbershop.core.network.BackendConfig
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry
import com.business.haircut.warjenbarbershop.domain.model.StaffClockLog
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONObject

/**
 * Snapshot parsed from shop_queue_settings and shop_queue_entries.
 */
data class RemoteShopSettingsState(
    val isOpen: Boolean,
    val estWaitMins: Int,
    val entries: List<QueueWaitingEntry>,
    val baseCutFee: Double
)

/**
 * Supabase PostgREST client for shop_queue_settings, shop_queue_entries, and staff_clock_logs.
 */
class ShopSqlClient(
    private val httpClient: JsonHttpClient,
    private val sessionStorage: SessionStorage
) {
    private fun baseUrl(): String? =
        if (BackendConfig.useRemoteBackend && BackendConfig.sqlApiBaseUrl.isNotBlank()) {
            BackendConfig.sqlApiBaseUrl.trimEnd('/')
        } else null

    private fun readBearer(): String? =
        sessionStorage.getSupabaseAccessToken()?.takeIf { it.isNotBlank() }
            ?: BackendConfig.supabaseAnonKey.takeIf { it.isNotBlank() && it.count { ch -> ch == '.' } == 2 }

    private fun writeBearer(): String? =
        sessionStorage.getSupabaseAccessToken()?.takeIf { it.isNotBlank() }

    private fun headers(upsert: Boolean = false): Map<String, String> = buildMap {
        if (BackendConfig.supabaseAnonKey.isNotBlank()) put("apikey", BackendConfig.supabaseAnonKey)
        put("Prefer", if (upsert) "resolution=merge-duplicates,return=minimal" else "return=minimal")
    }

    suspend fun writeQueueSettings(isOpen: Boolean, waitTimeMins: Int): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = writeBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("id", "default").put("is_open", isOpen).put("est_wait_mins", waitTimeMins).toString()
        return httpClient.request("$base/shop_queue_settings", "POST", payload, bearer, headers(upsert = true)).map { }
    }

    suspend fun writeBaseCutFee(fee: Double): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = writeBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("id", "default").put("base_cut_fee", fee).toString()
        return httpClient.request("$base/shop_queue_settings", "POST", payload, bearer, headers(upsert = true)).map { }
    }

    suspend fun insertQueueEntry(entry: QueueWaitingEntry): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = writeBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        if (entry.userId.isNotBlank()) deleteQueueEntry(entry.userId)
        val payload = JSONObject().put("id", entry.id).put("customer_name", entry.customerName)
            .put("joined_at", entry.joinedAt).put("cut_style", entry.cutStyle)
            .apply { if (entry.userId.isNotBlank()) put("user_id", entry.userId) }.toString()
        return httpClient.request("$base/shop_queue_entries", "POST", payload, bearer, headers(upsert = true)).map { }
    }

    suspend fun deleteQueueEntry(identifier: String): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = writeBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val trimmed = identifier.trim()
        val filter = when {
            trimmed.isBlank() -> "id=neq.__none__"
            trimmed.startsWith("q-") -> "id=eq.${Uri.encode(trimmed)}"
            UUID_REGEX.matches(trimmed) -> "user_id=eq.${Uri.encode(trimmed)}"
            else -> "customer_name=ilike.${Uri.encode(trimmed)}"
        }
        return httpClient.request("$base/shop_queue_entries?$filter", "DELETE", null, bearer, headers()).map { }
    }

    suspend fun readQueueState(): RemoteShopSettingsState? = coroutineScope {
        val base = baseUrl() ?: return@coroutineScope null
        val bearer = readBearer() ?: return@coroutineScope null
        val settingsDeferred = async {
            httpClient.request("$base/shop_queue_settings?id=eq.default&select=*", "GET", null, bearer, headers()).getOrNull()
        }
        val entriesDeferred = async {
            httpClient.request("$base/shop_queue_entries?select=*&order=created_at.asc", "GET", null, bearer, headers()).getOrNull()
        }
        val settingsRaw = settingsDeferred.await() ?: return@coroutineScope null
        val settingsObj = runCatching { JSONArray(settingsRaw).optJSONObject(0) }.getOrNull()
        val isOpen = settingsObj?.optBoolean("is_open", true) ?: true
        val waitMins = settingsObj?.optInt("est_wait_mins", 15) ?: 15
        val baseCutFee = settingsObj?.optDouble("base_cut_fee", 80.0)?.takeIf { !it.isNaN() && it > 0.0 } ?: 80.0

        val entriesRaw = entriesDeferred.await() ?: "[]"
        val entries = runCatching {
            val arr = JSONArray(entriesRaw)
            List(arr.length()) { idx ->
                val o = arr.getJSONObject(idx)
                QueueWaitingEntry(
                    id = o.optString("id"),
                    customerName = o.optString("customer_name", "Customer"),
                    joinedAt = formatTo12Hour(o.optString("joined_at", "")),
                    cutStyle = o.optString("cut_style", ""),
                    userId = o.optString("user_id", "")
                )
            }
        }.getOrDefault(emptyList())
        RemoteShopSettingsState(isOpen, waitMins, entries, baseCutFee)
    }

    suspend fun writeClockLog(entry: StaffClockLog): Result<Unit> {
        val base = baseUrl() ?: return Result.success(Unit)
        val bearer = writeBearer() ?: return Result.failure(IllegalStateException("Missing verified session token."))
        val payload = JSONObject().put("staff_id", entry.staffId).put("staff_name", entry.staffName)
            .put("role_label", entry.roleLabel).put("is_clocked_in", entry.isClockedIn)
            .put("clock_in_time", entry.clockInTime).put("clock_out_time", entry.clockOutTime).toString()
        val patchHeaders = buildMap {
            if (BackendConfig.supabaseAnonKey.isNotBlank()) put("apikey", BackendConfig.supabaseAnonKey)
            put("Prefer", "return=representation")
        }
        val patchResult = httpClient.request(
            "$base/staff_clock_logs?staff_id=eq.${Uri.encode(entry.staffId)}",
            "PATCH",
            payload,
            bearer,
            patchHeaders
        )
        if (patchResult.isFailure) return patchResult.map { }
        val updatedRows = patchResult.getOrNull()?.trim().orEmpty()
        if (updatedRows.startsWith("[") && updatedRows != "[]") return Result.success(Unit)
        return httpClient.request("$base/staff_clock_logs", "POST", payload, bearer, headers(upsert = true)).map { }
    }

    suspend fun readClockLogs(): List<StaffClockLog>? {
        val base = baseUrl() ?: return null
        val bearer = readBearer() ?: return null
        val raw = httpClient.request("$base/staff_clock_logs?select=*", "GET", null, bearer, headers()).getOrNull() ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            val byStaff = linkedMapOf<String, StaffClockLog>()
            for (idx in 0 until arr.length()) {
                val o = arr.getJSONObject(idx)
                val log = StaffClockLog(
                    staffId = o.optString("staff_id").trim(),
                    staffName = o.optString("staff_name", "").trim(),
                    roleLabel = o.optString("role_label", ""),
                    isClockedIn = o.optBoolean("is_clocked_in", false),
                    clockInTime = formatTo12Hour(o.optString("clock_in_time", "")),
                    clockOutTime = formatTo12Hour(o.optString("clock_out_time", ""))
                )
                val key = log.staffId.lowercase().ifBlank { log.staffName.lowercase() }
                if (key.isNotBlank()) byStaff[key] = log
            }
            byStaff.values.toList()
        }.getOrNull()
    }

    private companion object {
        val UUID_REGEX = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
    }
}
