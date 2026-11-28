---
name: data-layer
description: Standards and patterns for the `data/` package (`data/remote` and `data/repository`) in WarJenBarbershop. Trigger when adding or editing REST clients, Supabase PostgREST/Storage calls, Firebase Auth/RTDB sync, Google Apps Script webhooks, JSON parsing, or `*Repository` implementations.
---

# `data/` Layer (Remote Clients & Repositories)

Package root: `com.business.haircut.warjenbarbershop.data`

## 1. Dependency & Boundary Rules
- Implement interfaces declared in `domain/repository/BarbershopRepositories.kt`.
- Return `domain/model/*` types (or `Result<T>`)—never expose `JSONObject`, `JSONArray`, or network/DTO structures to `domain/` or `feature/`.
- Use `org.json.JSONObject` / `org.json.JSONArray` with `JsonHttpClient` (no unrequested third-party networking/serialization libraries).
- Check `gradle/libs.versions.toml` and `AGENTS.md` before adding any dependency.

## 2. `data/remote/` Clients
Each remote client wraps `JsonHttpClient` (and `SessionStorage` if JWT auth is needed) and gates calls on `BackendConfig.useRemoteBackend`:
- `FirebaseAuthRepository` (`RemoteAuthAndGasService.kt`): Firebase Identity Toolkit REST (`signInWithPassword`, `signUp`, `signInWithIdp`, `sendOobCode`) + `SessionStorage` persistence; falls back to dev mode when `!BackendConfig.useRemoteBackend`.
- `GasEmailEngineService` (`RemoteAuthAndGasService.kt`): Posts email/notification payloads to `BackendConfig.gasWebhookUrl`.
- `FirebaseRtdbSyncClient` (`RemoteSyncAndSqlClient.kt`): `PUT`/`GET` JSON to `/shop/chairs/{id}.json` and `/shop/settings/queue.json` on `BackendConfig.firebaseRtdbUrl`.
- `SqlApiClient` (`RemoteSyncAndSqlClient.kt`): Supabase PostgREST (`/rest/v1/*`) using `apikey = BackendConfig.supabaseAnonKey`, `Prefer: return=minimal`, and `sessionStorage.getJwtToken()` where authenticated.
- `RemoteGalleryClient.kt`: Supabase PostgREST (`haircut_gallery`) + Storage (`/storage/v1/object/haircut-gallery/...`) upload on `Dispatchers.IO`.

## 3. `data/repository/` Implementations
- **In-Memory Reactive State:** Hold a private `MutableStateFlow<...>` and expose `override val ...: StateFlow<...> = _...asStateFlow()`.
- **Optimistic Local Update + Remote Sync:** Update `_state.update { ... }` immediately for responsive UI, then call the remote client (`sqlApiClient?.`, `rtdbSyncClient?.`).
- **Safe JSON Parsing:** Wrap `JSONArray`/`JSONObject` parsing in `runCatching { ... }`, using `.optString(...)`, `.optDouble(...)`, `.optBoolean(...)`, `.isNull(...)`, and enum fallbacks (e.g., `UserRole.fromDb(...)`, `runCatching { AppointmentStatus.valueOf(...) }.getOrDefault(...)`).
- **Validation & Business Constraints:** Enforce domain constraints in repositories where applicable (e.g., `AppUserRoleRepository` enforces the 1-Co-Admin quota before patching Supabase).
- **Session Isolation (`clearCache()`):** Every stateful repository (`DevAgendaRepository`, `DevClientRepository`, `DevFinanceRepository`, `DevShopRepository`) must implement `clearCache()` to reset its `MutableStateFlow`s to empty/defaults, and be registered in `AppContainer.clearCaches()`.
- **200-Line Cap:** Keep every file under 200 lines (group closely related small repositories or split cleanly when needed).
