package com.business.haircut.warjenbarbershop.core.session

import android.content.SharedPreferences
import org.json.JSONObject

/**
 * Stores AES-encrypted per-person anonymous Supabase auth tokens across sign-outs.
 */
internal class AuthSessionVault(
    private val credPrefs: SharedPreferences,
    private val encrypt: (String) -> String?,
    private val decrypt: (String) -> String?
) {
    fun save(fullName: String, uid: String, refreshToken: String) {
        val key = normalizeName(fullName)
        if (key.isBlank() || uid.isBlank() || refreshToken.isBlank()) return
        val root = loadRoot()
        root.put(key, JSONObject().put("uid", uid.trim()).put("refreshToken", refreshToken))
        persistRoot(root)
    }

    fun findRefreshToken(fullName: String): String? {
        val key = normalizeName(fullName)
        if (key.isBlank()) return null
        return loadRoot().optJSONObject(key)?.optString("refreshToken", "")?.takeIf { it.isNotBlank() }
    }

    fun removeByName(fullName: String) {
        val key = normalizeName(fullName)
        if (key.isBlank()) return
        val root = loadRoot()
        if (root.has(key)) {
            root.remove(key)
            persistRoot(root)
        }
    }

    fun removeByUid(uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank()) return
        val root = loadRoot()
        val keysToRemove = buildList {
            val iter = root.keys()
            while (iter.hasNext()) {
                val key = iter.next()
                if (root.optJSONObject(key)?.optString("uid") == cleanUid) add(key)
            }
        }
        if (keysToRemove.isNotEmpty()) {
            keysToRemove.forEach { root.remove(it) }
            persistRoot(root)
        }
    }

    private fun loadRoot(): JSONObject {
        val raw = credPrefs.getString(KEY_SAVED_AUTH_SESSIONS, null)?.let(decrypt) ?: return JSONObject()
        return runCatching { JSONObject(raw) }.getOrDefault(JSONObject())
    }

    private fun persistRoot(root: JSONObject) {
        val enc = encrypt(root.toString()) ?: return
        credPrefs.edit().putString(KEY_SAVED_AUTH_SESSIONS, enc).apply()
    }

    private fun normalizeName(fullName: String): String =
        fullName.trim().lowercase().replace(WHITESPACE_REGEX, " ")

    private companion object {
        const val KEY_SAVED_AUTH_SESSIONS = "saved_auth_sessions_enc"
        val WHITESPACE_REGEX = Regex("\\s+")
    }
}
