package com.business.haircut.warjenbarbershop.data.remote

import com.business.haircut.warjenbarbershop.domain.model.StaffRole
import com.business.haircut.warjenbarbershop.domain.model.StaffUser
import org.json.JSONArray

/**
 * Resolves a verified StaffUser from Supabase user_profiles without fabricated defaults.
 */
internal class StaffProfileResolver(
    private val sqlApiClient: SqlApiClient?
) {

    suspend fun resolve(email: String, fallbackDisplayName: String): StaffUser? {
        val normalizedEmail = email.trim().lowercase()
        if (normalizedEmail.isBlank()) return null
        val raw = sqlApiClient?.fetchUserProfileByEmail(normalizedEmail) ?: return null
        val obj = runCatching { JSONArray(raw).optJSONObject(0) }.getOrNull() ?: return null

        val profileId = obj.optString("id", "").trim().takeIf { it.isNotBlank() } ?: return null
        val profileEmail = obj.optString("email", "").trim().takeIf { it.isNotBlank() } ?: return null
        val role = when (obj.optString("role", "").trim().lowercase()) {
            "admin", "co_admin" -> StaffRole.ADMIN
            "barber" -> StaffRole.MASTER
            else -> return null
        }
        val assignedChair = if (obj.isNull("assigned_chair")) null else obj.optInt("assigned_chair", -1).takeIf { it > 0 }
        if (role == StaffRole.MASTER && assignedChair == null) return null

        val chairNumber = assignedChair?.toString()?.padStart(2, '0') ?: ""
        val displayName = obj.optString("full_name", "").trim()
            .ifBlank { fallbackDisplayName.trim() }
            .ifBlank { profileEmail.substringBefore("@") }

        return StaffUser(
            barberId = profileId,
            name = displayName,
            email = profileEmail,
            chairNumber = chairNumber,
            role = role
        )
    }
}
