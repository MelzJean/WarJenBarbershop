package com.business.haircut.warjenbarbershop.ui.navigation

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.business.haircut.warjenbarbershop.core.designsystem.ProvideSpotlightRegistry
import com.business.haircut.warjenbarbershop.core.designsystem.SpotlightCoachMarkOverlay
import com.business.haircut.warjenbarbershop.core.designsystem.SpotlightStep
import com.business.haircut.warjenbarbershop.core.di.LocalAppContainer
import com.business.haircut.warjenbarbershop.core.platform.ExternalAppLauncher
import com.business.haircut.warjenbarbershop.domain.model.AppRole
import com.business.haircut.warjenbarbershop.domain.model.GalleryCutItem
import com.business.haircut.warjenbarbershop.domain.model.UserRole
import com.business.haircut.warjenbarbershop.feature.gallery.GalleryCutDetailSheet
import com.business.haircut.warjenbarbershop.feature.bookings.BookingConfirmedSheet
import com.business.haircut.warjenbarbershop.feature.bookings.BookingsScreen
import com.business.haircut.warjenbarbershop.feature.bookings.BookingsViewModel
import com.business.haircut.warjenbarbershop.feature.bookings.CustomerBookingFlowSheet
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerBarbersSheet
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerHomeScreen
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerHomeViewModel
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerNotificationsSheet
import com.business.haircut.warjenbarbershop.feature.customerhome.CustomerTab
import com.business.haircut.warjenbarbershop.feature.customerhome.JoinQueueCutStyleSheet
import com.business.haircut.warjenbarbershop.feature.profile.CustomerSettingsScreen
import com.business.haircut.warjenbarbershop.feature.profile.ProfileScreen
import com.business.haircut.warjenbarbershop.feature.profile.ProfileViewModel
import com.business.haircut.warjenbarbershop.feature.roles.RoleManagementViewModel
import kotlinx.coroutines.delay

