---
name: security-audit
description: Security audit checklist and standards for WarJenBarbershop across Android client storage, network/auth headers, Supabase PostgREST/Storage, Firebase Auth/RTDB, Google Apps Script webhooks, and release manifest config. Trigger when auditing app security, reviewing auth/session/network code, or hardening for release.
---

# Security Audit Standard (WarJenBarbershop)

## 1. Local Storage & Credentials (`core/session/`, `AndroidManifest.xml`)
- **No plaintext secrets:** Never store raw passwords, PINs, or long-lived tokens in unencrypted `SharedPreferences`. Use Android Keystore / `EncryptedSharedPreferences` or Credential Manager.
- **Backup exclusion:** Set `android:allowBackup="false"` in `AndroidManifest.xml` (or explicitly exclude session/credential prefs in `data_extraction_rules.xml` and `backup_rules.xml`).
- **Session isolation:** Ensure logout/account switch calls `SessionStorage.clear()`, `UserRoleRepository.clearRole()`, and `AppContainer.clearCaches()`.

## 2. Backend Auth & Server-Side Enforcement (`data/remote/`, `core/network/`)
- **Never trust client-only checks:** Hiding UI (e.g., `canManageRoles = false`) is not authorization. Enforce access control server-side via Supabase RLS and Firebase RTDB rules.
- **Authenticated requests:** Pass verified user tokens (`Authorization: Bearer <jwt>` for Supabase, `?auth=<idToken>` for Firebase RTDB) on all non-public reads and all writes/deletes (`user_profiles`, `appointments`, `client_profiles`, `ledger_transactions`, `haircut_gallery`).
- **URL encoding:** Always URL-encode dynamic query/path parameters (`id`, `email`, `chairId`) before interpolating into PostgREST or RTDB URLs.
- **Secrets management:** Keep API keys and webhook URLs in gitignored `local.properties` → `BuildConfig` (never hardcoded in Kotlin source), and avoid logging tokens or PII.

## 3. Auth, OTP & Account Lifecycle (`feature/staffauth/`, `data/repository/`)
- **OTP generation:** Use `java.security.SecureRandom` (never `kotlin.random.Random`), enforce expiration (TTL) and attempt limits, or generate/verify OTPs server-side.
- **Account deletion:** Ensure account deletion removes the Firebase Auth account (passing a real `idToken`), deletes backend profile rows, and clears local session/caches.
