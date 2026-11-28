ARCHITECTURE.md

# Android Application Architecture Standard

- **Architecture:** Feature-First + Pragmatic Clean Architecture + MVVM + UDF
- **Language / UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **DI:** `AppContainer` + `LocalAppContainer` + `viewModelFactory` *(default)* / Hilt *(when project/team size justifies)*
- **Concurrency:** Kotlin Coroutines, `StateFlow`, `Flow`

> **Core Philosophy (KISS · YAGNI · SoC · DIP):** Build the simplest architecture that preserves correctness, testability, scalability, and strict boundaries. Never add abstractions you don't need yet—and never break boundaries when moving fast.

---

## 1. Technology Stack (Default Baseline)
*Override per project only when technically justified; manage versions in `gradle/libs.versions.toml`.*

| Layer | Default Technology |
|---|---|
| Language & UI | Kotlin, Jetpack Compose, Material 3 |
| Navigation | Navigation Compose (Single-Activity) |
| DI | `AppContainer` + `LocalAppContainer` *(or Hilt)* |
| Async & Reactive State | Kotlin Coroutines, `Flow`, `StateFlow` |
| Local Database / Prefs | Room *(structured/offline)*, Jetpack DataStore *(prefs)* |
| Networking | Retrofit / Ktor / BaaS SDK *(project-specific)* |
| Serialization | Kotlinx Serialization |
| Image Loading | Coil *(async, downsampled, EXIF-aware)* |
| Background Work | WorkManager |
| Testing | JUnit, `kotlinx-coroutines-test`, Turbine, Compose UI Test |

---

## 2. Package Structure (Feature-First)
*Start in a single `:app` module. Keep boundaries clean so packages can be extracted into `:core:*` and `:feature:*` Gradle modules later without rewriting code.*

