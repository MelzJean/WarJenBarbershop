package com.business.haircut.warjenbarbershop.feature.roles

import androidx.compose.runtime.Immutable
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole

@Immutable
data class RoleManagementUiState(
    val searchQuery: String = "",
    val users: List<UserDirectoryEntry> = emptyList(),
    val isLoading: Boolean = false,
    val statusMessage: String? = null,
    val hapticPulse: HapticPulse? = null
) {
    val adminCount: Int
        get() = users.count { it.role == UserRole.ADMIN }

    val coAdminCount: Int
        get() = users.count { it.role == UserRole.CO_ADMIN }

    val isCoAdminQuotaFull: Boolean
        get() = coAdminCount >= 1

    val filteredUsers: List<UserDirectoryEntry>
        get() {
            val query = searchQuery.trim().lowercase()
            if (query.isEmpty()) return users
            return users.filter {
                it.fullName.lowercase().contains(query) ||
                    it.email.lowercase().contains(query) ||
                    it.role.dbValue.contains(query)
            }
        }
}
