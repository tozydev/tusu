---
name: tusu-conventions
description: Kotlin code style for Tusu - ktfmt kotlinlang style, file and type naming, KDoc and comment rules, stdlib-first types (kotlin.uuid, kotlin.time), null safety, coroutines, logging, context parameters, and localized strings in composeResources (vi + en). Use whenever writing or reviewing any Kotlin in this repo, naming a class or file, adding a user-facing string, or deciding whether to use a context parameter.
---

# Tusu conventions

## Formatting

**ktfmt, Kotlin official style** (`--kotlinlang-style`). Run `./gradlew ktfmtFormat` before
committing; CI runs `ktfmtCheck`. Don't hand-align code ktfmt will rewrite.

## Files and names

- One public top-level class per file; the file name matches the class. Small private helpers,
  extension functions and the class's own sealed children may share its file.
- Naming:

| Kind              | Pattern                               | Example                          |
|-------------------|---------------------------------------|----------------------------------|
| Screen entry      | `XxxRoute` (gets VM) / `XxxScreen` (stateless) | `TrashRoute`, `TrashScreen` |
| ViewModel + state | `XxxViewModel`, `XxxUiState`          | `LabelsViewModel`                |
| Repository        | `XxxRepository`, `XxxRepositoryImpl`  | `EntryRepositoryImpl`            |
| Room              | `XxxEntity`, `XxxDao`, `XxxMapper.kt` | `EntryEntity`                    |
| Use case          | `XxxUseCase`, called via `operator fun invoke` | `AttachMediaUseCase`    |
| Error             | `XxxError` sealed interface           | `MediaError`                     |
| Platform impl     | named after the mechanism             | `WorkManagerMediaJobQueue`, `NoOpAppLock` |
| Test double       | `FakeXxx`                             | `FakeEntryRepository`            |

## Stdlib first

- `kotlin.uuid.Uuid` (never `java.util.UUID`), `kotlin.time.Instant` and `kotlin.time.Clock`
  (never the kotlinx-datetime ones). kotlinx-datetime only for `LocalDate`, `YearMonth`,
  `TimeZone` and formatting.
- Inject `Clock` rather than calling `Clock.System` in logic, so tests control time.

## Kotlin rules

- **No `!!`.** Handle nullability explicitly (`?: return`, `ensureNotNull`, `?.let`).
- Prefer `suspend` and `Flow` over callbacks; never block the main thread. File and DB work runs
  on the dispatcher the library provides (Room) or `Dispatchers.IO` behind `platform/`.
- **No side effects inside `MutableStateFlow.update {}`** — the lambda may run more than once.
  Compute, then `update { it.copy(...) }`, then do the effect outside.
- `UiState` is an immutable `data class`; collections in it are read-only types.
- Errors: typed values, not exceptions — see `tusu-errors`.

## Context parameters (stable since Kotlin 2.4)

Use for ambient values many functions need but that are not the function's subject:

- **Time and zone:** `context(clock: Clock)`, `context(timeZone: TimeZone)` — e.g.
  `context(clock) { entry.trashDaysLeft() }`.
- **Typed-error scope:** `context(raise: Raise<E>)` from `domain/error/Raise.kt`.
- **Transaction scope:** `context(tx: TransactionScope)` for DAO/repository helpers that must run
  inside `database.transaction {}` (e.g. `reindexEntry`).

Do **not** use them for repositories, DAOs or services (inject through constructors with Metro),
to hide a function's real inputs, or more than two per function. Avoid explicit context arguments
and callable references to context functions (still experimental).

## Strings and resources

- Every user-facing string goes in `app/shared/src/commonMain/composeResources/values/strings.xml`
  **and** `values-vi/strings.xml`. Never hard-code UI text, including content descriptions.
- Keys are snake_case prefixed by area: `trash_restored`, `composer_…`, `label_…`, `action_retry`,
  `error_<area>_<case>` (e.g. `error_label_duplicate_name`).
- Access as `Res.string.xxx` (`vn.id.tozydev.tusu.generated.resources.Res`); in ViewModels carry
  them as `UiText.of(Res.string.xxx)` so text resolves in the UI's locale.
- Vietnamese copy uses natural, short phrasing; the app's default voice is Vietnamese.

## Documentation and comments

- **KDoc only for public APIs whose name does not say enough.** One or two sentences; no restating
  the signature, no `@param`/`@return` for obvious values.
- Comments explain **why**, not what. A comment that narrates the next line gets deleted.
- `// TODO(TOZY-123): …` only — always with an issue id.

## Logging

kotlin-logging: `private val logger = KotlinLogging.logger {}` at file top. Log failures at the
boundary where they are mapped (`logger.error(e) { "Label write failed" }`). **Never log entry
content** (body, text, labels, places) — ids and counts only. Logging is in addition to surfacing
an error to the user, never instead of it.
