package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.repository.AdminSettingsRepository

/**
 * Coordinates Admin Station Settings across Supabase SQL and local prefs.
 */
class AppAdminSettingsRepository(
    private val sqlApiClient: SqlApiClient,
    private val sessionStorage: SessionStorage
) : AdminSettingsRepository {

    override suspend fun updateSanitizeBuffer(barberId: String, bufferMins: Int): Result<Unit> =
        sqlApiClient.patchStaffUser(barberId, mapOf("buffer_mins" to bufferMins))

    override suspend fun updateAutoNoShow(barberId: String, enabled: Boolean): Result<Unit> =
        sqlApiClient.patchStaffUser(barberId, mapOf("auto_noshow_enabled" to enabled))

    override suspend fun toggleDailyReport(barberId: String, enabled: Boolean) {
        sessionStorage.saveBooleanPref("daily_closing_statement", enabled)
    }

    override suspend fun setBiometricUnlock(enabled: Boolean) {
        sessionStorage.saveBooleanPref("biometric_station_unlock", enabled)
    }

    override suspend fun updateAccessPin(newPin: String): Result<Unit> {
        if (newPin.length != 6) return Result.failure(IllegalArgumentException("Enter a 6-digit PIN."))
        return Result.success(Unit)
    }

    override suspend fun signOutChair(chairId: String) {
        sessionStorage.clear()
    }
}
