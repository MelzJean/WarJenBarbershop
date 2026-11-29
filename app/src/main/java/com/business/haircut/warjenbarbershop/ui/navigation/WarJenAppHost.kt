package com.business.haircut.warjenbarbershop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.business.haircut.warjenbarbershop.core.di.LocalAppContainer
import com.business.haircut.warjenbarbershop.domain.model.AppRole
import com.business.haircut.warjenbarbershop.feature.staffauth.StaffLoginViewModel

@Composable
internal inline fun <reified T : ViewModel> flowViewModel(
    crossinline creator: () -> T
): T {
    val owner = LocalContext.current as ViewModelStoreOwner
    return remember(owner) {
        ViewModelProvider(owner, viewModelFactory { initializer { creator() } })[T::class.java]
    }
}

@Composable
fun WarJenAppHost() {
    val container = LocalAppContainer.current
    val context = LocalContext.current

    val staffLoginViewModel = flowViewModel {
        StaffLoginViewModel(
            container.authRepository,
            container.userRoleRepository,
            container.sessionStorage,
            container.supabaseAuthClient,
            container::clearCaches
        )
    }

    val currentRole by container.userRoleRepository.currentRole.collectAsStateWithLifecycle()
    val loginState by staffLoginViewModel.uiState.collectAsStateWithLifecycle()

    when (val role = currentRole) {
        is AppRole.Customer -> CustomerAppFlow(
            context = context,
            role = role,
            onSwitchToStaffPortal = staffLoginViewModel::onSignOut
        )
        is AppRole.Admin, is AppRole.Barber -> AdminRoleFlow(
            role = role,
            onSwitchToClientApp = staffLoginViewModel::onSwitchToClientAppClick,
            onSignedOut = staffLoginViewModel::onSignOut
        )
        null -> StaffLoginFlow(
            loginState = loginState,
            staffLoginViewModel = staffLoginViewModel
        )
    }
}
