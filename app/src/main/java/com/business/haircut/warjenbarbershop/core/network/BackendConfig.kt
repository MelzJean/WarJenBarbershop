package com.business.haircut.warjenbarbershop.core.network

import com.business.haircut.warjenbarbershop.BuildConfig

/**
 * Backend endpoints loaded from local.properties via BuildConfig.
 */
object BackendConfig {
    val useRemoteBackend: Boolean = BuildConfig.USE_REMOTE_BACKEND
    val firebaseApiKey: String = BuildConfig.FIREBASE_API_KEY
    val firebaseRtdbUrl: String = BuildConfig.FIREBASE_RTDB_URL
    val gasWebhookUrl: String = BuildConfig.GAS_WEBHOOK_URL
    val sqlApiBaseUrl: String = BuildConfig.SQL_API_BASE_URL
    val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY
    val googleWebClientId: String = BuildConfig.GOOGLE_WEB_CLIENT_ID
}