@Composable
internal fun CustomerAppFlow(
    context: Context,
    role: AppRole.Customer,
    onSwitchToStaffPortal: () -> Unit
) {
    val container = LocalAppContainer.current
    val customerHomeViewModel = flowViewModel {
        CustomerHomeViewModel(
            container.shopRepository,
            container.galleryRepository,
            container.agendaRepository,
            container.userRoleRepository,
            container.sessionStorage
        )
    }
    val bookingsViewModel = flowViewModel {
        BookingsViewModel(
            container.agendaRepository,
            container.financeRepository,
            container.emailEngineService,
            container.adminNotifier,
            container.clientRepository,
            container.userRoleRepository,
            container.sessionStorage
        )
    }
    val profileViewModel = flowViewModel {
        ProfileViewModel(container.clientRepository, container.settingsRepository, container.sessionStorage)
    }
    val roleManagementViewModel = flowViewModel { RoleManagementViewModel(container.userRoleRepository) }

    val customerState by customerHomeViewModel.uiState.collectAsStateWithLifecycle()
    val bookingsState by bookingsViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val roleState by roleManagementViewModel.uiState.collectAsStateWithLifecycle()
    val tabHistory = remember { mutableStateListOf<CustomerTab>() }
    var selectedGalleryCut by remember { mutableStateOf<GalleryCutItem?>(null) }
    var showWalkthrough by remember {
        mutableStateOf(!container.sessionStorage.hasCompletedWalkthrough(isStaff = false))
    }
    val customerTourSteps = remember {
        listOf(
            SpotlightStep("customer_gallery", "Pick a Cut Style", "Switch between men's and women's styles and tap any look to book."),
            SpotlightStep("customer_barbers", "Choose Your Barber", "Tap the barber icon to see who is on duty and pick your preferred barber.", isCircular = true),
            SpotlightStep("customer_walkin_queue", "Join Walk-In Queue", "Tap Join Queue when the shop is open to save your walk-in spot."),
            SpotlightStep("customer_bookings_tab", "Appointments & History", "Open Bookings anytime to view, reschedule, or cancel your upcoming appointment.")
        )
    }

    LaunchedEffect(role) {
        tabHistory.clear()
        customerHomeViewModel.onTabSelected(CustomerTab.DISCOVER)
        roleManagementViewModel.loadDirectory()
        container.galleryRepository.refreshGallery()
        var pollTick = 0
        while (true) {
            container.agendaRepository.refreshAppointments()
            container.shopRepository.refreshQueueState()
            if (pollTick > 0 && pollTick % 5 == 0) {
                container.userRoleRepository.refreshDirectory()
            }
            pollTick++
            delay(2_000L)
        }
    }

    val hasCustomerBackTarget = customerState.showBarbersSheet ||
        customerState.showNotificationsSheet ||
        bookingsState.ratingTarget != null ||
        bookingsState.confirmedBooking != null ||
        bookingsState.bookingDraft != null ||
        bookingsState.showRescheduleSheet ||
        profileState.settings.showDeleteAccountDialog ||
        profileState.settings.showClearCacheDialog ||
        profileState.showPaymentSheet ||
        profileState.showFormulaSheet ||
        profileState.showSettingsScreen ||
        tabHistory.isNotEmpty() ||
        customerState.selectedTab != CustomerTab.DISCOVER

    BackHandler(enabled = hasCustomerBackTarget) {
        when {
            customerState.showBarbersSheet -> customerHomeViewModel.onDismissBarbers()
            customerState.showNotificationsSheet -> customerHomeViewModel.onDismissNotifications()
            bookingsState.ratingTarget != null -> bookingsViewModel.onDismissRating()
            bookingsState.confirmedBooking != null -> bookingsViewModel.dismissConfirmedBooking()
            bookingsState.bookingDraft != null -> {
                bookingsViewModel.dismissBookingFlow()
                customerHomeViewModel.leaveWalkInQueueIfJoined()
            }
            bookingsState.showRescheduleSheet -> bookingsViewModel.onDismissReschedule()
            profileState.settings.showDeleteAccountDialog -> profileViewModel.onDismissDeleteAccount()
            profileState.settings.showClearCacheDialog -> profileViewModel.onDismissClearCache()
            profileState.showPaymentSheet -> profileViewModel.onDismissPaymentSheet()
            profileState.showFormulaSheet -> profileViewModel.onDismissFormula()
            profileState.showSettingsScreen -> profileViewModel.onCloseSettings()
            tabHistory.isNotEmpty() -> customerHomeViewModel.onTabSelected(tabHistory.removeAt(tabHistory.lastIndex))
            customerState.selectedTab != CustomerTab.DISCOVER -> customerHomeViewModel.onTabSelected(CustomerTab.DISCOVER)
        }
    }

    val selectCustomerTab: (CustomerTab) -> Unit = { nextTab ->
        if (nextTab != customerState.selectedTab) {
            tabHistory.add(customerState.selectedTab)
            customerHomeViewModel.onTabSelected(nextTab)
        }
    }

    val availableBarbers = customerState.barbers
        .map { it.name }
        .ifEmpty {
            roleState.users
                .filter { it.role == UserRole.BARBER }
                .map { it.fullName.ifBlank { it.email } }
        }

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
            takenTimes = draft.takenTimes,
            availableBarbers = availableBarbers,
            availableServices = customerState.services.map { "${it.name} • ${it.priceText}" },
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

    ProvideSpotlightRegistry { spotlightRegistry ->
        Box(modifier = Modifier.fillMaxSize()) {
            CustomerHomeScreen(
        uiState = customerState,
        onSearchQueryChanged = customerHomeViewModel::onSearchQueryChanged,
        onTabSelected = selectCustomerTab,
        onToggleWalkInQueue = customerHomeViewModel::onToggleWalkInQueue,
        onBookAgainClick = { bookingsViewModel.openBookingFlow(initialService = customerState.recentCutTitle) },
        onSelectBarberClick = { barber -> bookingsViewModel.openBookingFlow(initialBarber = barber.name) },
        onServiceClick = { service -> bookingsViewModel.openBookingFlow(initialService = "${service.name} • ${service.priceText}") },
        onNotificationsClick = customerHomeViewModel::onNotificationsClick,
        onSwitchToStaffPortal = onSwitchToStaffPortal,
        onRefresh = customerHomeViewModel::onRefresh,
        onBarbersClick = customerHomeViewModel::onBarbersClick,
        onGalleryCutClick = { cut -> selectedGalleryCut = cut },
        bookingsContent = {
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
        },
        profileContent = {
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
                            showWalkthrough = true
                        },
                        setupId = container.sessionStorage.getSupabaseUid().orEmpty()
                    )
                }
            )
        }
    )

            if (showWalkthrough && customerState.selectedTab == CustomerTab.DISCOVER && !hasCustomerBackTarget) {
                SpotlightCoachMarkOverlay(
                    steps = customerTourSteps,
                    registry = spotlightRegistry,
                    onFinish = {
                        container.sessionStorage.setWalkthroughCompleted(isStaff = false, completed = true)
                        showWalkthrough = false
                    }
                )
            }
        }
    }

    selectedGalleryCut?.let { cut ->
        GalleryCutDetailSheet(
            item = cut,
            onDismiss = { selectedGalleryCut = null },
            onBookClick = {
                selectedGalleryCut = null
                bookingsViewModel.openBookingFlow(initialService = cut.title)
            }
        )
    }
}
