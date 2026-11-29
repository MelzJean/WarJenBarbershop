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

/**
 * Observes user_profiles.role from Supabase and enforces 1-Admin / 1-Co-Admin constraints.
 */
class AppUserRoleRepository(
    private val sqlApiClient: SqlApiClient,
    private val sessionStorage: SessionStorage? = null
) : UserRoleRepository {

    private val _currentRole = MutableStateFlow(sessionStorage?.loadCachedRole())
    override val currentRole: StateFlow<AppRole?> = _currentRole.asStateFlow()

    private val _directory = MutableStateFlow<List<UserDirectoryEntry>>(emptyList())
    override val directory: StateFlow<List<UserDirectoryEntry>> = _directory.asStateFlow()

    override suspend fun refreshRoleForUid(uid: String, fullName: String): Result<Unit> {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return Result.failure(IllegalArgumentException("Missing user ID."))
        val raw = sqlApiClient.fetchUserProfileByUid(cleanUid)
            ?: return Result.failure(IllegalStateException("Could not check your role."))
        val entry = raw.takeIf { it.isNotBlank() }?.let { parseEntries(it).firstOrNull() }
        val resolved = if (entry == null) {
            val displayName = fullName.trim().ifBlank { "WarJen Member" }
            val insertRes = sqlApiClient.insertCustomerProfileForUid(cleanUid, displayName)
            if (insertRes.isFailure) {
                return Result.failure(insertRes.exceptionOrNull() ?: IllegalStateException("Could not save user profile."))
            }
            AppRole.Customer
        } else {
            when (entry.role) {
                UserRole.ADMIN, UserRole.CO_ADMIN -> AppRole.Admin
                UserRole.BARBER -> AppRole.Barber(entry.assignedChair ?: 1, entry.id, entry.fullName)
                UserRole.CUSTOMER -> AppRole.Customer
            }
        }
        _currentRole.value = resolved
        sessionStorage?.saveCachedRole(resolved)
        return Result.success(Unit)
    }

    override suspend fun refreshRoleForEmail(email: String, fullName: String): Result<Unit> {
        val trimmed = email.trim().lowercase()
        val raw = sqlApiClient.fetchUserProfileByEmail(trimmed)
        if (raw == null && _currentRole.value != null) return Result.success(Unit)
        val entry = raw?.takeIf { it.isNotBlank() }?.let { parseEntries(it).firstOrNull() }
        val resolved = if (entry == null) {
            if (trimmed.contains("@")) {
                val displayName = fullName.trim().ifBlank { trimmed.substringBefore("@") }
                val insertRes = sqlApiClient.insertCustomerProfile(trimmed, displayName)
                if (insertRes.isFailure) {
                    return Result.failure(insertRes.exceptionOrNull() ?: IllegalStateException("Could not save user profile."))
                }
            }
            AppRole.Customer
        } else {
            when (entry.role) {
                UserRole.ADMIN, UserRole.CO_ADMIN -> AppRole.Admin
                UserRole.BARBER -> AppRole.Barber(entry.assignedChair ?: 1, entry.id, entry.fullName)
                UserRole.CUSTOMER -> AppRole.Customer
            }
        }
        _currentRole.value = resolved
        sessionStorage?.saveCachedRole(resolved)
        return Result.success(Unit)
    }

    override suspend fun refreshDirectory() {
        val raw = sqlApiClient.fetchUserDirectory() ?: return
        _directory.value = parseEntries(raw)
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

    override fun setGuestCustomerRole() {
        _currentRole.value = AppRole.Customer
    }

    override fun clearRole() {
        sessionStorage?.clearCachedRole()
        _currentRole.value = null
    }

    private fun parseEntries(jsonString: String): List<UserDirectoryEntry> = runCatching {
        val arr = JSONArray(jsonString)
        List(arr.length()) { idx ->
            val obj = arr.getJSONObject(idx)
            val chair = if (obj.isNull("assigned_chair")) null else obj.optInt("assigned_chair")
            UserDirectoryEntry(
                id = obj.optString("id"),
                email = obj.optString("email"),
                fullName = obj.optString("full_name", "Client"),
                phone = obj.optString("phone", ""),
                role = UserRole.fromDb(obj.optString("role", "customer")),
                assignedChair = chair
            )
        }
    }.getOrDefault(emptyList())
}
