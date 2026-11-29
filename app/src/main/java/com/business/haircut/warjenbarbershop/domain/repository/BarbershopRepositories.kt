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
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import kotlinx.coroutines.flow.StateFlow

interface AgendaRepository {
    val appointments: StateFlow<List<Appointment>>
    suspend fun addWalkIn(clientName: String, serviceTitle: String, priceAmount: Double, startTime: String, scheduledDate: String = "", barberId: String = "", clientId: String = ""): Result<String>
    suspend fun refreshAppointments()
    suspend fun startHaircut(appointmentId: String): Result<Unit>
    suspend fun rescheduleAppointment(appointmentId: String, newStartTime: String): Result<Unit>
    suspend fun cancelAppointment(appointmentId: String): Result<Unit>
    suspend fun markPaid(appointmentId: String): Result<Unit>
    suspend fun rateAppointment(appointmentId: String, stars: Int): Result<Unit>
    suspend fun updateAppointmentNote(appointmentId: String, note: String): Result<Unit>
    fun clearCache()
}

interface ClientRepository {
    val clients: StateFlow<List<ClientProfile>>
    suspend fun ensureClientProfile(clientId: String, fullName: String) {}
    suspend fun addClient(name: String, phone: String, cutFormula: String): Result<Unit>
    suspend fun updateCutFormula(clientId: String, formula: String): Result<Unit>
    fun clearCache()
}

interface FinanceRepository {
    val transactions: StateFlow<List<LedgerTransaction>>
    val availableBalance: StateFlow<Double>
    suspend fun logTransaction(barberId: String, grossAmount: Double, tipAmount: Double, method: PaymentMethod)
    fun clearCache()
}

interface ShopRepository {
    val queueState: StateFlow<LiveQueueState>
    val chairState: StateFlow<LiveChairState>
    val services: StateFlow<List<ShopService>>
    val clockLogs: StateFlow<List<StaffClockLog>>
    val queueEntries: StateFlow<List<QueueWaitingEntry>>
    val baseCutFee: StateFlow<Double>
    suspend fun refreshQueueState()
    suspend fun toggleWalkInQueue(): Result<Unit>
    suspend fun setQueueOpen(open: Boolean): Result<Unit>
    suspend fun updateBaseCutFee(fee: Double): Result<Unit> = Result.success(Unit)
    suspend fun joinWalkInQueue(userId: String, customerName: String, cutStyle: String = ""): Result<Unit>
    suspend fun leaveWalkInQueue(identifier: String): Result<Unit>
    suspend fun recordClockToggle(staffId: String, staffName: String, roleLabel: String, timeLabel: String): Result<Boolean>
    suspend fun setStaffBarberMode(staffId: String, staffName: String, isBarber: Boolean): Result<Unit> = Result.success(Unit)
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
    suspend fun updateSanitizeBuffer(barberId: String, bufferMins: Int): Result<Unit>
    suspend fun updateAutoNoShow(barberId: String, enabled: Boolean): Result<Unit>
    suspend fun toggleDailyReport(barberId: String, enabled: Boolean)
    suspend fun setBiometricUnlock(enabled: Boolean)
    suspend fun updateAccessPin(newPin: String): Result<Unit>
    suspend fun signOutChair(chairId: String)
}

interface UserRoleRepository {
    val currentRole: StateFlow<AppRole?>
    val directory: StateFlow<List<UserDirectoryEntry>>
    suspend fun refreshRoleForUid(uid: String, fullName: String = ""): Result<Unit> = Result.success(Unit)
    suspend fun refreshRoleIfNotPreview(uid: String, fullName: String = ""): Result<Unit> = refreshRoleForUid(uid, fullName)
    suspend fun refreshDirectory()
    suspend fun updateUserRole(userId: String, newRole: UserRole, assignedChair: Int? = null): Result<Unit>
    suspend fun deleteUser(userId: String): Result<Unit> = Result.success(Unit)
    fun setGuestCustomerRole()
    fun clearRole()
    fun clearCache()
}

interface GalleryRepository {
    val cuts: StateFlow<List<GalleryCutItem>>
    suspend fun refreshGallery()
    suspend fun addCutWithBytes(title: String, category: String, imageBytes: ByteArray, barberName: String): Result<Unit>
    suspend fun addCutWithUrl(title: String, category: String, imageUrl: String, barberName: String): Result<Unit>
    suspend fun deleteCut(id: String): Result<Unit>
    fun clearCache()
}

interface SettingsRepository {
    suspend fun updateSmsAlerts(clientId: String, enabled: Boolean): Result<Unit>
    suspend fun updateQueueAlerts(enabled: Boolean)
    suspend fun updateCalendarAutoSync(enabled: Boolean)
    suspend fun updateBiometricPay(enabled: Boolean)
    suspend fun updateFormulaSharing(clientId: String, isPublic: Boolean): Result<Unit>
    suspend fun clearLocalCache(): Boolean
    suspend fun deleteAccountAndData(clientId: String, email: String): Result<Unit>
}
