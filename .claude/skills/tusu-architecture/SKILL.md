---
name: tusu-architecture
description: Tusu's layers, package map and dependency rules - where new code goes, domain/data/ui boundaries, the database as single source of truth, repositories vs use cases, Metro DI bindings, Navigation 3 routes, and platform expect/actual policy. Use when adding a class or package, wiring layers together, choosing between a repository method and a use case, adding a platform capability, or when unsure where code belongs.
---

# Tusu architecture

Local-first, single-user journal. Kotlin Multiplatform + Compose Multiplatform; Android ships,
JVM desktop exists only for fast compile and tests (mock/no-op `actual`s). Offline-first: every
feature works without network. `core/` and `server/` are sync placeholders for v1.1 — don't put
MVP code there.

## One module, split by package

All app code lives in `app/shared`; `app/androidApp` holds only `MainActivity`, `TusuApplication`
and `AndroidAppGraph`. Never add a Gradle module for a feature. Full map:
[references/packages.md](references/packages.md).

```
ui/feature/*  ──▶  ui/component, ui/navigation, ui/message, ui/format, ui/theme
     │
     ▼
domain/repository (interfaces) ◀── data/repository (Impl) ──▶ data/db, data/media, data/backup
domain/usecase, domain/model, domain/error                      platform/ (interfaces)
                                                                 androidMain / jvmMain (actuals)
```

## Dependency rules (enforced by `verify.sh`)

- `domain` imports nothing from `data` or `ui`.
- `ui/feature/<a>` never imports `ui/feature/<b>`. Features reach each other only by pushing an
  `AppRoute` (`ui/navigation/AppRoute.kt`). Shared UI moves to `ui/component/`.
- No Android APIs in `commonMain`; platform code lives only in `platform/` (interfaces) and
  `ui/platform/` (composable `expect`s), with implementations in `androidMain`/`jvmMain`.

## Data flow

- **The database is the single source of truth.** Repositories expose Room `Flow`s; ViewModels
  `stateIn` them. Never keep an in-memory copy or update UI state optimistically after a write —
  the write lands in Room and the Flow re-emits.
- Writes are `suspend` functions returning `Outcome<T, XxxError>` (see `tusu-errors`).
- **No Save button.** Edits debounce ~500 ms through `util/AutoSaver` and flush immediately when
  the app goes to background.
- Long-running media work goes through `platform/MediaJobQueue` (WorkManager on Android,
  coroutines on JVM) and must resume from `media.status` (`PROCESSING`/`READY`/`FAILED`).

## Repository or use case?

- **Repository** (`domain/repository/XxxRepository` + `data/repository/XxxRepositoryImpl`): one
  aggregate's reads and writes. The Impl owns consistency — transactions, FTS reindex, soft delete.
- **ViewModels call repositories directly.**
- **Use case** (`domain/usecase/XxxUseCase`, `operator fun invoke`) only when the logic is called
  from two or more places, or spans several repositories in one operation. Existing:
  `AttachMediaUseCase`, `PurgeExpiredTrashUseCase`.

## DI with Metro

Everything is bound into `AppScope`; constructor injection only.

| What                  | Annotations                                                         |
|-----------------------|---------------------------------------------------------------------|
| Repository Impl       | `@ContributesBinding(AppScope::class) @SingleIn(AppScope::class) @Inject` |
| Platform actual       | `@ContributesBinding(AppScope::class) @Inject` (+ `@SingleIn` if stateful) |
| ViewModel             | `@ContributesIntoMap(AppScope::class) @ViewModelKey @Inject`, obtained with `metroViewModel<XxxViewModel>()` |
| Use case / helper     | `@Inject` on the class                                              |
| App-wide singleton    | `@SingleIn(AppScope::class) @Inject` (e.g. `AppMessages`)           |

Qualifiers live in `di/Qualifiers.kt` (`@AppDir`, `@MediaDir`, `@CacheDir`). Expose new
repositories and long-lived services as accessors on `di/AppGraph.kt`: Metro only validates
bindings reachable from a graph.

## Navigation

Navigation 3 with `lifecycle-viewmodel-navigation3`. Destinations are `@Serializable` members of
`sealed interface AppRoute : NavKey`; top-level tabs implement `AppRoute.TopLevel`. Each route
gets one `entry<AppRoute.Xxx> { XxxRoute(...) }` in `ui/navigation/AppNavigation.kt`, which passes
navigation lambdas (`onBack`, `onOpenTrash`…) into the route. Route arguments are ids and small
values, never whole models.

## Platform capabilities

Multiplatform library first (FileKit, Compass, Coil, Compose Media Player…). Only when none fits:

1. Interface in `platform/` (e.g. `TrashPurgeScheduler`), returning `Outcome` for expected failures.
2. Android implementation in `androidMain/.../platform/` named after the mechanism
   (`WorkManagerTrashPurgeScheduler`, `BiometricAppLock`), bound with `@ContributesBinding`.
3. JVM implementation in `jvmMain/.../platform/`: `NoOpXxx`, `FakeXxx` or a coroutine version —
   it must compile and let tests run, not be a real feature.
4. Use `expect`/`actual` only for things that cannot be an interface (top-level functions,
   composables in `ui/platform/`, the Room constructor).

## Tech stack (declare every dependency in `gradle/libs.versions.toml`)

Compose Multiplatform + Material 3 Expressive + MaterialKolor · Navigation 3 · Metro ·
Room 3 (`androidx.room3`) + `BundledSQLiteDriver` + FTS5 + `room3-paging` · DataStore Preferences ·
FileKit · Coil 3 · Compose Media Player · Compose Rich Editor + `richeditor-compose-json` (same
version) · Compass · Coroutines/Flow, kotlinx-serialization, kotlinx-datetime, kotlinx-io,
kotlin-logging · Kotest · ktfmt. Prefer the latest stable, well-maintained library.
