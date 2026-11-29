package com.business.haircut.warjenbarbershop.data.repository

import com.business.haircut.warjenbarbershop.domain.model.StaffRole
import com.business.haircut.warjenbarbershop.domain.model.StaffUser
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Dev-mode Firebase Auth + SQL staff_users bridge.
 */
class DevAuthRepository : AuthRepository {

    private val _currentStaff = MutableStateFlow<StaffUser?>(null)
    override val currentStaff: StateFlow<StaffUser?> = _currentStaff.asStateFlow()

    override suspend fun signIn(
        identifier: String,
        pinOrPassword: String,
        isDevMode: Boolean
    ): Result<StaffUser> {
        if (!isDevMode && (identifier.isBlank() || pinOrPassword.isBlank())) {
            return Result.failure(IllegalArgumentException("Enter your barber ID or email and password."))
        }
        val staff = StaffUser(
            barberId = "barber-01",
            name = "Marcus Vance",
            email = identifier.ifBlank { "marcus.vance@warjen.com" },
            chairNumber = "01",
            role = StaffRole.MASTER
        )
        _currentStaff.value = staff
        return Result.success(staff)
    }

    override suspend fun signUp(name: String, email: String, password: String): Result<StaffUser> =
        signIn(email, password, isDevMode = false)

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<StaffUser> =
        signIn("google-staff@warjen.com", "google", isDevMode = true)

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> = Result.success(Unit)

    override suspend fun restoreSession(): StaffUser? = _currentStaff.value

    override suspend fun signOut() {
        _currentStaff.value = null
    }
}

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
