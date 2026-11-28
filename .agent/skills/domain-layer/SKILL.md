---
name: domain-layer
description: Standards and patterns for the `domain/` package (`domain/model`, `domain/repository`, and `domain/query`) in WarJenBarbershop. Trigger when defining or updating domain entities, enums, sealed roles, repository/service contracts, or shared pure-Kotlin business rules.
---

# `domain/` Layer (Pure Kotlin Contracts & Models)

Package root: `com.business.haircut.warjenbarbershop.domain`

## 1. Strict Purity Rule
- `domain/` must be **100% pure Kotlin**.
- **Zero** `android.*`, `androidx.*`, Compose (`@Immutable`, `@Stable`), Room, or networking SDK imports.
- Only standard Kotlin, `java.*` (where pure JVM), and `kotlinx.coroutines.flow.StateFlow` are permitted.
- Everything in `domain/` must be unit-testable on the JVM.

## 2. `domain/model/BarbershopModels.kt`
- **Immutable `data class`es** with `val` properties and sensible defaults where appropriate:
  - `StaffUser`, `Appointment`, `ClientProfile`, `LedgerTransaction`, `ShopService`, `LiveQueueState`, `LiveChairState`, `UserDirectoryEntry`, `GalleryCutItem`.
- **Enums for finite states:**
  - `StaffRole` (`ADMIN`, `MASTER`, `APPRENTICE`)
  - `AppointmentStatus` (`CONFIRMED`, `IN_CHAIR`, `PAID`, `NO_SHOW`, `CANCELLED`)
  - `PaymentMethod` (`CASH`, `GPAY`, `CARD`)
  - `UserRole(val dbValue: String)` (`ADMIN`, `CO_ADMIN`, `BARBER`, `CUSTOMER`) with `companion object { fun fromDb(value: String): UserRole }` for safe DB string mapping.
- **Sealed hierarchy for app routing:**
  - `sealed interface AppRole` (`Admin`, `data class Barber(val chairNumber: Int = 1)`, `Customer`).

## 3. `domain/repository/BarbershopRepositories.kt`
- Define clean interfaces consumed by `feature/` ViewModels and implemented in `data/`:
  - `AuthRepository`, `AgendaRepository`, `ClientRepository`, `FinanceRepository`, `ShopRepository`, `EmailEngineService`, `AdminSettingsRepository`, `UserRoleRepository`, `GalleryRepository`, `SettingsRepository`.
- **Conventions:**
  - Expose read streams as `val ...: StateFlow<...>`.
  - Use `suspend fun` for async I/O operations; return `Result<T>` for operations whose failure the UI must display (e.g., `signIn`, `dispatchPayout`, `updateUserRole`, `addCutWithBytes`, `deleteAccountAndData`).
  - Include `fun clearCache()` on stateful repositories so `AppContainer.clearCaches()` can wipe session data on logout.

## 4. `domain/query/`
- Place reusable calculations, filtering, sorting, or validation rules shared across multiple ViewModels in `domain/query/` instead of duplicating logic in `feature/` ViewModels.
- Only create `domain/query/` files when actually needed by an active task (no speculative boilerplate).
