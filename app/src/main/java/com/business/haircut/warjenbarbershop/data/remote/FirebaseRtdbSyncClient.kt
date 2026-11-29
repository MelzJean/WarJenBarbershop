package com.business.haircut.warjenbarbershop.data.remote

import android.net.Uri
import com.business.haircut.warjenbarbershop.core.network.BackendConfig
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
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
