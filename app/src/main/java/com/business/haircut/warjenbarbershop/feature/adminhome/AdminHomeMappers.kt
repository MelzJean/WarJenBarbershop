package com.business.haircut.warjenbarbershop.feature.adminhome

import com.business.haircut.warjenbarbershop.core.platform.AdminNotifier
import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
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

internal fun notifyBookingChanges(
    previousById: Map<String, Appointment>,
    scoped: List<Appointment>,
    adminNotifier: AdminNotifier?
) {
    if (previousById.isEmpty() || adminNotifier == null) return
    val fallbackDate = todayDateLabel()
    scoped.forEach { appt ->
        val prev = previousById[appt.id]
        val datePart = appt.endTime.ifBlank { fallbackDate }
        val whenLabel = "$datePart • ${formatTo12Hour(appt.startTime)}"
        when {
            prev == null && appt.status == AppointmentStatus.CONFIRMED ->
                adminNotifier.notify("New Booking", "${appt.clientName} • ${appt.serviceTitle} ($whenLabel)")
            prev != null && prev.status != AppointmentStatus.CANCELLED && appt.status == AppointmentStatus.CANCELLED ->
                adminNotifier.notify("Booking Cancelled", "${appt.clientName} • ${appt.serviceTitle} ($whenLabel)")
        }
    }
}
