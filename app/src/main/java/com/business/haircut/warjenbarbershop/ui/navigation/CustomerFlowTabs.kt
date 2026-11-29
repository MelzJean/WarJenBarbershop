package com.business.haircut.warjenbarbershop.ui.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import com.business.haircut.warjenbarbershop.core.designsystem.SpotlightStep
import com.business.haircut.warjenbarbershop.core.di.AppContainer
import com.business.haircut.warjenbarbershop.core.platform.ExternalAppLauncher
import com.business.haircut.warjenbarbershop.feature.bookings.BookingsScreen
import com.business.haircut.warjenbarbershop.feature.bookings.BookingsUiState
import com.business.haircut.warjenbarbershop.feature.bookings.BookingsViewModel
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerHomeViewModel
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerTab
import com.business.haircut.warjenbarbershop.feature.profile.CustomerSettingsScreen
import com.business.haircut.warjenbarbershop.feature.profile.ProfileScreen
import com.business.haircut.warjenbarbershop.feature.profile.ProfileUiState
import com.business.haircut.warjenbarbershop.feature.profile.ProfileViewModel

internal fun buildCustomerTourSteps(): List<SpotlightStep> = listOf(
    SpotlightStep("customer_gallery", "Pick a Cut Style", "Switch between men's and women's styles and tap any look to book."),
    SpotlightStep("customer_barbers", "Choose Your Barber", "Tap the barber icon to see who is on duty and pick your preferred barber.", isCircular = true),
    SpotlightStep("customer_walkin_queue", "Join Walk-In Queue", "Tap Join Queue when the shop is open to save your walk-in spot."),
    SpotlightStep("customer_bookings_tab", "Appointments & History", "Open Bookings anytime to view, reschedule, or cancel your upcoming appointment.")
)

@Composable
internal fun CustomerBookingsTabContent(
    context: Context,
    bookingsState: BookingsUiState,
    bookingsViewModel: BookingsViewModel
) {
    BookingsScreen(
        uiState = bookingsState,
        onSegmentSelected = bookingsViewModel::onSegmentSelected,
        onDirectionsClick = {
            val launched = ExternalAppLauncher.openMapsDirections(context, "https://maps.app.goo.gl/iGV5WRptYrmbpMCF8")
            if (!launched) bookingsViewModel.setStatusMessage("Opening directions to WarJen Barbershop...")
        },
        onRescheduleClick = bookingsViewModel::onRescheduleClick,
        onAddToCalendarClick = {
            val up = bookingsState.upcoming ?: return@BookingsScreen
            val launched = ExternalAppLauncher.openCalendarInsert(
                context = context,
                title = "WarJen Barbershop • ${up.serviceSummary}",
                location = "WarJen Barbershop (https://maps.app.goo.gl/iGV5WRptYrmbpMCF8)",
                description = "Barber: ${up.barberName}"
            )
            if (!launched) bookingsViewModel.setStatusMessage("Appointment added to calendar.")
        },
        onRebookClick = bookingsViewModel::onRebookClick,
        onDismissReschedule = bookingsViewModel::onDismissReschedule,
        onConfirmReschedule = bookingsViewModel::onConfirmReschedule,
        onCancelBookingClick = bookingsViewModel::onCancelBookingClick,
        onRateClick = bookingsViewModel::onRateBarberClick,
        onRateUpcomingClick = bookingsViewModel::onRateUpcomingClick,
        onDismissRating = bookingsViewModel::onDismissRating,
        onSubmitRating = bookingsViewModel::onSubmitRating
    )
}

@Composable
internal fun CustomerProfileTabContent(
    context: Context,
    container: AppContainer,
    profileState: ProfileUiState,
    profileViewModel: ProfileViewModel,
    customerHomeViewModel: CustomerHomeViewModel,
    onSwitchToStaffPortal: () -> Unit,
    onStartTour: () -> Unit
) {
    ProfileScreen(
        uiState = profileState,
        onEditFormulaClick = profileViewModel::onEditFormulaClick,
        onPaymentClick = profileViewModel::onPaymentClick,
        onToggleReminders = profileViewModel::onToggleReminders,
        onChangeShopClick = {
            val launched = ExternalAppLauncher.openMapsDirections(context, "https://maps.app.goo.gl/iGV5WRptYrmbpMCF8")
            if (!launched) profileViewModel.onChangeShopClick()
        },
        onSwitchToStaffPortal = onSwitchToStaffPortal,
        onSignOutClick = onSwitchToStaffPortal,
        onDismissFormula = profileViewModel::onDismissFormula,
        onSaveFormula = profileViewModel::onSaveFormula,
        onDismissPaymentSheet = profileViewModel::onDismissPaymentSheet,
        onSelectPaymentMethod = profileViewModel::onSelectPaymentMethod,
        onOpenSettingsClick = profileViewModel::onOpenSettings,
        settingsScreen = {
            CustomerSettingsScreen(
                settings = profileState.settings,
                statusMessage = profileState.statusMessage,
                onBackClick = profileViewModel::onCloseSettings,
                onToggleAppointmentReminders = profileViewModel::onToggleReminders,
                onToggleSmsUpdates = profileViewModel::onToggleSmsUpdates,
                onToggleQueueAlerts = profileViewModel::onToggleQueueAlerts,
                onToggleCalendarSync = profileViewModel::onToggleCalendarSync,
                onToggleBiometricPay = profileViewModel::onToggleBiometricPay,
                onClearCacheClick = profileViewModel::onRequestClearCache,
                onActionClick = profileViewModel::onSettingsAction,
                onToggleFormulaSharing = profileViewModel::onToggleFormulaSharing,
                onDismissClearCache = profileViewModel::onDismissClearCache,
                onConfirmClearCache = profileViewModel::onConfirmClearCache,
                onRequestDeleteAccount = profileViewModel::onRequestDeleteAccount,
                onDismissDeleteAccount = profileViewModel::onDismissDeleteAccount,
                onConfirmDeleteAccount = {
                    profileViewModel.onConfirmDeleteAccount(onDeleted = onSwitchToStaffPortal)
                },
                onReplayTour = {
                    profileViewModel.onCloseSettings()
                    customerHomeViewModel.onTabSelected(CustomerTab.DISCOVER)
                    onStartTour()
                },
                setupId = container.sessionStorage.getSupabaseUid().orEmpty()
            )
        }
    )
}
