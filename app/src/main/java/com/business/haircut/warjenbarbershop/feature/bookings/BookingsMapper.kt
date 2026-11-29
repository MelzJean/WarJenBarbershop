package com.business.haircut.warjenbarbershop.feature.bookings

import com.business.haircut.warjenbarbershop.domain.model.Appointment
import com.business.haircut.warjenbarbershop.domain.model.AppointmentStatus
import com.business.haircut.warjenbarbershop.domain.model.UserDirectoryEntry
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import com.business.haircut.warjenbarbershop.domain.model.formatTo12Hour
import java.util.Locale

internal fun resolveBookingBarberName(barberId: String, directory: List<UserDirectoryEntry>): String {
    val matched = directory.firstOrNull {
        it.id == barberId || it.fullName.equals(barberId, ignoreCase = true)
    }
    return when {
        matched != null -> matched.fullName.ifBlank { matched.email.substringBefore("@") }
        barberId.isNotBlank() -> barberId
        else -> "WarJen Barber"
    }
}

internal fun resolveBookingBarberId(barberName: String, directory: List<UserDirectoryEntry>): String {
    val trimmed = barberName.trim()
    if (trimmed.isBlank()) return ""
    val staff = directory.filter { it.role != UserRole.CUSTOMER }
    return staff.firstOrNull {
        it.id == trimmed ||
            it.fullName.equals(trimmed, ignoreCase = true) ||
            it.email.equals(trimmed, ignoreCase = true) ||
            it.email.substringBefore("@").equals(trimmed, ignoreCase = true)
    }?.id.orEmpty()
}

internal fun buildTakenTimesByBarber(
    appointments: List<Appointment>,
    directory: List<UserDirectoryEntry>
): Map<String, List<String>> {
    val grouped = mutableMapOf<String, MutableList<String>>()
    appointments
        .filter { it.status == AppointmentStatus.CONFIRMED || it.status == AppointmentStatus.IN_CHAIR }
        .forEach { appt ->
            val matched = directory.firstOrNull {
                it.id == appt.barberId ||
                    it.fullName.equals(appt.barberId, ignoreCase = true) ||
                    it.email.equals(appt.barberId, ignoreCase = true)
            }
            val keys = buildSet {
                add(appt.barberId.trim().lowercase())
                add(resolveBookingBarberName(appt.barberId, directory).trim().lowercase())
                matched?.fullName?.trim()?.lowercase()?.let(::add)
                matched?.email?.trim()?.lowercase()?.let(::add)
                matched?.email?.substringBefore("@")?.trim()?.lowercase()?.let(::add)
            }.filter { it.isNotBlank() }
            keys.forEach { key -> grouped.getOrPut(key) { mutableListOf() }.add(appt.startTime) }
        }
    return grouped.mapValues { (_, times) -> times.distinct() }
}

internal fun mapUpcomingBookingItem(
    a: Appointment,
    existing: UpcomingBooking?,
    directory: List<UserDirectoryEntry>
): UpcomingBooking {
    val resolvedBarber = resolveBookingBarberName(a.barberId, directory)
    val initials = resolvedBarber.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifBlank { "WJ" }
    val countdownLabel = when (a.status) {
        AppointmentStatus.PAID -> "HAIRCUT COMPLETED"
        AppointmentStatus.IN_CHAIR -> "IN CHAIR"
        else -> "CONFIRMED"
    }
    return UpcomingBooking(
        id = a.id,
        countdownLabel = countdownLabel,
        dateTimeText = "${a.endTime} • ${formatTo12Hour(a.startTime)}".trim(' ', '•'),
        serviceSummary = "${a.serviceTitle} • ${String.format(Locale.US, "₱%.2f", a.priceAmount)}",
        barberInitials = existing?.barberInitials ?: initials,
        barberName = existing?.barberName ?: resolvedBarber,
        barberRole = "Barber",
        shopName = "📍 WarJen Barbershop",
        shopAddress = "Get Directions →",
        isCompletedAwaitingRating = a.status == AppointmentStatus.PAID,
        barberNote = a.note
    )
}

internal fun mapPastBookingItem(a: Appointment, directory: List<UserDirectoryEntry>): PastBookingItem {
    val barberName = resolveBookingBarberName(a.barberId, directory)
    return PastBookingItem(
        id = a.id,
        completedLabel = "HAIRCUT COMPLETED • ${a.endTime.ifBlank { "Today" }} • ${formatTo12Hour(a.startTime)}",
        serviceTitle = a.serviceTitle,
        barberAndPaid = "Barber: $barberName • ${String.format(Locale.US, "₱%.2f", a.priceAmount)}",
        formulaLogged = "Barber note: ${a.note.ifBlank { "No barber note logged" }}",
        rebookLabel = "Book Again",
        ratingStars = a.ratingStars
    )
}
