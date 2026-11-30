package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.model.AppRole
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import com.business.haircut.warjenbarbershop.domain.repository.UserRoleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

/**
 * Observes user_profiles.role from Supabase and enforces 1-Admin / 1-Co-Admin constraints.
 */
class AppUserRoleRepository(
    private val sqlApiClient: SqlApiClient,
    private val sessionStorage: SessionStorage? = null
) : UserRoleRepository {

    private val _currentRole = MutableStateFlow<AppRole?>(null)
    override val currentRole: StateFlow<AppRole?> = _currentRole.asStateFlow()

    @Volatile private var isGuestPreview: Boolean = false

    private val _directory = MutableStateFlow<List<UserDirectoryEntry>>(emptyList())
    override val directory: StateFlow<List<UserDirectoryEntry>> = _directory.asStateFlow()

    override suspend fun signInWithDevice(deviceId: String, fullName: String): Result<Unit> {
        isGuestPreview = false
        val cleanDevice = deviceId.trim()
        val cleanName = fullName.trim()
        if (cleanDevice.isBlank()) return Result.failure(IllegalStateException("Could not read this device's ID."))
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("Enter both your first name and last name."))
        val raw = sqlApiClient.deviceSignIn(cleanDevice, cleanName).getOrElse { err ->
            val msg = if (err.message?.contains("PGRST202") == true || err.message?.contains("404") == true) {
                "Server needs the latest device sign-in SQL setup."
            } else {
                "Could not verify device sign-in. Please try again."
            }
            return Result.failure(IllegalStateException(msg, err))
        }
        val obj = runCatching { JSONObject(raw) }.getOrNull()
            ?: return Result.failure(IllegalStateException("Invalid server sign-in response."))
        return when (obj.optString("status")) {
            "DEVICE_LOCKED" -> {
                val locked = obj.optString("locked_name", "another account").trim().ifBlank { "another account" }
                Result.failure(IllegalStateException("This device is locked to $locked. Enter $locked to sign in."))
            }
            "NAME_TAKEN" -> Result.failure(IllegalStateException("$cleanName is already registered on another device."))
            "INVALID_INPUT" -> Result.failure(IllegalArgumentException("Enter a valid name to continue."))
            "OK" -> {
                val id = obj.optCleanString("id")
                val canonicalName = obj.optCleanString("full_name", cleanName)
                val chair = if (obj.isNull("assigned_chair")) null else obj.optInt("assigned_chair")
                val resolved = resolveAppRole(UserRole.fromDb(obj.optCleanString("role", "customer")), chair, id, canonicalName)
                _currentRole.value = resolved
                sessionStorage?.updateSupabaseFullName(canonicalName)
                sessionStorage?.saveCachedRole(resolved)
                Result.success(Unit)
            }
            else -> Result.failure(IllegalStateException("Could not complete device sign-in."))
        }
    }

    override suspend fun refreshRoleForUid(uid: String, fullName: String): Result<Unit> {
        isGuestPreview = false
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return Result.failure(IllegalArgumentException("Missing user ID."))
        val raw = sqlApiClient.fetchUserProfileByUid(cleanUid)
            ?: return Result.failure(IllegalStateException("Could not check your role."))
        val entry = raw.takeIf { it.isNotBlank() }?.let { parseEntries(it).firstOrNull() }
            ?: return Result.failure(IllegalStateException("Profile not registered to this device."))
        val resolved = resolveAppRole(entry.role, entry.assignedChair, entry.id, entry.fullName)
        _currentRole.value = resolved
        sessionStorage?.saveCachedRole(resolved)
        return Result.success(Unit)
    }

    private fun resolveAppRole(role: UserRole, chair: Int?, id: String, fullName: String): AppRole = when (role) {
        UserRole.ADMIN, UserRole.CO_ADMIN -> AppRole.Admin
        UserRole.BARBER -> AppRole.Barber(chair ?: 1, id, fullName)
        UserRole.CUSTOMER -> AppRole.Customer
    }

    override suspend fun refreshDirectory() {
        val raw = sqlApiClient.fetchUserDirectory() ?: return
        _directory.value = parseEntries(raw)
            .sortedBy { rolePriority(it.role) }
            .distinctBy { it.fullName.trim().lowercase().replace(NAME_SPACE_REGEX, " ") }
    }

    private fun rolePriority(role: UserRole): Int = when (role) {
        UserRole.ADMIN -> 0
        UserRole.CO_ADMIN -> 1
        UserRole.BARBER -> 2
        UserRole.CUSTOMER -> 3
    }

    override suspend fun deleteUser(userId: String): Result<Unit> {
        val remoteResult = sqlApiClient.deleteUserProfileById(userId)
        if (remoteResult.isFailure) {
            return Result.failure(remoteResult.exceptionOrNull() ?: IllegalStateException("Could not delete user."))
        }
        _directory.update { list -> list.filterNot { it.id == userId } }
        return Result.success(Unit)
    }

    override suspend fun updateUserRole(userId: String, newRole: UserRole, assignedChair: Int?): Result<Unit> {
        if (newRole == UserRole.CO_ADMIN && _directory.value.any { it.role == UserRole.CO_ADMIN && it.id != userId }) {
            return Result.failure(IllegalStateException("Co-Admin slot is full (1/1). Revoke current Co-Admin first."))
        }
        val remoteResult = sqlApiClient.patchUserRole(userId, newRole.dbValue, assignedChair)
        if (remoteResult.isFailure) {
            return Result.failure(remoteResult.exceptionOrNull() ?: IllegalStateException("Role update failed."))
        }
        _directory.update { list ->
            list.map { u -> if (u.id == userId) u.copy(role = newRole, assignedChair = assignedChair) else u }
        }
        return Result.success(Unit)
    }

    override suspend fun refreshRoleIfNotPreview(uid: String, fullName: String): Result<Unit> =
        if (isGuestPreview) Result.success(Unit) else refreshRoleForUid(uid, fullName)

    override fun setGuestCustomerRole() {
        isGuestPreview = true
        _currentRole.value = AppRole.Customer
    }

    override fun clearRole() {
        isGuestPreview = false
        sessionStorage?.clearCachedRole()
        _currentRole.value = null
    }

    override fun clearCache() {
        _directory.value = emptyList()
    }

    private fun parseEntries(jsonString: String): List<UserDirectoryEntry> = runCatching {
        val arr = JSONArray(jsonString)
        List(arr.length()) { idx ->
            val obj = arr.getJSONObject(idx)
            val chair = if (obj.isNull("assigned_chair")) null else obj.optInt("assigned_chair")
            UserDirectoryEntry(
                id = obj.optCleanString("id"),
                email = obj.optCleanString("email"),
                fullName = obj.optCleanString("full_name", "Customer"),
                phone = obj.optCleanString("phone"),
                role = UserRole.fromDb(obj.optCleanString("role", "customer")),
                assignedChair = chair
            )
        }
    }.getOrDefault(emptyList())

    private fun JSONObject.optCleanString(key: String, fallback: String = ""): String {
        if (isNull(key)) return fallback
        return optString(key, fallback).trim().takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) } ?: fallback
    }

    private companion object {
        val NAME_SPACE_REGEX = Regex("\\s+")
    }
}
