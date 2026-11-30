package com.business.haircut.warjenbarbershop.feature.staffauth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.SupabaseAuthClient
import com.business.haircut.warjenbarbershop.domain.repository.UserRoleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel managing First & Last Name entry with silent anonymous Supabase auth and UID role resolution.
 */
class StaffLoginViewModel(
    private val userRoleRepository: UserRoleRepository,
    private val sessionStorage: SessionStorage? = null,
    private val supabaseAuthClient: SupabaseAuthClient? = null,
    private val onClearSessionCaches: () -> Unit = {},
    private val deviceId: String = ""
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        StaffLoginUiState(
            deviceId = deviceId,
            setupId = sessionStorage?.getSupabaseUid().orEmpty(),
            isRestoringSession = !sessionStorage?.getSupabaseUid().isNullOrBlank() &&
                !sessionStorage?.getSupabaseAccessToken().isNullOrBlank() &&
                supabaseAuthClient != null
        )
    )
    val uiState: StateFlow<StaffLoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val uid = sessionStorage?.getSupabaseUid()
            val token = sessionStorage?.getSupabaseAccessToken()
            if (uid.isNullOrBlank() || token.isNullOrBlank() || supabaseAuthClient == null) {
                sessionStorage?.clear()
                userRoleRepository.clearRole()
                _uiState.update { it.copy(isRestoringSession = false) }
                return@launch
            }
            val refreshed = supabaseAuthClient.refreshSession()
            if (refreshed.isFailure) {
                sessionStorage?.clear()
                userRoleRepository.clearRole()
                _uiState.update {
                    it.copy(
                        isRestoringSession = false,
                        isSignedIn = false,
                        setupId = "",
                        statusMessage = "Could not restore your session. Please try again."
                    )
                }
                return@launch
            }
            val verifiedUid = refreshed.getOrNull().orEmpty()
            val fullName = sessionStorage.getSupabaseFullName().orEmpty()
            val roleResult = if (deviceId.isNotBlank() && fullName.isNotBlank()) {
                userRoleRepository.signInWithDevice(deviceId, fullName)
            } else {
                userRoleRepository.refreshRoleForUid(verifiedUid, fullName)
            }
            if (roleResult.isFailure) {
                sessionStorage.clear()
                userRoleRepository.clearRole()
                _uiState.update {
                    it.copy(
                        isRestoringSession = false,
                        isSignedIn = false,
                        setupId = "",
                        statusMessage = roleResult.exceptionOrNull()?.message ?: "Could not check your role. Please try again."
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(isRestoringSession = false, isSignedIn = true, setupId = verifiedUid, statusMessage = null) }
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
        val authClient = supabaseAuthClient
        if (authClient == null) {
            _uiState.update { it.copy(statusMessage = "Could not start your session. Please try again.") }
            return
        }
        val fullName = "$first $last"
        _uiState.update { it.copy(isCheckingName = true, statusMessage = null) }
        viewModelScope.launch {
            val sessionResult = authClient.ensureAnonymousSession(fullName)
            val uid = sessionResult.getOrNull()
            if (uid.isNullOrBlank()) {
                sessionStorage?.clear()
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
            val roleResult = if (deviceId.isNotBlank()) {
                userRoleRepository.signInWithDevice(deviceId, fullName)
            } else {
                Result.failure(IllegalStateException("Could not read this device's ID."))
            }
            if (roleResult.isFailure) {
                sessionStorage?.removeSavedAuthForName(fullName)
                sessionStorage?.clear()
                userRoleRepository.clearRole()
                _uiState.update {
                    it.copy(
                        isCheckingName = false,
                        isSignedIn = false,
                        setupId = "",
                        statusMessage = roleResult.exceptionOrNull()?.message ?: "Could not check your role. Please try again."
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(isCheckingName = false, isSignedIn = true, setupId = uid, statusMessage = null) }
        }
    }

    fun onSwitchToClientAppClick() {
        userRoleRepository.setGuestCustomerRole()
    }

    fun onSignOut() {
        viewModelScope.launch {
            sessionStorage?.clear()
            userRoleRepository.clearRole()
            onClearSessionCaches()
            _uiState.update { it.copy(isSignedIn = false, setupId = "", statusMessage = null) }
        }
    }
}
