package com.business.haircut.warjenbarbershop.feature.staffauth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.model.StaffRole
import com.business.haircut.warjenbarbershop.domain.model.StaffUser
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import com.business.haircut.warjenbarbershop.domain.repository.UserRoleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing First & Last Name entry, duplicate-name protection, and persistent sessions.
 */
class StaffLoginViewModel(
    private val authRepository: AuthRepository,
    private val userRoleRepository: UserRoleRepository,
    private val sessionStorage: SessionStorage? = null,
    private val onClearSessionCaches: () -> Unit = {}
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffLoginUiState())
    val uiState: StateFlow<StaffLoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val staff = authRepository.restoreSession()
            if (staff == null) {
                userRoleRepository.clearRole()
                return@launch
            }
            val roleResult = userRoleRepository.refreshRoleForEmail(staff.email, staff.name)
            if (roleResult.isFailure) {
                authRepository.signOut()
                userRoleRepository.clearRole()
                _uiState.update {
                    it.copy(
                        isSignedIn = false,
                        statusMessage = "Could not check your role. Please try again."
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(isSignedIn = true, statusMessage = null) }
        }
    }

    fun onFirstNameChanged(value: String) = _uiState.update { it.copy(firstName = value, statusMessage = null) }
    fun onLastNameChanged(value: String) = _uiState.update { it.copy(lastName = value, statusMessage = null) }

    fun onQuickNameContinueClick() {
        val first = _uiState.value.firstName.trim()
        val last = _uiState.value.lastName.trim()
        if (first.isBlank() || last.isBlank()) {
            _uiState.update { it.copy(statusMessage = "Enter both your first name and last name.") }
            return
        }
        val fullName = "$first $last"
        _uiState.update { it.copy(isCheckingName = true, statusMessage = null) }
        viewModelScope.launch {
            if (userRoleRepository.isFullNameTaken(fullName)) {
                _uiState.update {
                    it.copy(
                        isCheckingName = false,
                        statusMessage = "This name is already registered. Ask Admin to remove your old account if you changed phones."
                    )
                }
                return@launch
            }
            val firstSlug = first.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "user" }
            val lastSlug = last.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "guest" }
            val generatedEmail = "$firstSlug.$lastSlug.${System.currentTimeMillis() % 10000}@warjen.local"
            val staff = StaffUser("user-${System.currentTimeMillis()}", fullName, generatedEmail, "01", StaffRole.MASTER)
            sessionStorage?.saveSession("", staff)
            val restored = authRepository.restoreSession()
            if (restored == null) {
                authRepository.signOut()
                userRoleRepository.clearRole()
                _uiState.update {
                    it.copy(
                        isCheckingName = false,
                        isSignedIn = false,
                        statusMessage = "Could not start your session. Please try again."
                    )
                }
                return@launch
            }
            val roleResult = userRoleRepository.refreshRoleForEmail(generatedEmail, fullName)
            if (roleResult.isFailure) {
                authRepository.signOut()
                userRoleRepository.clearRole()
                _uiState.update {
                    it.copy(
                        isCheckingName = false,
                        isSignedIn = false,
                        statusMessage = "Could not check your role. Please try again."
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(isCheckingName = false, isSignedIn = true, statusMessage = null) }
        }
    }

    fun onSwitchToClientAppClick() {
        userRoleRepository.setGuestCustomerRole()
    }

    fun onSignOut() {
        viewModelScope.launch {
            authRepository.signOut()
            userRoleRepository.clearRole()
            onClearSessionCaches()
            _uiState.update { it.copy(isSignedIn = false, statusMessage = null) }
        }
    }
}
