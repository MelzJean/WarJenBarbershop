package com.business.haircut.warjenbarbershop.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import com.business.haircut.warjenbarbershop.domain.repository.ClientRepository
import com.business.haircut.warjenbarbershop.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val clientRepository: ClientRepository,
    private val settingsRepository: SettingsRepository? = null,
    private val authRepository: AuthRepository? = null,
    private val sessionStorage: SessionStorage? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private val customerClientId: String get() = sessionStorage?.getSupabaseUid().orEmpty()

    init {
        val savedName = sessionStorage?.getSupabaseFullName().orEmpty()
        if (savedName.isNotBlank()) {
            val initials = savedName.split(" ").filter { it.isNotBlank() }.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "WJ" }
            _uiState.update { it.copy(fullName = savedName, initials = initials, phoneAndTier = "WarJen Member") }
        }
        if (customerClientId.isNotBlank()) {
            viewModelScope.launch { clientRepository.ensureClientProfile(customerClientId, savedName) }
        }
        authRepository?.currentStaff?.onEach { user ->
            if (user != null) {
                val name = user.name.ifBlank { user.email.substringBefore("@") }
                val initials = name.split(" ").filter { it.isNotBlank() }.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "WJ" }
                val subtitle = if (user.email.endsWith("@warjen.local", ignoreCase = true) || user.email.isBlank()) {
                    "WarJen Member"
                } else user.email
                _uiState.update { it.copy(fullName = name, initials = initials, phoneAndTier = subtitle) }
            }
        }?.launchIn(viewModelScope)
        clientRepository.clients.onEach { clients ->
            val uid = customerClientId
            if (uid.isBlank()) return@onEach
            val profile = clients.firstOrNull { it.clientId == uid } ?: return@onEach
            val visitsInCycle = (profile.totalVisits % 10).let { if (it == 0 && profile.totalVisits > 0) 10 else it }
            val remaining = (10 - visitsInCycle).coerceAtLeast(0)
            val formulaParts = profile.cutFormula.split("•", limit = 2).map { it.trim() }
            _uiState.update {
                it.copy(
                    loyaltyStatusText = "LOYALTY STATUS: $visitsInCycle / 10 CUTS",
                    loyaltyRemainingText = if (remaining == 0) "Free Service Ready!" else "$remaining Cuts to Free Service",
                    loyaltyProgress = visitsInCycle / 10f,
                    formulaTitle = formulaParts.getOrNull(0)?.takeIf { t -> t.isNotBlank() && t != "Standard consultation" } ?: it.formulaTitle,
                    formulaNote = formulaParts.getOrNull(1)?.takeIf { n -> n.isNotBlank() } ?: it.formulaNote
                )
            }
        }.launchIn(viewModelScope)
    }

    fun onToggleReminders() = _uiState.update {
        val next = !it.remindersEnabled
        it.copy(remindersEnabled = next, settings = it.settings.copy(appointmentReminders = next))
    }

    fun onOpenSettings() = _uiState.update { it.copy(showSettingsScreen = true, statusMessage = null) }
    fun onCloseSettings() = _uiState.update { it.copy(showSettingsScreen = false, statusMessage = null) }

    fun onToggleSmsUpdates() {
        val next = !_uiState.value.settings.smsUpdates
        _uiState.update { it.copy(settings = it.settings.copy(smsUpdates = next)) }
        val uid = customerClientId.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch { settingsRepository?.updateSmsAlerts(uid, next) }
    }

    fun onToggleQueueAlerts() {
        val next = !_uiState.value.settings.queueAlerts
        _uiState.update { it.copy(settings = it.settings.copy(queueAlerts = next)) }
        viewModelScope.launch { settingsRepository?.updateQueueAlerts(next) }
    }

    fun onToggleCalendarSync() {
        val next = !_uiState.value.settings.calendarAutoSync
        _uiState.update { it.copy(settings = it.settings.copy(calendarAutoSync = next)) }
        viewModelScope.launch { settingsRepository?.updateCalendarAutoSync(next) }
    }

    fun onToggleBiometricPay() {
        val next = !_uiState.value.settings.biometricCheckout
        _uiState.update { it.copy(settings = it.settings.copy(biometricCheckout = next)) }
        viewModelScope.launch { settingsRepository?.updateBiometricPay(next) }
    }

    fun onToggleFormulaSharing() {
        val next = !_uiState.value.settings.isFormulaPublic
        _uiState.update {
            it.copy(
                settings = it.settings.copy(isFormulaPublic = next),
                statusMessage = if (next) "Cut formula visible to all shop barbers." else "Cut formula restricted to your chair."
            )
        }
        val uid = customerClientId.takeIf { it.isNotBlank() } ?: return
        viewModelScope.launch { settingsRepository?.updateFormulaSharing(uid, next) }
    }

    fun onRequestClearCache() = _uiState.update { it.copy(settings = it.settings.copy(showClearCacheDialog = true)) }
    fun onDismissClearCache() = _uiState.update { it.copy(settings = it.settings.copy(showClearCacheDialog = false)) }

    fun onConfirmClearCache() {
        viewModelScope.launch {
            settingsRepository?.clearLocalCache()
            _uiState.update {
                it.copy(settings = it.settings.copy(showClearCacheDialog = false, cacheLabel = "Cache cleared"), statusMessage = "Local cache cleared.")
            }
        }
    }

    fun onRequestDeleteAccount() = _uiState.update { it.copy(settings = it.settings.copy(showDeleteAccountDialog = true)) }
    fun onDismissDeleteAccount() = _uiState.update { it.copy(settings = it.settings.copy(showDeleteAccountDialog = false)) }

    fun onConfirmDeleteAccount(onDeleted: () -> Unit) {
        val repository = settingsRepository
        val uid = customerClientId
        if (repository == null || uid.isBlank()) {
            _uiState.update {
                it.copy(
                    settings = it.settings.copy(showDeleteAccountDialog = false),
                    statusMessage = "Could not delete your account. Please try again."
                )
            }
            return
        }
        viewModelScope.launch {
            repository.deleteAccountAndData(uid, "")
                .onSuccess {
                    _uiState.update {
                        it.copy(settings = it.settings.copy(showDeleteAccountDialog = false), statusMessage = "Account & cut history deleted.")
                    }
                    onDeleted()
                }
                .onFailure {
                    _uiState.update {
                        it.copy(
                            settings = it.settings.copy(showDeleteAccountDialog = false),
                            statusMessage = "Could not delete your account. Please try again."
                        )
                    }
                }
        }
    }

    fun onSettingsAction(message: String) = _uiState.update { it.copy(statusMessage = message) }
    fun onEditFormulaClick() = _uiState.update { it.copy(showFormulaSheet = true, statusMessage = null) }
    fun onDismissFormula() = _uiState.update { it.copy(showFormulaSheet = false) }

    fun onSaveFormula(title: String, note: String) {
        val finalTitle = title.ifBlank { _uiState.value.formulaTitle }
        val finalNote = note.ifBlank { _uiState.value.formulaNote }
        val uid = customerClientId
        if (uid.isBlank()) {
            _uiState.update { it.copy(showFormulaSheet = false, statusMessage = "Could not save cut formula. Please try again.") }
            return
        }
        viewModelScope.launch { clientRepository.updateCutFormula(uid, "$finalTitle • $finalNote") }
        _uiState.update {
            it.copy(formulaTitle = finalTitle, formulaNote = finalNote, showFormulaSheet = false, statusMessage = "Cut formula synced.")
        }
    }

    fun onPaymentClick() = _uiState.update { it.copy(showPaymentSheet = true, statusMessage = null) }
    fun onDismissPaymentSheet() = _uiState.update { it.copy(showPaymentSheet = false) }
    fun onSelectPaymentMethod(methodLabel: String) = _uiState.update {
        it.copy(paymentMethodText = methodLabel, showPaymentSheet = false, statusMessage = "Preferred payment set to $methodLabel.")
    }
    fun onChangeShopClick() = _uiState.update { it.copy(statusMessage = "Opening WarJen Barbershop directions...") }
    fun onSignOutClick() = _uiState.update { it.copy(statusMessage = "Signed out of customer profile.") }
}
