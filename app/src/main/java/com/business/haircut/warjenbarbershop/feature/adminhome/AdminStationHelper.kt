package com.business.haircut.warjenbarbershop.feature.adminhome

import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.domain.repository.AdminSettingsRepository
import com.business.haircut.warjenbarbershop.domain.repository.ShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal class AdminStationHelper(
    private val shopRepository: ShopRepository?,
    private val adminSettingsRepository: AdminSettingsRepository?,
    private val sessionStorage: SessionStorage?,
    private val uiState: MutableStateFlow<AdminHomeUiState>,
    private val staffFilterProvider: () -> Pair<String, String>?
) {
    private fun activeStaffId(): String =
        staffFilterProvider()?.first?.ifBlank { null } ?: sessionStorage?.getSupabaseUid().orEmpty()

    suspend fun toggleAutoNoShows() {
        val staffId = activeStaffId()
        if (staffId.isBlank()) {
            uiState.update { it.copy(statusMessage = "Could not verify staff account. Please try again.") }
            return
        }
        val next = !uiState.value.stationSettings.autoMarkNoShows
        (adminSettingsRepository?.updateAutoNoShow(staffId, next) ?: Result.success(Unit))
            .onSuccess { uiState.update { it.copy(stationSettings = it.stationSettings.copy(autoMarkNoShows = next)) } }
            .onFailure { uiState.update { it.copy(statusMessage = "Could not update auto-no-show setting.") } }
    }

    suspend fun toggleDailyStatement() {
        val staffId = activeStaffId()
        val next = !uiState.value.stationSettings.dailyClosingStatement
        uiState.update { it.copy(stationSettings = it.stationSettings.copy(dailyClosingStatement = next)) }
        if (staffId.isNotBlank()) adminSettingsRepository?.toggleDailyReport(staffId, next)
    }

    suspend fun toggleBiometricUnlock() {
        val next = !uiState.value.stationSettings.biometricStationUnlock
        uiState.update { it.copy(stationSettings = it.stationSettings.copy(biometricStationUnlock = next)) }
        adminSettingsRepository?.setBiometricUnlock(next)
    }

    suspend fun saveBuffer(mins: Int) {
        val staffId = activeStaffId()
        if (staffId.isBlank()) {
            uiState.update { it.copy(stationSettings = it.stationSettings.copy(showBufferSheet = false), statusMessage = "Could not verify staff account.") }
            return
        }
        (adminSettingsRepository?.updateSanitizeBuffer(staffId, mins) ?: Result.success(Unit))
            .onSuccess {
                uiState.update {
                    it.copy(
                        stationSettings = it.stationSettings.copy(showBufferSheet = false, cleanBufferLabel = "$mins mins auto-blocked between appointments"),
                        statusMessage = "Clean buffer set to $mins mins."
                    )
                }
            }
            .onFailure {
                uiState.update { it.copy(stationSettings = it.stationSettings.copy(showBufferSheet = false), statusMessage = "Could not save buffer time.") }
            }
    }

    suspend fun savePin(newPin: String) {
        val result = adminSettingsRepository?.updateAccessPin(newPin) ?: Result.success(Unit)
        result.onSuccess {
            uiState.update { it.copy(stationSettings = it.stationSettings.copy(showPinSheet = false), statusMessage = "Terminal PIN updated.") }
        }.onFailure { err ->
            uiState.update { it.copy(statusMessage = err.message ?: "Invalid PIN.") }
        }
    }

    suspend fun toggleClockInOut() {
        val filter = staffFilterProvider()
        val staffId = activeStaffId()
        if (staffId.isBlank()) {
            uiState.update { it.copy(statusMessage = "Could not verify staff account. Please try again.") }
            return
        }
        val currentAdminName = sessionStorage?.getSupabaseFullName()?.ifBlank { null } ?: "Admin"
        val staffName = filter?.second?.ifBlank { currentAdminName } ?: currentAdminName
        val roleLabel = if (filter != null || uiState.value.stationSettings.availableAsBarber) "Barber" else "Manager"
        val now = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        val result = shopRepository?.recordClockToggle(staffId, staffName, roleLabel, now) ?: return
        result.onSuccess { clockedIn ->
            uiState.update {
                it.copy(isClockedIn = clockedIn, statusMessage = if (clockedIn) "Clocked in at $now." else "Clocked out at $now.")
            }
        }.onFailure {
            uiState.update { it.copy(statusMessage = "Could not update clock status. Please try again.") }
        }
    }

    suspend fun toggleAvailableAsBarber() {
        val next = !uiState.value.stationSettings.availableAsBarber
        val filter = staffFilterProvider()
        val staffId = activeStaffId()
        if (staffId.isBlank()) {
            uiState.update { it.copy(statusMessage = "Could not verify staff account. Please try again.") }
            return
        }
        val currentAdminName = sessionStorage?.getSupabaseFullName()?.ifBlank { null } ?: "Admin"
        val staffName = filter?.second?.ifBlank { currentAdminName } ?: currentAdminName
        (shopRepository?.setStaffBarberMode(staffId, staffName, next) ?: Result.success(Unit))
            .onSuccess {
                uiState.update {
                    it.copy(
                        stationSettings = it.stationSettings.copy(availableAsBarber = next),
                        statusMessage = if (next) "Available as barber when clocked in." else "Admin-only mode: hidden from barber list."
                    )
                }
            }
            .onFailure { uiState.update { it.copy(statusMessage = "Could not update barber visibility. Please try again.") } }
    }
}
