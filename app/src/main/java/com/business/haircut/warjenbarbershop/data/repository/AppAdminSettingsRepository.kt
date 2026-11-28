package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.FirebaseRtdbSyncClient
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.repository.AdminSettingsRepository
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService

/**
 * Coordinates Admin Station Settings across Supabase SQL, Firebase RTDB, GAS, and local prefs.
 */
class AppAdminSettingsRepository(
    private val sqlApiClient: SqlApiClient,
    private val rtdbSyncClient: FirebaseRtdbSyncClient,
    private val emailEngineService: EmailEngineService,
    private val authRepository: AuthRepository,
    private val sessionStorage: SessionStorage
) : AdminSettingsRepository {

    override suspend fun updateSanitizeBuffer(barberId: String, bufferMins: Int) {
        sqlApiClient.patchStaffUser(barberId, mapOf("buffer_mins" to bufferMins))
    }

    override suspend fun updateAutoNoShow(barberId: String, enabled: Boolean) {
        sqlApiClient.patchStaffUser(barberId, mapOf("auto_noshow_enabled" to enabled))
    }

    override suspend fun toggleDailyReport(barberId: String, enabled: Boolean) {
        emailEngineService.toggleDailyReport(barberId, enabled)
    }

    override suspend fun setBiometricUnlock(enabled: Boolean) {
        sessionStorage.saveBooleanPref("biometric_station_unlock", enabled)
    }

    override suspend fun updateAccessPin(newPin: String): Result<Unit> {
        if (newPin.length != 6) return Result.failure(IllegalArgumentException("Enter a 6-digit PIN."))
        return Result.success(Unit)
    }

    override suspend fun signOutChair(chairId: String) {
        rtdbSyncClient.writeChairState(chairId, "OFFLINE", "", System.currentTimeMillis())
        authRepository.signOut()
    }
}
