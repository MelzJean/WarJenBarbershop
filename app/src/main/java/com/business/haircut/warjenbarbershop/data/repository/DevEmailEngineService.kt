package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService

/**
 * No-op email service stub used when external email notifications are disabled.
 */
class DevEmailEngineService : EmailEngineService {
    override suspend fun sendPinResetCode(email: String, code: String, name: String): Result<Unit> = Result.success(Unit)
    override suspend fun sendPayoutStatement(barberId: String, amount: Double, destination: String): Result<Unit> = Result.success(Unit)
    override suspend fun sendNoShowWarning(clientId: String): Result<Unit> = Result.success(Unit)
    override suspend fun sendBookingConfirmation(
        clientEmail: String,
        clientName: String,
        serviceTitle: String,
        barberName: String,
        appointmentTime: String,
        price: String
    ): Result<Unit> = Result.success(Unit)
    override suspend fun sendCancellationOrReschedule(email: String, service: String, newSlot: String): Result<Unit> = Result.success(Unit)
    override suspend fun sendAccountDeletionNotice(email: String): Result<Unit> = Result.success(Unit)
    override suspend fun toggleDailyReport(barberId: String, enabled: Boolean): Result<Unit> = Result.success(Unit)
}
