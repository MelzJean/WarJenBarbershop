package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.platform.DeviceStorageHelper
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import com.business.haircut.warjenbarbershop.domain.repository.SettingsRepository

/**
 * Coordinates local preferences, device cache clearing, and Supabase account deletion.
 */
class AppSettingsRepository(
    private val sqlApiClient: SqlApiClient,
    private val sessionStorage: SessionStorage,
    private val deviceStorageHelper: DeviceStorageHelper,
    private val emailEngineService: EmailEngineService
) : SettingsRepository {

    override suspend fun updateSmsAlerts(clientId: String, enabled: Boolean): Result<Unit> {
        val result = sqlApiClient.patchClientBoolean(clientId, "sms_alerts_enabled", enabled)
        if (result.isSuccess) sessionStorage.saveBooleanPref("sms_alerts_enabled", enabled)
        return result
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

    override suspend fun updateFormulaSharing(clientId: String, isPublic: Boolean): Result<Unit> {
        val result = sqlApiClient.patchClientBoolean(clientId, "is_formula_public", isPublic)
        if (result.isSuccess) sessionStorage.saveBooleanPref("is_formula_public", isPublic)
        return result
    }

    override suspend fun clearLocalCache(): Boolean = deviceStorageHelper.clearAppCache()

    override suspend fun deleteAccountAndData(clientId: String, email: String): Result<Unit> {
        val cleanId = clientId.trim()
        if (cleanId.isBlank()) return Result.failure(IllegalArgumentException("Missing client ID."))
        val targetEmail = email.trim()
        sqlApiClient.deleteClientProfile(cleanId).getOrElse { return Result.failure(it) }
        sqlApiClient.deleteUserProfileById(cleanId).getOrElse { return Result.failure(it) }
        if (targetEmail.isNotBlank()) {
            sqlApiClient.deleteUserProfileByEmail(targetEmail).getOrElse { return Result.failure(it) }
        }
        sessionStorage.removeSavedAuthByUid(cleanId)
        sessionStorage.clear()
        return Result.success(Unit)
    }
}
