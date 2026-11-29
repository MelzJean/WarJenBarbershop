package com.business.haircut.warjenbarbershop.domain.repository

import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppRole
import com.business.haircut.warjenbarbershop.domain.model.ClientProfile
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem
import com.business.haircut.warjenbarbershop.domain.model.LedgerTransaction
import com.business.haircut.warjenbarbershop.domain.model.LiveChairState
import com.business.haircut.warjenbarbershop.domain.model.LiveQueueState
import com.business.haircut.warjenbarbershop.domain.model.PaymentMethod
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry
import com.business.haircut.warjenbarbershop.domain.model.ShopService
import com.business.haircut.warjenbarbershop.domain.model.StaffClockLog
import com.business.haircut.warjenbarbershop.domain.model.StaffUser
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentStaff: StateFlow<StaffUser?>
    suspend fun signIn(identifier: String, pinOrPassword: String, isDevMode: Boolean): Result<StaffUser>
    suspend fun signUp(name: String, email: String, password: String): Result<StaffUser>
    suspend fun signInWithGoogleIdToken(idToken: String): Result<StaffUser>
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun restoreSession(): StaffUser? = null
    suspend fun signOut()
    suspend fun deleteAccount(idToken: String): Result<Unit> = Result.success(Unit)
}

interface AgendaRepository {
    val appointments: StateFlow<List<Appointment>>
    suspend fun addWalkIn(clientName: String, serviceTitle: String, priceAmount: Double, startTime: String, scheduledDate: String = "", barberId: String = "barber-01", clientId: String = ""): Result<Unit>
    suspend fun refreshAppointments()
    suspend fun startHaircut(appointmentId: String)
    suspend fun rescheduleAppointment(appointmentId: String, newStartTime: String)
    suspend fun cancelAppointment(appointmentId: String)
    suspend fun markPaid(appointmentId: String)
    suspend fun rateAppointment(appointmentId: String, stars: Int)
    suspend fun updateAppointmentNote(appointmentId: String, note: String)
    fun clearCache()
}

interface ClientRepository {
    val clients: StateFlow<List<ClientProfile>>
    suspend fun ensureClientProfile(clientId: String, fullName: String) {}
    suspend fun addClient(name: String, phone: String, cutFormula: String)
    suspend fun updateCutFormula(clientId: String, formula: String)
    fun clearCache()
}

interface FinanceRepository {
    val transactions: StateFlow<List<LedgerTransaction>>
    val availableBalance: StateFlow<Double>
    suspend fun logTransaction(barberId: String, grossAmount: Double, tipAmount: Double, method: PaymentMethod)
    suspend fun dispatchPayout(destination: String): Result<Double>
    fun clearCache()
}

interface ShopRepository {
    val queueState: StateFlow<LiveQueueState>
    val chairState: StateFlow<LiveChairState>
    val services: StateFlow<List<ShopService>>
    val clockLogs: StateFlow<List<StaffClockLog>>
    val queueEntries: StateFlow<List<QueueWaitingEntry>>
    suspend fun refreshQueueState()
    suspend fun toggleWalkInQueue()
    suspend fun setQueueOpen(open: Boolean)
    suspend fun joinWalkInQueue(customerName: String, cutStyle: String = "")
    suspend fun leaveWalkInQueue(idOrName: String)
    suspend fun recordClockToggle(staffId: String, staffName: String, roleLabel: String, timeLabel: String): Boolean
    suspend fun setStaffBarberMode(staffId: String, staffName: String, isBarber: Boolean) {}
    suspend fun updateChairState(chairId: String, status: String, clientName: String)
    suspend fun updateService(serviceId: String, price: Double, durationDetail: String)
    fun clearCache()
}

interface EmailEngineService {
    suspend fun sendPinResetCode(email: String, code: String, name: String = "Barber"): Result<Unit>
    suspend fun sendPayoutStatement(barberId: String, amount: Double, destination: String): Result<Unit>
    suspend fun sendNoShowWarning(clientId: String): Result<Unit>
    suspend fun sendBookingConfirmation(
        clientEmail: String,
        clientName: String,
        serviceTitle: String,
        barberName: String,
        appointmentTime: String,
        price: String
    ): Result<Unit>
    suspend fun sendCancellationOrReschedule(email: String, service: String, newSlot: String): Result<Unit>
    suspend fun sendAccountDeletionNotice(email: String): Result<Unit>
    suspend fun toggleDailyReport(barberId: String, enabled: Boolean): Result<Unit>
}

interface AdminSettingsRepository {
    suspend fun updateSanitizeBuffer(barberId: String, bufferMins: Int)
    suspend fun updateAutoNoShow(barberId: String, enabled: Boolean)
    suspend fun toggleDailyReport(barberId: String, enabled: Boolean)
    suspend fun setBiometricUnlock(enabled: Boolean)
    suspend fun updateAccessPin(newPin: String): Result<Unit>
    suspend fun signOutChair(chairId: String)
}

interface UserRoleRepository {
    val currentRole: StateFlow<AppRole?>
    val directory: StateFlow<List<UserDirectoryEntry>>
    suspend fun refreshRoleForUid(uid: String, fullName: String = ""): Result<Unit> = Result.success(Unit)
    suspend fun refreshRoleForEmail(email: String, fullName: String = ""): Result<Unit>
    suspend fun refreshDirectory()
    suspend fun updateUserRole(userId: String, newRole: UserRole, assignedChair: Int? = null): Result<Unit>
    suspend fun deleteUser(userId: String): Result<Unit> = Result.success(Unit)
    fun setGuestCustomerRole()
    fun clearRole()
}

interface GalleryRepository {
    val cuts: StateFlow<List<GalleryCutItem>>
    suspend fun refreshGallery()
    suspend fun addCutWithBytes(title: String, category: String, imageBytes: ByteArray, barberName: String): Result<Unit>
    suspend fun addCutWithUrl(title: String, category: String, imageUrl: String, barberName: String): Result<Unit>
    suspend fun deleteCut(id: String): Result<Unit>
}

interface SettingsRepository {
    suspend fun updateSmsAlerts(clientId: String, enabled: Boolean)
    suspend fun updateQueueAlerts(enabled: Boolean)
    suspend fun updateCalendarAutoSync(enabled: Boolean)
    suspend fun updateBiometricPay(enabled: Boolean)
    suspend fun updateFormulaSharing(clientId: String, isPublic: Boolean)
    suspend fun clearLocalCache(): Boolean
    suspend fun deleteAccountAndData(clientId: String, email: String): Result<Unit>
}
