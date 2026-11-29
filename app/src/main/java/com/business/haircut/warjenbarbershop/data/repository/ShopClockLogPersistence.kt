package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.StaffClockLog
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import org.json.JSONArray
import org.json.JSONObject

internal fun loadPersistedClockLogs(sessionStorage: SessionStorage?, key: String): List<StaffClockLog> = runCatching {
    val raw = sessionStorage?.loadStringPref(key, "[]") ?: "[]"
    val arr = JSONArray(raw)
    List(arr.length()) { idx ->
        val obj = arr.getJSONObject(idx)
        StaffClockLog(
            staffId = obj.optString("staffId"),
            staffName = obj.optString("staffName"),
            roleLabel = obj.optString("roleLabel"),
            isClockedIn = obj.optBoolean("isClockedIn", false),
            clockInTime = formatTo12Hour(obj.optString("clockInTime", "")),
            clockOutTime = formatTo12Hour(obj.optString("clockOutTime", ""))
        )
    }
}.getOrDefault(emptyList())

internal suspend fun savePersistedClockLogs(sessionStorage: SessionStorage?, key: String, logs: List<StaffClockLog>) {
    val arr = JSONArray()
    logs.forEach { log ->
        arr.put(
            JSONObject().put("staffId", log.staffId).put("staffName", log.staffName)
                .put("roleLabel", log.roleLabel).put("isClockedIn", log.isClockedIn)
                .put("clockInTime", log.clockInTime).put("clockOutTime", log.clockOutTime)
        )
    }
    sessionStorage?.saveStringPref(key, arr.toString())
}
