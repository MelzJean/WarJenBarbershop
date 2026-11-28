---
name: feature-screen
description: Standards and patterns for `feature/` modules (bookings, adminhome, customerhome, gallery, metrics, profile, roles, clients, saved, shop, staffauth) and `ui/navigation/` in WarJenBarbershop. Trigger when building or editing Compose screens, sheets, `*UiState`, `*ViewModel`, or navigation flows.
---

# `feature/` & `ui/navigation/` Layer

Package roots:
- `com.business.haircut.warjenbarbershop.feature.<module>` (`adminhome`, `bookings`, `clients`, `customerhome`, `gallery`, `metrics`, `profile`, `roles`, `saved`, `shop`, `staffauth`)
- `com.business.haircut.warjenbarbershop.ui.navigation`

## 1. Feature Slice Structure & 200-Line Cap
Each feature follows MVVM + UDF with:
- `<Feature>UiState.kt` — `@Immutable` `data class`es + feature-local enums/tabs (e.g., `AdminTab`, `BookingSegment`). Computed properties (like `filteredUsers` in `RoleManagementUiState`) belong on the `UiState` or in `domain/query/`.
- `<Feature>ViewModel.kt` — Pure `androidx.lifecycle.ViewModel` with constructor-injected `domain/repository/*` interfaces (and optional `core/platform/AdminNotifier` or `core/session/SessionStorage` where needed). **Never** use `AndroidViewModel` or pass `Context`, `Activity`, or `AppContainer` into a ViewModel.
- `<Feature>Screen.kt` + focused component/sheet files (e.g., `*Cards.kt`, `*Sheet.kt`) — Keep every `.kt` file **under 200 lines** by splitting modals, headers, and cards into focused internal/private composables.

## 2. ViewModel & State Rules
- Keep `_uiState = MutableStateFlow(<Feature>UiState())` private; expose `val uiState: StateFlow<...> = _uiState.asStateFlow()`.
- Observe repository `StateFlow`s in `init` via `onEach { ... }.launchIn(viewModelScope)` or `viewModelScope.launch { repo.flow.collect { ... } }`.
- Mutate state atomically with `_uiState.update { it.copy(...) }`.
- Run async mutations inside `viewModelScope.launch`, updating `isLoading` / `statusMessage` cleanly using `Result.fold(...)`.

## 3. Stateless Compose Screens & Adaptive Layouts
- **Stateless Signature:** `<Feature>Screen` accepts `uiState: <Feature>UiState`, event lambdas (`on...Click`, `on...Changed`), optional `modifier: Modifier = Modifier`, and slot `@Composable () -> Unit` parameters for nested tabs/overlays—never a `ViewModel`, `Repository`, or `NavController`.
- **UI Early Returns (`AGENTS.md`):** Sub-screens, full-screen overlays, and loading states must return early *before* composing the parent `Scaffold` or `BoxWithConstraints` (e.g., `if (uiState.showGallery) { galleryContent(); return }`).
- **Adaptive Breakpoints (`AGENTS.md`):** Wrap screens in `BoxWithConstraints` using:
  - Compact: `< 600.dp` (single column, `widthIn(max = 460.dp)`)
  - Medium: `600.dp..839.dp` (wider centered container, e.g., `widthIn(max = 680.dp)`)
  - Expanded: `>= 840.dp` (two-pane `Row` or 2-column grid with `chunked(2)` / `widthIn(max = 960.dp)`)
  - Always include `systemBarsPadding()` / `imePadding()` where appropriate and vertical scrolling (`verticalScroll` or `LazyColumn` with stable `key = { ... }`).
- **Modals:** Use `WarJenModalSheet` from `core/designsystem/` for bottom sheets.
- **UI Copy:** Plain everyday English only (no *"Patron"*, *"Atelier"*, *"Ritual"*, *"Master Artisan"*, *"Ledger"*, *"Passcode"*, or *"Guest Pass"*).

## 4. Navigation (`ui/navigation/` & `MainActivity.kt`)
- `MainActivity` creates all `ViewModel`s using `by viewModels { viewModelFactory { initializer { ... } } }` backed by `WarJenApp.container`, and hosts `WarJenAppHost`.
- `WarJenAppHost` switches on `userRoleRepository.currentRole` (`AppRole.Customer`, `AppRole.Admin` / `AppRole.Barber`, `null` -> `StaffLoginFlow`) and delegates to `CustomerAppFlow`, `AdminRoleFlow`, or `StaffLoginFlow`.
- Keep navigation flows thin: pass immutable `uiState` and `viewModel::method` references down to stateless `*Screen` composables; avoid business logic or repository calls in Composables.
- **No Cross-Feature Coupling:** Features must never import another feature's internal screens or ViewModels; coordinate cross-feature data through `domain/repository/*` and `ui/navigation/*Flow.kt`.
