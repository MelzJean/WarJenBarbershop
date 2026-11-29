package com.business.haircut.warjenbarbershop.core.di

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.business.haircut.warjenbarbershop.core.network.JsonHttpClient
import com.business.haircut.warjenbarbershop.core.platform.AdminNotifier
import com.business.haircut.warjenbarbershop.core.platform.DeviceStorageHelper
import com.business.haircut.warjenbarbershop.core.session.SessionStorage
import com.business.haircut.warjenbarbershop.data.remote.FirebaseAuthRepository
import com.business.haircut.warjenbarbershop.data.remote.FirebaseRtdbSyncClient
import com.business.haircut.warjenbarbershop.data.remote.RemoteGalleryClient
import com.business.haircut.warjenbarbershop.data.remote.SqlApiClient
import com.business.haircut.warjenbarbershop.data.remote.SupabaseAuthClient
import com.business.haircut.warjenbarbershop.data.repository.AppAdminSettingsRepository
import com.business.haircut.warjenbarbershop.data.repository.AppGalleryRepository
import com.business.haircut.warjenbarbershop.data.repository.AppSettingsRepository
import com.business.haircut.warjenbarbershop.data.repository.AppUserRoleRepository
import com.business.haircut.warjenbarbershop.data.repository.DevAgendaRepository
import com.business.haircut.warjenbarbershop.data.repository.DevClientRepository
import com.business.haircut.warjenbarbershop.data.repository.DevEmailEngineService
import com.business.haircut.warjenbarbershop.data.repository.DevFinanceRepository
import com.business.haircut.warjenbarbershop.data.repository.DevShopRepository
import com.business.haircut.warjenbarbershop.domain.repository.AdminSettingsRepository
import com.business.haircut.warjenbarbershop.domain.repository.AgendaRepository
import com.business.haircut.warjenbarbershop.domain.repository.AuthRepository
import com.business.haircut.warjenbarbershop.domain.repository.ClientRepository
import com.business.haircut.warjenbarbershop.domain.repository.EmailEngineService
import com.business.haircut.warjenbarbershop.domain.repository.FinanceRepository
import com.business.haircut.warjenbarbershop.domain.repository.GalleryRepository
import com.business.haircut.warjenbarbershop.domain.repository.SettingsRepository
import com.business.haircut.warjenbarbershop.domain.repository.ShopRepository
import com.business.haircut.warjenbarbershop.domain.repository.UserRoleRepository

/**
 * Dependency container owning network clients, session storage, and repository singletons.
 */
class AppContainer(context: Context) {
    private val httpClient = JsonHttpClient()
    val sessionStorage = SessionStorage(context.applicationContext)
    val deviceStorageHelper = DeviceStorageHelper(context.applicationContext)
    private val rtdbSyncClient = FirebaseRtdbSyncClient(httpClient, sessionStorage)
    private val sqlApiClient = SqlApiClient(httpClient, sessionStorage)
    val supabaseAuthClient = SupabaseAuthClient(httpClient, sessionStorage)

    val authRepository: AuthRepository = FirebaseAuthRepository(httpClient, sessionStorage, sqlApiClient)
    val agendaRepository: AgendaRepository = DevAgendaRepository(sqlApiClient)
    val clientRepository: ClientRepository = DevClientRepository(sqlApiClient)
    val financeRepository: FinanceRepository = DevFinanceRepository(sqlApiClient)
    val shopRepository: ShopRepository = DevShopRepository(rtdbSyncClient, sqlApiClient, sessionStorage)
    val emailEngineService: EmailEngineService = DevEmailEngineService()
    val settingsRepository: SettingsRepository = AppSettingsRepository(sqlApiClient, sessionStorage, deviceStorageHelper, emailEngineService, authRepository)
    val adminSettingsRepository: AdminSettingsRepository = AppAdminSettingsRepository(
        sqlApiClient,
        rtdbSyncClient,
        emailEngineService,
        authRepository,
        sessionStorage
    )
    val userRoleRepository: UserRoleRepository = AppUserRoleRepository(sqlApiClient, sessionStorage)
    val galleryRepository: GalleryRepository = AppGalleryRepository(RemoteGalleryClient(httpClient, sessionStorage))
    val adminNotifier = AdminNotifier(context.applicationContext)

    fun clearCaches() {
        agendaRepository.clearCache()
        clientRepository.clearCache()
        financeRepository.clearCache()
        shopRepository.clearCache()
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer not provided")
}
