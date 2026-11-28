package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.platform.DeviceStorageHelper
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.GasEmailEngineService
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import com.business.haircut.warjenbarbershop.domain.repository.SettingsRepository

/**
 * Coordinates local preferences, device cache clearing, Supabase SQL updates, and GAS deletion notice.
 */
class AppSettingsRepository(
    private val sqlApiClient: SqlApiClient,
    private val sessionStorage: SessionStorage,
    private val deviceStorageHelper: DeviceStorageHelper,
    private val emailEngineService: EmailEngineService
) : SettingsRepository {

    override suspend fun updateSmsAlerts(clientId: String, enabled: Boolean) {
        sessionStorage.saveBooleanPref("sms_alerts_enabled", enabled)
        sqlApiClient.patchClientBoolean(clientId, "sms_alerts_enabled", enabled)
    }

    override suspend fun updateQueueAlerts(enabled: Boolean) {
        sessionStorage.saveBooleanPref("queue_alerts_enabled", enabled)
    }

    override suspend fun updateCalendarAutoSync(enabled: Boolean) {
        sessionStorage.saveBooleanPref("calendar_auto_sync", enabled)
    }

    override suspend fun updateBiometricPay(enabled: Boolean) {
        sessionStorage.saveBooleanPref("gpay_biometric_enabled", enabled)
    }

    override suspend fun updateFormulaSharing(clientId: String, isPublic: Boolean) {
        sessionStorage.saveBooleanPref("is_formula_public", isPublic)
        sqlApiClient.patchClientBoolean(clientId, "is_formula_public", isPublic)
    }

    override suspend fun clearLocalCache(): Boolean = deviceStorageHelper.clearAppCache()

    override suspend fun deleteAccountAndData(clientId: String, email: String): Result<Unit> {
        val targetEmail = email.ifBlank { sessionStorage.loadStaff()?.email.orEmpty() }
        val jwtToken = sessionStorage.getJwtToken().orEmpty()
        sqlApiClient.deleteClientProfile(clientId)
        if (targetEmail.isNotBlank()) {
            sqlApiClient.deleteUserProfileByEmail(targetEmail)
            emailEngineService.sendAccountDeletionNotice(targetEmail)
        }
        if (jwtToken.isNotBlank()) {
            (emailEngineService as? GasEmailEngineService)?.deleteFirebaseAccount(jwtToken)
        }
        sessionStorage.clear()
        return Result.success(Unit)
    }
}
