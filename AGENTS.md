# Tusu — Agent Instructions

Tusu is a local-first, single-user multimedia journal app built with Compose Multiplatform.
Android is the primary target; JVM desktop exists with mock/no-op `actual`s for fast compile and tests (iOS, macOS, Linux later).

This file holds the stack, commands, layout and hard rules; patterns, examples and checklists live in `.agents/skills/`. Read the matching skill before working in its area.

## Technology stack

- **Kotlin Multiplatform & Compose Multiplatform** (Material 3 Expressive, MaterialKolor, Navigation 3, Paging 3). Versions live in `gradle/libs.versions.toml`; all app code lives in `app/shared`, with `app/androidApp` as the entry point only.
- **DI & core libs:** Metro (`metrox-viewmodel-compose`, `metrox-android`), `kotlin-result` (`Result<V, E>`), `kotlinx-coroutines`, `kotlinx-datetime`, `kotlinx-io`, `kotlinx-serialization`, `kotlin-logging`.
- **Data & storage:** Room 3 (`androidx.room3`, `BundledSQLiteDriver`, `room3-paging`), DataStore Preferences.
- **Media & editor:** FileKit, Coil 3, Compose Media Player, Compose Rich Editor (`richeditor-compose` + `richeditor-compose-json`).
- **Tests & formatting:** Kotest (`FunSpec`, JUnit 6 runner), `room3-testing`, `paging-testing`, `kotlinx-coroutines-test`; ktfmt (`--kotlinlang-style`).

## Commands

| Command | Purpose |
|---|---|
| `./gradlew -q --console=plain :app:shared:compileKotlinJvm` | Fast compile of shared code |
| `./gradlew -q --console=plain :app:shared:allTests` | Run all shared tests (`commonTest`, `jvmTest`, host test) |
| `./gradlew -q --console=plain :app:shared:jvmTest --tests '<fqcn>'` | Run a single JVM test class |
| `./gradlew -q --console=plain :app:androidApp:assembleDebug` | Build the Android debug APK |
| `./gradlew -q --console=plain ktfmtFormat` / `ktfmtCheck` | Format / check Kotlin formatting |
| `bash .agents/skills/tusu-workflow/scripts/verify.sh [--static \| --android]` | Pre-commit static checks, format, compile and tests |
| `bash .agents/skills/tusu-skill-maintenance/scripts/check-skills.sh` | Audit `AGENTS.md` and `.agents/skills/` against the repo |

## IDE tools (Android Studio MCP)

When the `studio` or `jetbrains_air_ide` MCP server is connected (Android Studio open on this project), prefer it over guessing library APIs, web searches and plain text tools. It sees the resolved project model, including dependency source jars, across `app/androidApp` and every KMP target of `app/shared`.

- **Library sources and APIs:** `search_symbol` with `include_external: true` finds a class or function in dependencies (Compose, Material 3, Room 3, Metro, Navigation 3, `kotlin-result`, FileKit…) and returns its file inside `-sources.jar` per target. Open it with `read_file` (which reads jar entries and decompiles class files); `get_symbol_info` returns signature and KDoc. Read the real source of the version in `gradle/libs.versions.toml` before coding against an API that may have changed.
- **Dependencies:** `get_project_dependencies` lists resolved libraries and versions; `get_project_modules` lists modules.
- **Navigation and impact:** `search_symbol` for project symbols, `analyze_calls` (incoming/outgoing call hierarchy, including libraries) instead of text search, and `search_structural` for code-shape queries.
- **Checking edits:** `lint_files` / `get_file_problems` after editing for fast compile errors and inspections (still run Gradle compile/tests before finishing); `apply_quick_fix` for offered fixes.
- **Refactoring:** `rename_refactoring` (preview first) instead of search-and-replace; `optimize_imports` and `reformat_file` on touched files (`./gradlew ktfmtFormat` remains the formatting source of truth).

If the server is not connected, fall back to normal tools; dependency source jars live in the Gradle cache (`~/.gradle/caches/modules-2/files-2.1`).

## Layout

```
app/androidApp/                   Android entry point only (MainActivity, TusuApplication, AndroidAppGraph)
app/shared/schemas/               Exported Room 3 schemas (one JSON per version)
app/shared/src/
  commonMain/kotlin/vn/id/tozydev/tusu/
    App.kt, AppGraph.kt           Root composable and Metro graph
    core/                         Shared infra by capability: di/, designsystem/, util/, and platform bridges
    domain/                       model/, repository/ interfaces, error/, usecase/
    data/                         db/ (TusuDatabase, migration/, entry/, label/, media/), repository/, storage/
    ui/                           navigation/ (AppRoute) and feature packages at top level (timeline/, composer/…)
  androidMain/ | jvmMain/         Platform bindings, Room builders and actuals
  commonTest/ | jvmTest/          Minimal Kotest specs (non-trivial pure logic in commonTest; real Room tests in jvmTest)
```

