package com.business.haircut.warjenbarbershop.core.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.business.haircut.warjenbarbershop.domain.model.AppRole
import com.business.haircut.warjenbarbershop.domain.model.StaffRole
import com.business.haircut.warjenbarbershop.domain.model.StaffUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SessionStorage(context: Context) {
    private val prefs = context.getSharedPreferences("warjen_staff_session", Context.MODE_PRIVATE)
    private val credPrefs = context.getSharedPreferences("warjen_saved_credentials", Context.MODE_PRIVATE)

    fun saveLoginCredentials(email: String, password: String) {
        val enc = encrypt(password) ?: return
        credPrefs.edit().putString(KEY_SAVED_EMAIL, email).putString(KEY_SAVED_PASSWORD, enc).apply()
    }

    fun loadSavedEmail(): String? = credPrefs.getString(KEY_SAVED_EMAIL, null)
    fun loadSavedPassword(): String? = credPrefs.getString(KEY_SAVED_PASSWORD, null)?.let(::decrypt)
    fun isBiometricEnabled(): Boolean = credPrefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
    fun setBiometricEnabled(enabled: Boolean) = credPrefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    fun hasCompletedWalkthrough(isStaff: Boolean): Boolean =
        prefs.getBoolean(if (isStaff) KEY_WALKTHROUGH_STAFF else KEY_WALKTHROUGH_CUSTOMER, false)
    fun setWalkthroughCompleted(isStaff: Boolean, completed: Boolean) =
        prefs.edit().putBoolean(if (isStaff) KEY_WALKTHROUGH_STAFF else KEY_WALKTHROUGH_CUSTOMER, completed).apply()

    suspend fun saveSession(jwtToken: String, staff: StaffUser, refreshToken: String = "") = withContext(Dispatchers.IO) {
        val editor = prefs.edit().putInt(KEY_SESSION_VERSION, SESSION_VERSION)
            .putString(KEY_JWT, encrypt(jwtToken) ?: "").putString(KEY_BARBER_ID, staff.barberId)
            .putString(KEY_NAME, staff.name).putString(KEY_EMAIL, staff.email)
            .putString(KEY_CHAIR, staff.chairNumber).putString(KEY_ROLE, staff.role.name)
        val encRefresh = if (refreshToken.isNotBlank()) encrypt(refreshToken) else null
        if (encRefresh != null) editor.putString(KEY_REFRESH_TOKEN, encRefresh) else editor.remove(KEY_REFRESH_TOKEN)
        editor.apply()
    }

    suspend fun saveSupabaseSession(uid: String, accessToken: String, refreshToken: String, fullName: String) = withContext(Dispatchers.IO) {
        val editor = prefs.edit().putInt(KEY_SESSION_VERSION, SESSION_VERSION)
            .putString(KEY_SUPA_UID, uid.trim()).putString(KEY_NAME, fullName.trim())
        val encAccess = if (accessToken.isNotBlank()) encrypt(accessToken) else null
        if (encAccess != null) editor.putString(KEY_SUPA_ACCESS_TOKEN, encAccess) else editor.remove(KEY_SUPA_ACCESS_TOKEN)
        val encRefresh = if (refreshToken.isNotBlank()) encrypt(refreshToken) else null
        if (encRefresh != null) editor.putString(KEY_SUPA_REFRESH_TOKEN, encRefresh) else editor.remove(KEY_SUPA_REFRESH_TOKEN)
        editor.apply()
    }

    fun getJwtToken(): String? = prefs.getString(KEY_JWT, null)?.takeIf { it.isNotBlank() }?.let(::decrypt)
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)?.takeIf { it.isNotBlank() }?.let(::decrypt)

    fun getSupabaseUid(): String? =
        if (prefs.getInt(KEY_SESSION_VERSION, 0) != SESSION_VERSION) null
        else prefs.getString(KEY_SUPA_UID, null)?.takeIf { it.isNotBlank() }

    fun getSupabaseAccessToken(): String? =
        if (prefs.getInt(KEY_SESSION_VERSION, 0) != SESSION_VERSION) null
        else prefs.getString(KEY_SUPA_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() }?.let(::decrypt)

    fun getSupabaseRefreshToken(): String? =
        if (prefs.getInt(KEY_SESSION_VERSION, 0) != SESSION_VERSION) null
        else prefs.getString(KEY_SUPA_REFRESH_TOKEN, null)?.takeIf { it.isNotBlank() }?.let(::decrypt)

    fun getSupabaseFullName(): String? = prefs.getString(KEY_NAME, null)?.takeIf { it.isNotBlank() }

    fun saveCachedRole(role: AppRole) {
        val editor = prefs.edit()
        when (role) {
            AppRole.Admin -> editor.putString(KEY_CACHED_ROLE_TYPE, "admin")
            is AppRole.Barber -> editor.putString(KEY_CACHED_ROLE_TYPE, "barber")
                .putInt(KEY_CACHED_ROLE_CHAIR, role.chairNumber)
                .putString(KEY_CACHED_ROLE_UID, role.userId).putString(KEY_CACHED_ROLE_NAME, role.barberName)
            AppRole.Customer -> editor.putString(KEY_CACHED_ROLE_TYPE, "customer")
        }
        editor.apply()
    }

    fun loadCachedRole(): AppRole? = when (prefs.getString(KEY_CACHED_ROLE_TYPE, null)) {
        "admin" -> AppRole.Admin
        "barber" -> AppRole.Barber(prefs.getInt(KEY_CACHED_ROLE_CHAIR, 1), prefs.getString(KEY_CACHED_ROLE_UID, "") ?: "", prefs.getString(KEY_CACHED_ROLE_NAME, "") ?: "")
        "customer" -> AppRole.Customer
        else -> null
    }

    fun clearCachedRole() {
        prefs.edit().remove(KEY_CACHED_ROLE_TYPE).remove(KEY_CACHED_ROLE_CHAIR)
            .remove(KEY_CACHED_ROLE_UID).remove(KEY_CACHED_ROLE_NAME).apply()
    }

    fun loadStaff(): StaffUser? {
        if (prefs.getInt(KEY_SESSION_VERSION, 0) != SESSION_VERSION) return null
        val id = prefs.getString(KEY_BARBER_ID, null)?.takeIf { it.isNotBlank() } ?: return null
        val email = prefs.getString(KEY_EMAIL, null)?.takeIf { it.isNotBlank() } ?: return null
        val name = prefs.getString(KEY_NAME, "Barber") ?: "Barber"
        val chair = prefs.getString(KEY_CHAIR, "01") ?: "01"
        val roleRaw = prefs.getString(KEY_ROLE, null)?.takeIf { it.isNotBlank() } ?: return null
        val role = runCatching { StaffRole.valueOf(roleRaw) }.getOrNull() ?: return null
        return StaffUser(id, name, email, chair, role)
    }

    suspend fun clear() = withContext(Dispatchers.IO) { prefs.edit().clear().apply() }
    fun loadFavoriteBarbers(): Set<String> = prefs.getStringSet(KEY_FAVORITES, setOf("sb-1", "sb-2")) ?: setOf("sb-1", "sb-2")
    suspend fun saveFavoriteBarbers(ids: Set<String>) = withContext(Dispatchers.IO) { prefs.edit().putStringSet(KEY_FAVORITES, ids).apply() }
    fun loadBooleanPref(key: String, default: Boolean): Boolean = prefs.getBoolean(key, default)
    suspend fun saveBooleanPref(key: String, value: Boolean) = withContext(Dispatchers.IO) { prefs.edit().putBoolean(key, value).apply() }
    fun loadStringPref(key: String, default: String): String = prefs.getString(key, default) ?: default
    suspend fun saveStringPref(key: String, value: String) = withContext(Dispatchers.IO) { prefs.edit().putString(key, value).apply() }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val spec = KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256).build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER).apply { init(spec) }.generateKey()
    }

    private fun encrypt(plainText: String): String? = runCatching {
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, getOrCreateKey()) }
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(1 + iv.size + cipherBytes.size)
        combined[0] = iv.size.toByte()
        System.arraycopy(iv, 0, combined, 1, iv.size)
        System.arraycopy(cipherBytes, 0, combined, 1 + iv.size, cipherBytes.size)
        Base64.encodeToString(combined, Base64.NO_WRAP)
    }.getOrNull()

    private fun decrypt(encoded: String): String? = runCatching {
        val combined = Base64.decode(encoded, Base64.NO_WRAP)
        val ivLength = combined[0].toInt() and 0xFF
        val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, combined.copyOfRange(1, 1 + ivLength)))
        String(cipher.doFinal(combined.copyOfRange(1 + ivLength, combined.size)), Charsets.UTF_8)
    }.getOrNull()

    private companion object {
        const val SESSION_VERSION = 3
        const val KEY_SESSION_VERSION = "session_version"
        const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        const val KEY_ALIAS = "warjen_session_aes_key"
        const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"
        const val KEY_JWT = "jwt_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_SUPA_UID = "supa_uid"
        const val KEY_SUPA_ACCESS_TOKEN = "supa_access_token"
        const val KEY_SUPA_REFRESH_TOKEN = "supa_refresh_token"
        const val KEY_CACHED_ROLE_TYPE = "cached_role_type"
        const val KEY_CACHED_ROLE_CHAIR = "cached_role_chair"
        const val KEY_CACHED_ROLE_UID = "cached_role_uid"
        const val KEY_CACHED_ROLE_NAME = "cached_role_name"
        const val KEY_BARBER_ID = "barber_id"
        const val KEY_NAME = "staff_name"
        const val KEY_SAVED_EMAIL = "saved_email"
        const val KEY_SAVED_PASSWORD = "saved_password"
        const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        const val KEY_EMAIL = "staff_email"
        const val KEY_CHAIR = "chair_number"
        const val KEY_ROLE = "staff_role"
        const val KEY_FAVORITES = "favorite_barbers"
        const val KEY_WALKTHROUGH_CUSTOMER = "has_completed_walkthrough_customer"
        const val KEY_WALKTHROUGH_STAFF = "has_completed_walkthrough_staff"
    }
}
