---
name: core-designsystem
description: Standards and patterns for the `core/` package (`core/designsystem`, `core/di`, `core/network`, `core/platform`, `core/session`) in WarJenBarbershop. Trigger when adding or modifying shared UI components, color tokens, icons, DI wiring in `AppContainer`, HTTP/backend config, platform helpers, or session persistence.
---

# `core/` Infrastructure & Design System

Package root: `com.business.haircut.warjenbarbershop.core`

Keep `core/` strictly for genuinely shared infrastructure—never a dumping ground for feature-specific logic.

## 1. `core/designsystem/` (Theme Tokens & Shared UI)
- **Color Palette (`WarJenColors`):** Always use `WarJenColors` (`Obsidian`, `SurfaceLowest`, `SurfaceLow`, `SurfaceSlate`, `BorderSubtle`, `BorderHairline`, `TextPrimary`, `TextSecondary`, `TextMuted`, `AntiqueBrass`, `DevBadgeBg`, `ErrorContainer`, `ErrorBorder`, `ErrorText`, `ProgressSilver`) paired with `WarJenBarbershopTheme` in `ui/theme/Theme.kt`.
- **Shared Components:** Reuse before creating new widgets:
  - `WarJenModalSheet(onDismissRequest, content)` in `WarJenBottomSheet.kt` — `ModalBottomSheet` with `skipPartiallyExpanded = true`, `SurfaceSlate` container, `navigationBarsPadding()`, `imePadding()`, and `widthIn(max = 520.dp)`.
  - `WarJenInputField(...)` in `WarJenInputField.kt` — `SurfaceLowest` recessed field with `AntiqueBrass` focus border and `BorderHairline` default border.
  - `WarJenBrandHeader.kt`, `WarJenSettingsComponents.kt` (`SettingsTopBar`, etc.).
- **Custom Vector/Canvas Icons:** Drawn via Compose `Canvas` in `WarJenIcons.kt`, `WarJenNavIcons.kt`, and `WarJenActionIcons.kt` (1.5.dp stroke, `StrokeCap.Round`) rather than adding external icon packs.
- **UI Copy Rules (`AGENTS.md`):** Plain everyday English only. Never use *"Patron"*, *"Atelier"*, *"Ritual"*, *"Master Artisan"*, *"Ledger"*, *"Passcode"*, or *"Guest Pass"*.

## 2. `core/di/AppContainer.kt`
- Manual DI container owned lazily by `WarJenApp : Application` (`val container: AppContainer by lazy { AppContainer(this) }`).
- Instantiates `JsonHttpClient`, `SessionStorage`, `DeviceStorageHelper`, remote clients, repository singletons (typed to `domain/repository/*` interfaces), and `AdminNotifier`.
- **Session Isolation:** Expose `clearCaches()` in `AppContainer` and call `clearCache()` on every stateful repository (`agendaRepository`, `clientRepository`, `financeRepository`, `shopRepository`) on sign-out.
- **Wiring:** `MainActivity` resolves `ViewModel` instances via `by viewModels { viewModelFactory { initializer { ... } } }` using `appContainer.*` dependencies. Never pass `AppContainer` or `Context` into a `ViewModel`.

## 3. `core/network/`
- `BackendConfig`: Holds `useRemoteBackend` flag and endpoint constants (`firebaseApiKey`, `sqlApiBaseUrl`, `supabaseAnonKey`, `googleWebClientId`).
- `JsonHttpClient`: Lightweight `HttpURLConnection` wrapper running on `Dispatchers.IO` via `withContext(Dispatchers.IO)`, returning `Result<String>` with 10s connect/read timeouts, JSON headers, optional `bearerToken`, and `extraHeaders`. Keep DTO parsing and endpoint paths in `data/remote/`, not here.

## 4. `core/session/SessionStorage.kt`
- Wraps `SharedPreferences` (`warjen_staff_session`, `warjen_saved_credentials`) for the Supabase anonymous UID, AES-GCM encrypted access/refresh tokens, full name, cached `AppRole`, favorite barbers, walkthrough flags, and boolean/string prefs.
- All writes must run on `Dispatchers.IO` and use `.apply()` (never `.commit()`).

## 5. `core/platform/`
- Wrap Android framework APIs cleanly behind focused classes/objects:
  - `AdminNotifier(context)` — local notifications on channel `"warjen_shop_alerts"`.
  - `DeviceStorageHelper(context)` — `clearAppCache()` on `Dispatchers.IO`.
  - `ExternalAppLauncher` — `openMapsDirections(...)` and `openCalendarInsert(...)` using `Intent.FLAG_ACTIVITY_NEW_TASK` wrapped in `runCatching`.
