---
name: tusu-architecture
description: Tusu's layers, package map and dependency rules - where new code goes, core/domain/data/ui boundaries, the database as single source of truth, repositories vs use cases, Metro DI bindings, Navigation 3 routes, and platform expect/actual policy. Use when adding a class or package, wiring layers together, choosing between a repository method and a use case, adding a platform capability, or when unsure where code belongs.
---

# Tusu architecture

Local-first, single-user journal built with Kotlin Multiplatform + Compose Multiplatform.
Android ships first; JVM desktop exists with mock/no-op `actual`s for fast compile and tests. Offline-first: every feature works without network.

## One module, split by package

All app code lives in `app/shared`; `app/androidApp` holds only `MainActivity`, `TusuApplication` and `AndroidAppGraph`. Never add a Gradle module for a feature. Full map: [references/packages.md](references/packages.md).

```
ui/<feature>  ──▶  ui/navigation, core/designsystem, core/util
     │
     ▼
domain/repository (interfaces) ◀── data/repository (Impl) ──▶ data/db, data/storage
domain/model, domain/error, domain/usecase                    core/<capability> (interfaces)
                                                              androidMain / jvmMain (mirror same package)
```

## Dependency rules (enforced by `verify.sh`)

- `domain` imports nothing from `data` or `ui`.
- Feature packages directly under `ui/` (`ui/<feature>/`) never import each other; they only import `ui/navigation/` (to push an `AppRoute`) and shared UI in `core/designsystem/`.
- No Android APIs in `commonMain`; platform implementations live in `androidMain`/`jvmMain` mirroring the exact package of the capability they implement.

## Data flow

- **The database is the single source of truth.** Repositories expose Room `Flow`s; ViewModels `stateIn` them. Never keep an in-memory copy or update UI state optimistically after a write — the write lands in Room and the `Flow` re-emits.
- Writes are `suspend` functions returning `kotlin-result` `Result<V, XxxError>` (see `tusu-errors`).
- **No Save button.** Edits debounce ~500 ms through `core/util/AutoSaver` and flush immediately when the app leaves the foreground.

## Repository or use case?

- **Repository** (`domain/repository/XxxRepository` + `data/repository/XxxRepositoryImpl`): one aggregate's reads and writes. The Impl owns consistency — transactions, derived indices, soft delete.
- **ViewModels call repositories directly.**
- **Use case** (`domain/usecase/XxxUseCase`, `operator fun invoke`) only when logic is called from two or more places, or spans several repositories in one operation.

## DI with Metro

Everything is bound into `AppScope`; constructor injection only.

| What | Annotations |
|---|---|
| Repository / storage Impl | `@ContributesBinding(AppScope::class) @SingleIn(AppScope::class) @Inject` |
| Platform actual | `@ContributesBinding(AppScope::class) @Inject` (+ `@SingleIn` if stateful) |
| Binding container | `@BindingContainer @ContributesTo(AppScope::class)` (`core/di/`) |
| ViewModel | `@ContributesIntoMap(AppScope::class) @ViewModelKey @Inject`, obtained via `metroViewModel<XxxViewModel>()` |
| ViewModel with a route argument | `@AssistedInject` class + nested `@AssistedFactory @ManualViewModelAssistedFactoryKey @ContributesIntoMap` factory, obtained via `assistedMetroViewModel<Xxx, Xxx.Factory> { create(id) }` |
| Use case / helper | `@Inject` on the class |
| App-wide singleton | `@SingleIn(AppScope::class) @Inject` |

- Graphs: `AppGraph` (extends `ViewModelGraph`) at package root, plus `BaseAndroidAppGraph` / `AndroidAppGraph` and `JvmAppGraph`.
- Binding containers and qualifiers live in `core/di/` (`AppBindings`, `DataBindings`, `AndroidBindings`, `JvmBindings`, `Qualifiers` with `@AppDir`, `@MediaDir`, `@CacheDir`).
- Expose new repositories and long-lived services as accessors on `AppGraph.kt`: Metro only validates bindings reachable from a graph.

## Navigation

Navigation 3 with `lifecycle-viewmodel-navigation3`. Destinations are `@Serializable` members of a sealed `AppRoute : NavKey` hierarchy in `ui/navigation/`. Wire each route by passing navigation callbacks (`onBack`, `onOpenXxx`…) into `XxxRoute`. Route arguments are ids and small values, never whole models. `AppNavigation` replaces the default 700 ms screen fade with a 150 ms one, so screens do not feel slow to open.

## Platform capabilities

Prefer a multiplatform library first (FileKit, Coil 3, Compose Media Player…). Only when none fits:

1. Define an interface in its owning capability package — `core/<capability>/` for cross-cutting capabilities (or `data/` when strictly data-layer, e.g. `data/db/DatabaseBuilder.kt`), returning `Result` for expected failures.
2. Bind the Android implementation in `androidMain` in the **same package** (named after the mechanism) with `@ContributesBinding(AppScope::class)`.
3. Provide a lightweight JVM implementation (`NoOpXxx` / coroutine stub) in `jvmMain` in the same package so desktop compilation and tests succeed.
4. Use `expect`/`actual` only for things that cannot be an interface (top-level functions, composables in `core/designsystem/`, Room's `TusuDatabaseConstructor`).
