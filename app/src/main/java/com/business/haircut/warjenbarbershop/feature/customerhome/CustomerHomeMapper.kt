package com.business.haircut.warjenbarbershop.feature.customerhome

import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.LiveQueueState
import com.business.haircut.warjenbarbershop.domain.model.ShopService
import com.business.haircut.warjenbarbershop.domain.model.StaffClockLog
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import java.util.Locale

internal fun mapAndFilterServices(services: List<ShopService>, queryLower: String): List<SignatureServiceItem> {
    val mapped = services.map { s ->
        SignatureServiceItem(s.serviceId, s.title, "${s.durationDetail} • ${s.durationMins}m", String.format(Locale.US, "₱%.2f", s.price))
    }
    return if (queryLower.isEmpty()) mapped else mapped.filter {
        it.name.lowercase().contains(queryLower) || it.description.lowercase().contains(queryLower)
    }
}

internal fun buildOnlineShopBarbers(
    directory: List<UserDirectoryEntry>,
    clockLogs: List<StaffClockLog>,
    appts: List<Appointment>,
    queryLower: String
): List<BarberShowcaseItem> {
    val shopBarbers = directory
        .filter { it.role != UserRole.CUSTOMER }
        .mapNotNull { user ->
            val displayName = user.fullName.ifBlank { user.email.substringBefore("@") }
            val matchingLog = clockLogs.firstOrNull {
                it.staffId == user.id || it.staffName.equals(displayName, ignoreCase = true) || (user.role == UserRole.ADMIN && it.staffId == "admin-01")
            }
            val isOnline = matchingLog?.isClockedIn == true
            val isManagerOnly = (user.role == UserRole.ADMIN || user.role == UserRole.CO_ADMIN) &&
                matchingLog?.roleLabel.equals("Manager", ignoreCase = true)
            if (!isOnline || isManagerOnly) return@mapNotNull null
            val initials = displayName.split(" ").filter { it.isNotBlank() }.take(2)
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "WJ" }
            val roleLabel = when (user.role) {
                UserRole.ADMIN -> "Admin • Chair ${(user.assignedChair ?: 1).toString().padStart(2, '0')}"
                UserRole.CO_ADMIN -> "Co-Admin"
                UserRole.BARBER -> "Barber • Chair ${(user.assignedChair ?: 1).toString().padStart(2, '0')}"
                UserRole.CUSTOMER -> ""
            }
            val ratings = appts.filter {
                it.ratingStars != null && (it.barberId == user.id || (user.role == UserRole.ADMIN && it.barberId == "barber-01"))
            }.mapNotNull { it.ratingStars }
            val ratingText = if (ratings.isEmpty()) "New" else "★ ${String.format(Locale.US, "%.1f", ratings.average())} (${ratings.size})"
            BarberShowcaseItem(user.id, initials, displayName, roleLabel, ratingText, "Online", isFeatured = user.role == UserRole.ADMIN)
        }
    return if (queryLower.isEmpty()) shopBarbers else shopBarbers.filter {
        it.name.lowercase().contains(queryLower) || it.role.lowercase().contains(queryLower)
    }
}

internal fun buildCustomerNotices(
    appts: List<Appointment>,
    queue: LiveQueueState,
    queueMsg: String
): List<CustomerNotificationItem> = buildList {
    appts.filter { it.status == AppointmentStatus.IN_CHAIR || it.status == AppointmentStatus.CONFIRMED }
        .forEach { appt ->
            val inChair = appt.status == AppointmentStatus.IN_CHAIR
            add(
                CustomerNotificationItem(
                    id = "appt-${appt.id}",
                    title = if (inChair) "Your Chair Is Ready" else "Upcoming Appointment",
                    detail = "${appt.serviceTitle} • ${appt.endTime.ifBlank { "Today" }} ${appt.startTime}",
                    badge = if (inChair) "IN CHAIR" else "CONFIRMED"
                )
            )
        }
    add(
        CustomerNotificationItem(
            id = "queue-status",
            title = if (queue.isOpen) "Walk-In Queue Open" else "Walk-In Queue Paused",
            detail = queueMsg,
            badge = if (queue.isOpen) "LIVE" else "PAUSED"
        )
    )
}
