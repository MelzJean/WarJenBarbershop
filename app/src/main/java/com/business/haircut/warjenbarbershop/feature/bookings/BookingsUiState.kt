package com.business.haircut.warjenbarbershop.feature.bookings

import androidx.compose.runtime.Immutable
import com.business.haircut.warjenbarbershop.core.designsystem.HapticPulse

enum class BookingSegment(val label: String) {
    UPCOMING("Upcoming"),
    PAST_HISTORY("Past History")
}

@Immutable
data class UpcomingBooking(
    val id: String,
    val countdownLabel: String,
    val dateTimeText: String,
    val serviceSummary: String,
    val barberInitials: String,
    val barberName: String,
    val barberRole: String,
    val shopName: String,
    val shopAddress: String,
    val isCompletedAwaitingRating: Boolean = false,
    val barberNote: String = ""
)

@Immutable
data class PastBookingItem(
    val id: String,
    val completedLabel: String,
    val serviceTitle: String,
    val barberAndPaid: String,
    val formulaLogged: String,
    val rebookLabel: String,
    val ratingStars: Int? = null
)

@Immutable
data class BookingDraft(
    val initialService: String = "",
    val initialBarber: String = "",
    val takenTimesByBarber: Map<String, List<String>> = emptyMap()
)

@Immutable
data class BookingsUiState(
    val selectedSegment: BookingSegment = BookingSegment.UPCOMING,
    val upcoming: UpcomingBooking? = null,
    val pastBookings: List<PastBookingItem> = emptyList(),
    val bookingDraft: BookingDraft? = null,
    val confirmedBooking: UpcomingBooking? = null,
    val showRescheduleSheet: Boolean = false,
    val ratingTarget: PastBookingItem? = null,
    val statusMessage: String? = null,
    val hapticPulse: HapticPulse? = null
)
