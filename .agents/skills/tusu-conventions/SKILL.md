---
name: tusu-conventions
description: Kotlin code style for Tusu - ktfmt kotlinlang style, file and type naming, KDoc and comment rules, stdlib-first types (kotlin.uuid, kotlin.time), null safety, coroutines, logging, context parameters, and localized strings in composeResources (vi + en). Use whenever writing or reviewing any Kotlin in this repo, naming a class or file, adding a user-facing string, or deciding whether to use a context parameter.
---

# Tusu conventions

## Formatting

**ktfmt, Kotlin official style** (`--kotlinlang-style`). Run `./gradlew ktfmtFormat` before committing; CI runs `ktfmtCheck`. Don't hand-align code ktfmt will rewrite.

## Files and names

- Group related classes, functions and companion types in the same file when they share context (e.g. `SaveState` + `AutoSaver` in `core/util/AutoSaver.kt`, `AppSettings` + its enums in `domain/model/AppSettings.kt`). Split into separate files when a file grows too long or covers distinct concerns.
- Enum entries use **PascalCase** (`ThemeMode.System`, `LabelSelection.Single`, `MediaType.Photo`), never `SCREAMING_SNAKE_CASE`.

| Kind | Pattern | Example |
|---|---|---|
| Screen entry | `XxxRoute` (gets VM) / `XxxScreen` (stateless) | `XxxRoute`, `XxxScreen` |
| ViewModel + MVI | `XxxViewModel`, `XxxUiState`, `XxxAction` (`sealed interface`) | `XxxViewModel`, `XxxAction` |
| Repository | `XxxRepository`, `XxxRepositoryImpl` | `EntryRepository`, `EntryRepositoryImpl` |
| Room | `XxxEntity`, `XxxDao`, `XxxMapper.kt` | `EntryEntity`, `EntryDao` |
| Use case | `XxxUseCase`, called via `operator fun invoke` | `XxxUseCase` |
| Error | `XxxError` sealed interface | `XxxError` |
| Platform impl | Named after the mechanism in `androidMain`/`jvmMain` | `AndroidBindings`, `JvmBindings` |

## Stdlib first

- `kotlin.uuid.Uuid` (never `java.util.UUID`), `kotlin.time.Instant`, `kotlin.time.Clock`, and `kotlin.time.Duration` (never kotlinx-datetime `Instant`/`Clock`, and never raw `Int`/`Long` for time intervals or retention periods). Use `kotlinx-datetime` only for `LocalDate`, `YearMonth`, `TimeZone`, `TimeZoneContext` and formatting.
- Inject `Clock` and `TimeZoneContext` via Metro (`core/di/AppBindings.kt`) rather than calling `Clock.System` in logic, so tests control time.

## Kotlin rules

- **No `!!`.** Handle nullability explicitly (`?: return`, `?.let`).
- Prefer `suspend` and `Flow` over callbacks; never block the main thread. DB/file work runs on Room's query dispatcher (`Dispatchers.IO`) or explicitly on `Dispatchers.IO`.
- **No side effects inside `MutableStateFlow.update {}`** — the lambda may run more than once. Compute, `update { it.copy(...) }`, then run side effects outside.
- `UiState` is an immutable `data class`; collections in it are read-only types.
- Errors: typed `kotlin-result` values, not exceptions — see `tusu-errors`.

## Context parameters

Use only for ambient values that many functions need and are not the function's subject:

- **Time and zone:** `context(clock: Clock)`, `context(timeZone: TimeZone)`.
- **Transaction scope:** `context(tx: TransactionScope)` (from `data/db/TransactionScope.kt`) for DAO/repository helpers that must run inside `database.transaction {}`.

Do **not** use context parameters for repositories, DAOs or services (constructor-inject with Metro), to hide a function's real inputs, or more than two per function.

## Strings and resources

- Every user-facing string goes in `app/shared/src/commonMain/composeResources/values/` **and** `values-vi/`. Split strings into multiple XML files by area (e.g. `strings_common.xml`, `strings_errors.xml`, `strings_<feature>.xml`) instead of one large `strings.xml`. Never hard-code UI text, including content descriptions.
- Keys are `snake_case` prefixed by area: `composer_…`, `label_…`, `action_retry`, `error_<area>_<case>`.
- Access via `Res.string.xxx` (`vn.id.tozydev.tusu.generated.resources.Res`).
- Vietnamese copy uses natural, short phrasing; the app's default voice is Vietnamese.

## Documentation and comments

- **KDoc only for public APIs whose name does not say enough.** One or two sentences; no restating the signature, no `@param`/`@return` for obvious values.
- Comments explain **why**, not what. Delete comments that merely narrate the next line.
- `// TODO(TZ-123): …` only — always with a Linear issue id.

## Logging

`kotlin-logging`: `private val logger = KotlinLogging.logger {}` at file top. Log failures at the boundary where they are mapped (`logger.error(e) { "Label write failed" }`). **Never log entry content** (body, text, labels, places) — ids and counts only. Logging is in addition to surfacing an error to the user, never instead of it.
