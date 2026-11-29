package com.business.haircut.warjenbarbershop.ui.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import com.business.haircut.warjenbarbershop.core.platform.ExternalAppLauncher
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem
import com.business.haircut.warjenbarbershop.feature.bookings.BookingConfirmedSheet
import com.business.haircut.warjenbarbershop.feature.bookings.BookingsUiState
import com.business.haircut.warjenbarbershop.feature.bookings.BookingsViewModel
import com.business.haircut.warjenbarbershop.feature.bookings.CustomerBookingFlowSheet
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerBarbersSheet
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerHomeUiState
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerHomeViewModel
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerNotificationsSheet
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerTab
import com.business.haircut.warjenbarbershop.feature.customerhome.JoinQueueCutStyleSheet
import com.business.haircut.warjenbarbershop.feature.gallery.GalleryCutDetailSheet
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementUiState

@Composable
internal fun CustomerFlowSheets(
    context: Context,
    customerState: CustomerHomeUiState,
    bookingsState: BookingsUiState,
    roleState: RoleManagementUiState,
    availableBarbers: List<String>,
    selectedGalleryCut: GalleryCutItem?,
    onClearGalleryCut: () -> Unit,
    selectCustomerTab: (CustomerTab) -> Unit,
    customerHomeViewModel: CustomerHomeViewModel,
    bookingsViewModel: BookingsViewModel
) {
    if (customerState.showBarbersSheet) {
        CustomerBarbersSheet(
            barbers = customerState.barbers,
            onSelectBarberClick = { barber ->
                customerHomeViewModel.onDismissBarbers()
                bookingsViewModel.openBookingFlow(initialBarber = barber.name)
            },
            onDismiss = customerHomeViewModel::onDismissBarbers
        )
    }
    if (customerState.showNotificationsSheet) {
        CustomerNotificationsSheet(
            notifications = customerState.notifications,
            onDismiss = customerHomeViewModel::onDismissNotifications
        )
    }
    if (customerState.showJoinQueueSheet) {
        JoinQueueCutStyleSheet(
            cutStyles = customerState.galleryCuts.map { it.title }.distinct(),
            onConfirmJoin = customerHomeViewModel::onConfirmJoinQueue,
            onDismiss = customerHomeViewModel::onDismissJoinQueue
        )
    }
    bookingsState.bookingDraft?.let { draft ->
        CustomerBookingFlowSheet(
            initialService = draft.initialService,
            initialBarber = draft.initialBarber,
            takenTimesByBarber = draft.takenTimesByBarber,
            availableBarbers = availableBarbers,
            availableServices = customerState.services.map { "${it.name} • ${it.priceText}" }.ifEmpty {
                listOf("Barber Cut • ${customerState.baseCutFeeText}")
            },
            onAuthorizePayment = { service, barber, slot ->
                val matchedId = roleState.users
                    .firstOrNull { it.fullName.equals(barber, ignoreCase = true) || it.email.equals(barber, ignoreCase = true) }
                    ?.id
                    ?: customerState.barbers.firstOrNull { it.name.equals(barber, ignoreCase = true) }?.id
                    ?: ""
                customerHomeViewModel.leaveWalkInQueueIfJoined()
                bookingsViewModel.authorizeBookingPayment(service, barber, slot, matchedId)
            },
            onDismiss = {
                bookingsViewModel.dismissBookingFlow()
                customerHomeViewModel.leaveWalkInQueueIfJoined()
            }
        )
    }
    bookingsState.confirmedBooking?.let { confirmed ->
        BookingConfirmedSheet(
            booking = confirmed,
            onAddToCalendarClick = {
                val launched = ExternalAppLauncher.openCalendarInsert(
                    context = context,
                    title = "WarJen Barbershop • ${confirmed.serviceSummary}",
                    location = "WarJen Barbershop (https://maps.app.goo.gl/iGV5WRptYrmbpMCF8)",
                    description = "Barber: ${confirmed.barberName}"
                )
                if (!launched) bookingsViewModel.setStatusMessage("No calendar app found.")
            },
            onDoneClick = {
                bookingsViewModel.dismissConfirmedBooking()
                selectCustomerTab(CustomerTab.BOOKINGS)
            }
        )
    }
    selectedGalleryCut?.let { cut ->
        GalleryCutDetailSheet(
            item = cut,
            onDismiss = onClearGalleryCut,
            onBookClick = {
                onClearGalleryCut()
                bookingsViewModel.openBookingFlow(initialService = cut.title)
            }
        )
    }
}
