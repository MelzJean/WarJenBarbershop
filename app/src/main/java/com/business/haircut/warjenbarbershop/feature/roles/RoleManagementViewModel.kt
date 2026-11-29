package com.business.haircut.warjenbarbershop.feature.roles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse
import com.business.haircut.warjenbarbershop.core.designsystem.HapticSignal
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import com.business.haircut.warjenbarbershop.domain.repository.UserRoleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RoleManagementViewModel(
    private val userRoleRepository: UserRoleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoleManagementUiState())
    val uiState: StateFlow<RoleManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userRoleRepository.directory.collect { entries ->
                _uiState.update { it.copy(users = entries) }
            }
        }
    }

    fun loadDirectory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            userRoleRepository.refreshDirectory()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun promoteToBarber(user: UserDirectoryEntry) {
        val occupiedChairs = _uiState.value.users
            .filter { it.role != UserRole.CUSTOMER && it.id != user.id }
            .mapNotNull { it.assignedChair ?: if (it.role == UserRole.ADMIN) 1 else null }
            .toSet()
        val nextChair = generateSequence(1) { it + 1 }.first { it !in occupiedChairs }
        applyRoleChange(
            user,
            UserRole.BARBER,
            nextChair,
            "${user.fullName} is now a Barber (Chair ${nextChair.toString().padStart(2, '0')}). They’ll see this after they refresh or restart the app."
        )
    }

    fun promoteToCoAdmin(user: UserDirectoryEntry) {
        if (_uiState.value.isCoAdminQuotaFull) {
            _uiState.update { it.copy(statusMessage = "Co-Admin quota is full (1/1). Revoke the current Co-Admin first.", hapticPulse = HapticPulse(HapticSignal.WARNING)) }
            return
        }
        applyRoleChange(
            user,
            UserRole.CO_ADMIN,
            null,
            "${user.fullName} is now Co-Admin. They’ll see this after they refresh or restart the app."
        )
    }

    fun demoteToCustomer(user: UserDirectoryEntry) {
        applyRoleChange(
            user,
            UserRole.CUSTOMER,
            null,
            "${user.fullName} moved to Customer access. They’ll see this after they refresh or restart the app."
        )
    }

    fun deleteUser(user: UserDirectoryEntry) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            val result = userRoleRepository.deleteUser(user.id)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    statusMessage = result.fold(
                        onSuccess = { "Removed ${user.fullName.ifBlank { user.email }}. They can now register again." },
                        onFailure = { err -> err.message ?: "Could not delete user." }
                    ),
                    hapticPulse = HapticPulse(if (result.isSuccess) HapticSignal.LIGHT else HapticSignal.WARNING)
                )
            }
        }
    }

    private fun applyRoleChange(
        user: UserDirectoryEntry,
        newRole: UserRole,
        assignedChair: Int?,
        successMsg: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, statusMessage = null) }
            val result = userRoleRepository.updateUserRole(user.id, newRole, assignedChair)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    statusMessage = result.fold(
                        onSuccess = { successMsg },
                        onFailure = { err -> err.message ?: "Could not update role." }
                    ),
                    hapticPulse = HapticPulse(if (result.isSuccess) HapticSignal.LIGHT else HapticSignal.WARNING)
                )
            }
        }
    }
}