## Architecture rules

- **Offline-first & one module:** No backend in MVP; split by package inside `app/shared`, never by Gradle module. Multiplatform libraries first (`expect`/`actual` only when none fits); declare every dependency in `gradle/libs.versions.toml`.
- **Database as single source of truth:** UI observes Room via `Flow`; no in-memory copies or optimistic UI updates. Repositories (`domain/repository` + `data/repository` with `@ContributesBinding`) own consistency (transactions, derived indices). ViewModels call repositories directly; add a use case only when logic is shared or spans repositories.
- **Layer boundaries:** `domain` never imports `data` or `ui`; feature packages under `ui/` (everything except `ui/navigation/`) never import each other (navigate via `AppRoute`).
- **Data & migrations:** Tables plural snake_case, entities singular (`EntryEntity`); SQL is written in lowercase. `Uuid` keys, `Instant` timestamps, `updated_at` and `deleted_at` (soft delete, 30-day trash) on every table. Keep `entries.body` (Rich Editor JSON) untouched; derive plain/search text (`đ` → `d`). Every schema change ships with a migration, exported schema (`app/shared/schemas`) and migration test.

## Code rules

- **Stdlib first:** `kotlin.uuid.Uuid`, `kotlin.time.Instant`, `kotlin.time.Clock` — never `java.util.UUID` or kotlinx-datetime `Instant`/`Clock`.
- **Errors:** Expected failures return `kotlin-result` `Result<V, E>` with a sealed `XxxError` per area (`domain/error/`); exceptions signal bugs only. Catch third-party exceptions at `data/`/`core/` boundaries and map immediately — never swallow `CancellationException`, no bare `kotlin.runCatching` around suspend code, no empty `catch`. Surface every error to the user with localized text and retry where sensible.
- **Style & UI:** ktfmt (`--kotlinlang-style`), PascalCase enum entries (`LabelSelection.Single`), group related types/functions in one file when they share context and split when a file grows too long, no `!!`, never block the main thread. User-facing strings in `composeResources` (`values/` + `values-vi/`), split into multiple XML files by area. `kotlin-logging`; never log entry content. KDoc only when the name isn't enough; comments explain why. Use MVVM/MVI (`XxxUiState` + sealed `XxxAction` via `onAction`), split screens into `XxxRoute` + stateless `XxxScreen`, break up large composables, add `@Preview` for every screen and component (split dialogs/modals into container + previewable content), and hide unfinished features.
- **Context parameters:** Use for `Clock`/`TimeZone` and `TransactionScope` only; at most two per function.
- **Testing:** Minimize tests — no mocks, no UI tests, no trivial/boilerplate tests, no coverage target. Write Kotest (`FunSpec`) tests only for high-value logic: non-trivial pure logic (text processing, auto-save timing) and real in-memory Room (`BundledSQLiteDriver`) for critical persistence, migrations and backup round trips.
- **Workflow & Linear:** Tasks come from Linear (`TZ-n`); project documentation lives directly in `AGENTS.md` and `.agents/skills/`. Follow `tusu-workflow` for `TZ` issues (`// TODO(TZ-n): …`, no bare `TODO`). Commit small changes straight to `main` and create a branch for large changes; use English Conventional Commits (`feat(composer): … (TZ-123)`) and run `verify.sh` before committing. CalVer `YYYY.M.MICRO[-preview]` in `gradle.properties` is bumped only by the release workflow (MICRO ≤ 99).

## Skills (`.agents/skills/`)

| Skill | Load when |
|---|---|
| `tusu-workflow` | Starting/finishing a `TZ` issue, committing, deferring work, releasing |
| `tusu-architecture` | Adding a class or package, wiring layers, DI, navigation, platform code |
| `tusu-conventions` | Writing Kotlin: naming, style, strings, KDoc, logging, context parameters |
| `tusu-domain` | Working on journal behaviour or mapping Vietnamese requirements to code |
| `tusu-data` | Changing tables, queries, search index, settings, backup, or any schema change |
| `tusu-errors` | Writing fallible code, catching exceptions, surfacing errors to the user |
| `tusu-ui` | Building screens, ViewModels, components, previews |
| `tusu-testing` | Writing minimal, high-value tests (pure logic, real Room, migrations, backup) |
| `tusu-skill-maintenance` | Updating instructions after code changes, adding rules, or auditing skills |

## Keeping these instructions true

When a change renames, moves or replaces anything this file or a skill mentions, or adds a convention, update the owning skill (and the one-line rule here) in the same piece of work. New project-wide rules from the user go here and in their skill, not only in memory. Run `bash .agents/skills/tusu-skill-maintenance/scripts/check-skills.sh` after editing.
