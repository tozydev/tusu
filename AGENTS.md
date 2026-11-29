# Tusu — Agent Instructions

Tusu is a local-first multimedia journal app built with Kotlin Multiplatform and Compose
Multiplatform. This file holds the hard rules; the details, patterns and checklists live in the
skills under `.claude/skills/`. Read the matching skill before working in its area.

## Skills

| Skill                | Read it when you…                                                         |
|----------------------|---------------------------------------------------------------------------|
| `tusu-workflow`      | start or finish an issue, commit, defer work, release (`scripts/verify.sh`) |
| `tusu-architecture`  | add a class or package, wire layers, DI, navigation, platform code         |
| `tusu-conventions`   | write any Kotlin: naming, style, strings, KDoc, logging, context parameters |
| `tusu-domain`        | touch journal behaviour or map a Vietnamese requirement to code            |
| `tusu-data`          | change tables, queries, FTS, settings storage, backup; any schema change   |
| `tusu-errors`        | write code that can fail, catch exceptions, show errors                     |
| `tusu-ui`            | build screens, ViewModels, components, previews                             |
| `tusu-testing`       | write tests (TDD), fixtures, fakes                                          |
| `tusu-skill-maintenance` | change code the instructions describe, add a rule, or audit the skills  |

**Keep the instructions true.** A change that renames, moves or replaces something these
instructions mention, or adds a convention, updates the owning skill (and the one-line rule here)
in the same piece of work. New project-wide rules from the user go here and in their skill, not
only in memory. Run `bash .claude/skills/tusu-skill-maintenance/scripts/check-skills.sh` after
editing any of them.

## Targets

| Target            | Status                                                                       |
|-------------------|------------------------------------------------------------------------------|
| Android           | Primary target; all features ship here first                                 |
| JVM (desktop)     | Set up with mock/no-op `actual`s for fast compile and tests; not shipped yet |
| iOS, macOS, Linux | Later phases                                                                 |

## Constraints

- **Offline-first**, single user, no backend in the MVP. `core/` and `server/` are v1.1 sync
  placeholders.
- **One app module.** All app code lives in `app/shared`; `app/androidApp` is the entry point only.
  Split by package, not by Gradle module.
- **No Android APIs in `commonMain`.** Platform code lives only in `platform/` and `ui/platform/`.
- **Multiplatform libraries first**; `expect`/`actual` only when no suitable library exists.
- **Kotlin stdlib first:** `kotlin.uuid.Uuid`, `kotlin.time.Instant`, `kotlin.time.Clock`; never
  `java.util.UUID` or the kotlinx-datetime `Instant`/`Clock`.
- Latest stable, well-maintained libraries; every dependency in `gradle/libs.versions.toml`.

## Workflow

- **Linear** (team `tozydev`, prefix `TOZY`) holds planning, backlog and progress; never keep
  progress files or project docs in the repo.
- Work from a TOZY issue follows the issue lifecycle in `tusu-workflow` (read the issue, parent,
  sub-issues and comments; "Xong khi" is the definition of done). A direct request in chat needs
  no issue.
- **Commit straight to `main`**; no branches. Conventional Commits in English, scoped by feature,
  ending with the issue id when there is one: `feat(composer): auto-save after 500 ms (TOZY-123)`.
- `// TODO(TOZY-123): …` only; no bare `TODO`.
- Deferred work → issue labelled `Hoãn` with a comment; design deviations → `Lệch design`; new bugs
  and ideas → Backlog right away.
- Hide unfinished features in the UI; never ship a control that does nothing.
- Run `bash .claude/skills/tusu-workflow/scripts/verify.sh` before committing.
- **Versions** are CalVer `YYYY.M.MICRO[-preview]` in `gradle.properties`, bumped only by the
  release workflow; MICRO ≤ 99.

## Architecture rules

- **The database is the single source of truth.** UI observes Room through `Flow`; no in-memory
  copies, no optimistic UI updates after a write.
- Repository interface in `domain/repository`, `XxxRepositoryImpl` in `data/repository` bound with
  `@ContributesBinding`; implementations own consistency (transactions, FTS).
- ViewModels call repositories directly; a use case only for logic used in two or more places or
  spanning several repositories.
- `ui/feature/*` packages never import each other; navigate through `AppRoute`.
  `domain` never imports `data` or `ui`.
- **No Save button.** Debounce writes ~500 ms; flush when the app goes to background.
- Long-running media work goes through `MediaJobQueue` and resumes from `media.status`.
- No side effects inside `MutableStateFlow.update {}`.

## Errors

- Expected failures are values: `Outcome<T, E>` with a sealed `XxxError` per area in
  `domain/error/`. Exceptions only signal bugs.
- Catch third-party exceptions at the `data/`/`platform/` boundary and map them immediately.
  Never swallow `CancellationException`; no bare `runCatching` around suspend code.
- **Every error reaches the user** with localized text and, where possible, a retry. No empty
  `catch`, no log-and-continue. Background failures are persisted and shown with retry.

## Data

- Tables plural snake_case, entities singular (`EntryEntity`); `Uuid` keys generated on device;
  `Instant` timestamps; every table has `updated_at` and `deleted_at` (soft delete, 30-day trash).
- `entries.body` is Compose Rich Editor JSON kept as-is; `text_plain`/`text_search` derived on
  save (diacritics folded, `đ` → `d`).
- **Every schema change ships with a migration and a migration test**; schemas exported to
  `app/shared/schemas`. Follow the checklist in `tusu-data`.

## Code

- ktfmt, Kotlin official style (`--kotlinlang-style`); one public top-level class per file.
- No `!!`. Prefer `suspend`/`Flow`; never block the main thread.
- All user-facing strings in `composeResources`, Vietnamese and English.
- kotlin-logging; never log entry content.
- KDoc only where the name is not enough; comments explain why, not what.
- Screens split into `XxxRoute` (ViewModel) and stateless `XxxScreen`; `@Preview` for every
  component and screen.
- Context parameters for clock/zone, `Raise<E>` and `TransactionScope` only; at most two.

## Testing

TDD for business logic, Kotest. Repositories against an in-memory Room database with
`BundledSQLiteDriver`. Cover repositories, filters/queries, text processing, auto-save timing,
migrations and the ZIP export → import round trip. Skip UI components and trivial code.

## Gradle

`./gradlew -q --console=plain <task>`: `:app:shared:compileKotlinJvm`, `:app:shared:allTests`,
`:app:androidApp:assembleDebug`, `ktfmtFormat` / `ktfmtCheck`.
