package com.business.haircut.warjenbarbershop.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.business.haircut.warjenbarbershop.core.designsystem.WarJenColors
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
            container.userRoleRepository,
            container.sessionStorage,
            container.supabaseAuthClient,
            container::clearCaches,
            container.deviceStorageHelper.getDeviceId()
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
        null -> if (loginState.isRestoringSession) {
            Box(
                modifier = Modifier.fillMaxSize().background(WarJenColors.Obsidian),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = WarJenColors.AntiqueBrass)
            }
        } else {
            StaffLoginFlow(
                loginState = loginState,
                staffLoginViewModel = staffLoginViewModel
            )
        }
    }
}
