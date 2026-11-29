package com.business.haircut.warjenbarbershop.feature.adminhome

import com.business.haircut.warjenbarbershop.core.platform.AdminNotifier
import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.QueueWaitingEntry
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun todayDateLabel(): String = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())

internal fun filterAppointmentsForStaff(
    appts: List<Appointment>,
    filter: Pair<String, String>?
): List<Appointment> {
    if (filter == null) return appts
    val (id, name) = filter
    return appts.filter { appt ->
        (id.isNotBlank() && appt.barberId == id) ||
            (name.isNotBlank() && appt.barberId.equals(name, ignoreCase = true))
    }
}

internal fun mapTodayTimelineSlots(appts: List<Appointment>): List<TimelineSlot> =
    appts.map { a ->
        val displayTime = formatTo12Hour(a.startTime)
        val summary = "${a.serviceTitle} • ${String.format(Locale.US, "₱%.2f", a.priceAmount)}"
        when (a.status) {
            AppointmentStatus.PAID -> TimelineSlot.Paid(a.id, displayTime, a.clientName, summary, a.historySummary)
            AppointmentStatus.IN_CHAIR -> TimelineSlot.InChair(a.id, displayTime, a.clientName, summary, a.priceAmount, a.note, a.historySummary)
            AppointmentStatus.CANCELLED -> TimelineSlot.Paid(a.id, displayTime, "${a.clientName} (Cancelled)", "Customer Cancelled • $summary")
            AppointmentStatus.CONFIRMED, AppointmentStatus.NO_SHOW -> TimelineSlot.Confirmed(a.id, displayTime, a.clientName, summary)
        }
    }

internal class AdminNotificationTracker(private val adminNotifier: AdminNotifier?) {
    private var hasSeededAppts = false
    private var previousApptsById: Map<String, Appointment> = emptyMap()
    private var hasSeededQueue = false
    private var previousQueueIds: Set<String> = emptySet()

    fun reset() {
        hasSeededAppts = false
        previousApptsById = emptyMap()
        hasSeededQueue = false
        previousQueueIds = emptySet()
    }

    fun onAppointmentsRefreshed(
        scoped: List<Appointment>,
        isBarberView: Boolean,
        directory: List<UserDirectoryEntry>,
        currentUserId: String = "",
        currentUserName: String = ""
    ) {
        if (hasSeededAppts) {
            notifyBookingChanges(previousApptsById, scoped, adminNotifier, isBarberView, directory, currentUserId, currentUserName)
        }
        hasSeededAppts = true
        previousApptsById = scoped.associateBy { it.id }
    }

    fun onQueueRefreshed(entries: List<QueueWaitingEntry>) {
        if (hasSeededQueue) {
            notifyQueueChanges(previousQueueIds, entries, adminNotifier)
        }
        hasSeededQueue = true
        previousQueueIds = entries.map { it.id }.toSet()
    }
}

internal fun notifyBookingChanges(
    previousById: Map<String, Appointment>,
    scoped: List<Appointment>,
    adminNotifier: AdminNotifier?,
    isBarberView: Boolean = false,
    directory: List<UserDirectoryEntry> = emptyList(),
    currentUserId: String = "",
    currentUserName: String = ""
) {
    if (adminNotifier == null) return
    val fallbackDate = todayDateLabel()
    scoped.forEach { appt ->
        val prev = previousById[appt.id]
        val datePart = appt.endTime.ifBlank { fallbackDate }
        val timePart = formatTo12Hour(appt.startTime)
        when {
            prev == null && appt.status == AppointmentStatus.CONFIRMED ->
                adminNotifier.notify("New Booking", "${appt.clientName} booked a ${appt.serviceTitle} on $datePart at $timePart")
            prev != null && prev.status != AppointmentStatus.CANCELLED && appt.status == AppointmentStatus.CANCELLED ->
                adminNotifier.notify("Booking Cancelled", "${appt.clientName} cancelled ${appt.serviceTitle} on $datePart at $timePart")
        }
        val stars = appt.ratingStars
        if (stars != null && prev?.ratingStars == null) {
            val starLabel = if (stars == 1) "1 star" else "$stars stars"
            val isSelfBarber = isBarberView ||
                (currentUserId.isNotBlank() && appt.barberId == currentUserId) ||
                (currentUserName.isNotBlank() && appt.barberId.equals(currentUserName, ignoreCase = true))
            val message = if (isSelfBarber) {
                "You received $starLabel from ${appt.clientName}"
            } else {
                val barberName = resolveNotifierBarberName(appt.barberId, directory)
                "Your barber $barberName received $starLabel from ${appt.clientName}"
            }
            adminNotifier.notify("New Barber Rating", message)
        }
    }
}

internal fun notifyQueueChanges(
    previousIds: Set<String>,
    entries: List<QueueWaitingEntry>,
    adminNotifier: AdminNotifier?
) {
    if (adminNotifier == null) return
    entries.filter { it.id !in previousIds }.forEach { entry ->
        adminNotifier.notify("Walk-In Queue", "${entry.customerName} is on the queue")
    }
}

private fun resolveNotifierBarberName(barberId: String, directory: List<UserDirectoryEntry>): String {
    val cleanId = barberId.trim()
    val matched = directory.firstOrNull {
        it.id == cleanId || it.fullName.equals(cleanId, ignoreCase = true) || it.email.equals(cleanId, ignoreCase = true)
    }
    return matched?.fullName?.ifBlank { matched.email.substringBefore("@") } ?: cleanId.ifBlank { "Barber" }
}
