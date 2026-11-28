package com.business.haircut.warjenbarbershop.domain.model

enum class StaffRole {
    ADMIN,
    MASTER,
    APPRENTICE
}

data class StaffUser(
    val barberId: String,
    val name: String,
    val email: String,
    val chairNumber: String,
    val role: StaffRole
)

enum class AppointmentStatus {
    CONFIRMED,
    IN_CHAIR,
    PAID,
    NO_SHOW,
    CANCELLED
}

data class Appointment(
    val id: String,
    val barberId: String,
    val clientId: String,
    val clientName: String,
    val serviceTitle: String,
    val priceAmount: Double,
    val startTime: String,
    val endTime: String,
    val status: AppointmentStatus,
    val note: String = "",
    val historySummary: String = "",
    val ratingStars: Int? = null
)

data class ClientProfile(
    val clientId: String,
    val initials: String,
    val name: String,
    val phone: String,
    val cutFormula: String,
    val reliabilityScore: Int,
    val totalVisits: Int,
    val noShows: Int,
    val lastSeenLabel: String,
    val isVip: Boolean
)

enum class PaymentMethod {
    CASH
}

data class LedgerTransaction(
    val txId: String,
    val barberId: String,
    val grossAmount: Double,
    val tipAmount: Double,
    val paymentMethod: PaymentMethod,
    val timestampLabel: String
)

data class ShopService(
    val serviceId: String,
    val title: String,
    val durationDetail: String,
    val price: Double,
    val durationMins: Int,
    val isActive: Boolean = true
)

data class LiveQueueState(
    val isOpen: Boolean = true,
    val waitingCount: Int = 3,
    val estWaitMins: Int = 15,
    val activeBarbersCount: Int = 2
)

data class LiveChairState(
    val chairId: String = "01",
    val status: String = "IN_CHAIR",
    val clientName: String = "David M.",
    val startTimestamp: Long = 0L
)

enum class UserRole(val dbValue: String) {
    ADMIN("admin"),
    CO_ADMIN("co_admin"),
    BARBER("barber"),
    CUSTOMER("customer");

    companion object {
        fun fromDb(value: String): UserRole =
            entries.firstOrNull { it.dbValue.equals(value, ignoreCase = true) } ?: CUSTOMER
    }
}

sealed interface AppRole {
    data object Admin : AppRole
    data class Barber(val chairNumber: Int = 1, val userId: String = "", val barberName: String = "") : AppRole
    data object Customer : AppRole
}

data class UserDirectoryEntry(
    val id: String,
    val email: String,
    val fullName: String,
    val phone: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val assignedChair: Int? = null
)

data class GalleryCutItem(
    val id: String,
    val title: String,
    val category: String,
    val imageUrl: String,
    val barberName: String = ""
)

data class StaffClockLog(
    val staffId: String,
    val staffName: String,
    val roleLabel: String,
    val isClockedIn: Boolean,
    val clockInTime: String = "",
    val clockOutTime: String = ""
)

data class QueueWaitingEntry(
    val id: String,
    val customerName: String,
    val joinedAt: String,
    val cutStyle: String = ""
)