```text
com.example.app/
├─ MyApp.kt                        # Application owning AppContainer (or @HiltAndroidApp)
├─ MainActivity.kt                 # Thin host: applies theme, sets LocalAppContainer, renders AppNavHost
├─ core/                           # Genuinely shared infrastructure (never a dumping ground)
│  ├─ designsystem/                # Theme, colors, typography, shapes, shared UI components
│  ├─ network/                     # HTTP/API client setup, interceptors (no DTOs or business logic)
│  ├─ database/                    # Room database & migrations (when used)
│  ├─ session/                     # Auth/session StateFlow, token storage, sync coordinator
│  ├─ platform/                    # Android platform wrappers (notifications, alarms, files, Cast) behind interfaces
│  └─ di/                          # AppContainer (private Application) + LocalAppContainer
├─ domain/                         # 100% Pure Kotlin (ZERO android.*, androidx.*, compose.*, or data.* imports)
│  ├─ model/                       # Shared domain entities
│  ├─ repository/                  # Repository & platform service interfaces
│  └─ query/                       # Reusable business rules, calculations, validation, use cases
├─ data/                           # Implementation details hidden behind domain/ interfaces
│  ├─ local/                       # Room DAOs, DataStore / SharedPreferences wrappers
│  ├─ remote/                      # API services, DTOs, remote data sources, mappers
│  └─ repository/                  # *RepositoryImpl coordinating remote + cache + DTO/Entity mappers
├─ ui/
│  └─ navigation/                  # Thin root AppNavHost (~50–100 line route switchboard)
└─ feature/
   └─ /              # Self-contained 5-file slice (omit optional files if simple):
      ├─ Routes.kt        # Route constants or @Serializable type-safe routes
      ├─ UiState.kt       # Immutable @Stable / @Immutable state (+ Event/Action if needed)
      ├─ ViewModel.kt     # Pure ViewModel (constructor-injected interfaces only)
      ├─ Graph.kt         # NavGraphBuilder extension wiring LocalAppContainer + VM ↔ Screen
      └─ Screen.kt        # Stateless @Composable UI + @Preview

3. Dependency Rules (Strict)

feature/* & ui/ ──▶ domain/ ◀── data/

  - domain/ must have zero android.*, androidx.*, Compose, Room, or networking
    SDK imports—100% unit-testable on the JVM.
  - feature/ & ui/ may only depend on domain/ and core/designsystem/ (plus
    core/session/). They must never import data.*, DTOs, Room entities, or
    backend SDKs directly.
  - data/ implements domain/repository/ interfaces and maps DTOs/entities into
    domain/model/ before returning.
  - No cross-feature coupling: Features must never import another feature's
    internal screen or ViewModel. Share models/contracts via domain/.

4. MVVM + Unidirectional Data Flow (UDF) & Navigation

  - Data flows down (StateFlow<*UiState>), events flow up (onEvent / lambdas).
  - 1 Screen/Flow = 1 ViewModel + 1 Immutable UiState: Never create a monolithic
    AppViewModel or global AppUiState.
  - Stateless Screens: *Screen.kt takes only immutable *UiState and event
    callbacks—never a ViewModel, Repository, AppContainer, or NavController.
  - No Framework Leaks in ViewModels: Never extend AndroidViewModel or pass
    Context, Application, Activity, View, or AppContainer into a ViewModel. Keep
    application private inside AppContainer.
  - Self-Contained *Graph.kt & Thin AppNavHost.kt: Each *Graph.kt resolves its
    ViewModel via LocalAppContainer.current + viewModel(factory = ...) and
    collects uiState via collectAsStateWithLifecycle(). Pass stable IDs in
    routes (not whole objects), and never put repository calls or business logic
    inside AppNavHost.kt.

5. State, Concurrency & Performance Rules

  - Lifecycle & State: Keep MutableStateFlow private; expose StateFlow via
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000),
    initialValue) seeded from cached repo .values (zero 1-frame empty flashes).
    Always collect in Compose with collectAsStateWithLifecycle()—never
    collectAsState().
  - One-Time Effects: Model navigation, snackbars, and dialogs via state
    properties (with consumed callbacks) or a Channel (receiveAsFlow())—avoid
    SharedFlow for events that must not be dropped.
  - Main-Thread Protection:
      - Disk, DB, JSON, and SharedPreferences writes → Dispatchers.IO (always
        .apply(), never .commit()).
      - Heavy combine(...) joins, sorting, and filtering →
        .flowOn(Dispatchers.Default) before .stateIn(...).
      - Long lists → LazyColumn / LazyRow with stable key = { ... } lambdas.
      - Images → Async, downsampled, EXIF-aware loading (Coil or ImageDecoder on
        Dispatchers.IO).
  - Compose Stability: Use val immutable data class / sealed interface types. If
    using compose_compiler_config.conf, mark domain.model.* only—never mark
    global MutableList / List interfaces stable.

6. Security & Error Handling

  - Session Isolation: Every stateful repository must implement clearCache()
    (resetting in-memory StateFlows to empty) and be cleared on logout via
    AppContainer.clearCaches().
  - Backend Enforcement: Never treat hiding UI elements as authorization—enforce
    access control (e.g., RLS, API auth checks) on the server.
  - Error Handling & Secrets: Never swallow exceptions silently or display raw
    server errors to users. Keep tokens/credentials out of ordinary preferences
    and logs.

7. Anti-Spaghetti Rules (Prohibited)

1.  Business logic, API calls, or database/storage access inside Composables or
    AppNavHost.
2.  AndroidViewModel, Context, Application, or AppContainer inside ViewModels.
3.  Passing data.* DTOs or Room entities into domain/ or feature/.
4.  Monolithic AppViewModel, God classes, or dumping unrelated helpers into
    core/common/.
5.  Duplicated query/calculation logic across ViewModels (keep shared queries in
    domain/query/).
6.  Blocking disk/JSON/image work on the main thread, or using collectAsState().

8. Definition of Done

- [ ] Dependency flow strictly follows feature/* → domain/ ← data/.
- [ ] ViewModel is constructor-injected, Context-free, and exposes immutable
  StateFlow<*UiState>.
- [ ] Screen is stateless (*UiState + callbacks), handles loading/empty/error
  states, and uses collectAsStateWithLifecycle().
- [ ] Heavy work runs off the main thread (Dispatchers.IO /
  Dispatchers.Default).
- [ ] Important domain/ rules and ViewModel transitions have JVM unit tests.
- [ ] Project builds cleanly with zero unrelated changes.


