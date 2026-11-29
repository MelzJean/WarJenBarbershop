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
    val usedChairs = mutableSetOf<Int>()
    val shopBarbers = directory
        .filter { it.role != UserRole.CUSTOMER }
        .sortedBy { if (it.role == UserRole.ADMIN) 0 else 1 }
        .mapNotNull { user ->
            val displayName = user.fullName.ifBlank { user.email.substringBefore("@") }
            val matchingLog = clockLogs.lastOrNull {
                it.staffId == user.id || it.staffName.equals(displayName, ignoreCase = true)
            }
            val isOnline = matchingLog?.isClockedIn == true
            val isManagerOnly = (user.role == UserRole.ADMIN || user.role == UserRole.CO_ADMIN) &&
                matchingLog?.roleLabel.equals("Manager", ignoreCase = true)
            if (!isOnline || isManagerOnly) return@mapNotNull null
            val preferredChair = user.assignedChair ?: 1
            val chair = if (usedChairs.add(preferredChair)) preferredChair else generateSequence(1) { it + 1 }.first { usedChairs.add(it) }
            val chairText = chair.toString().padStart(2, '0')
            val initials = displayName.split(" ").filter { it.isNotBlank() }.take(2)
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "WJ" }
            val roleLabel = when (user.role) {
                UserRole.ADMIN -> "Admin • Chair $chairText"
                UserRole.CO_ADMIN -> "Co-Admin"
                UserRole.BARBER -> "Barber • Chair $chairText"
                UserRole.CUSTOMER -> ""
            }
            val ratings = appts.filter {
                it.ratingStars != null && (it.barberId == user.id || it.barberId.equals(displayName, ignoreCase = true))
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
