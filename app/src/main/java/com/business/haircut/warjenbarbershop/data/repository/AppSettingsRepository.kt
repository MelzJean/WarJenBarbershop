package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.core.platform.DeviceStorageHelper
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import com.business.haircut.warjenbarbershop.domain.repository.SettingsRepository

/**
 * Coordinates local preferences, device cache clearing, and Supabase/Firebase account deletion.
 */
class AppSettingsRepository(
    private val sqlApiClient: SqlApiClient,
    private val sessionStorage: SessionStorage,
    private val deviceStorageHelper: DeviceStorageHelper,
    private val emailEngineService: EmailEngineService,
    private val authRepository: AuthRepository? = null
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
        val cleanId = clientId.trim()
        if (cleanId.isBlank()) return Result.failure(IllegalArgumentException("Missing client ID."))
        val targetEmail = email.ifBlank { sessionStorage.loadStaff()?.email.orEmpty() }
        val jwtToken = sessionStorage.getJwtToken().orEmpty()
        sqlApiClient.deleteClientProfile(cleanId).getOrElse { return Result.failure(it) }
        sqlApiClient.deleteUserProfileById(cleanId).getOrElse { return Result.failure(it) }
        if (targetEmail.isNotBlank()) {
            sqlApiClient.deleteUserProfileByEmail(targetEmail).getOrElse { return Result.failure(it) }
        }
        if (jwtToken.isNotBlank()) {
            authRepository?.deleteAccount(jwtToken)?.getOrElse { return Result.failure(it) }
        }
        sessionStorage.clear()
        return Result.success(Unit)
    }
}
