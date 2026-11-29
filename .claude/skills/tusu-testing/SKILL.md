---
name: tusu-testing
description: How Tusu is tested - TDD order, Kotest FunSpec style, commonTest vs jvmTest, in-memory Room with BundledSQLiteDriver (withTestDatabase), TestClock and fixed time zones, fakes for repositories and platform services, ViewModel tests with UnconfinedTestDispatcher, auto-save timing with virtual time, migration and backup round-trip tests, and what not to test. Use when writing or fixing any test, starting business logic (tests come first), or deciding where a test lives.
---

# Tusu testing

**TDD:** write the failing test before implementing business logic (repositories, queries and
filters, text processing, use cases, ViewModel decisions, auto-save timing). Run it red, then make
it green.

## Where tests live

| Test touches…                                | Source set | Package mirrors                     |
|----------------------------------------------|------------|-------------------------------------|
| Room (repositories, DAOs, backup, migrations) | `jvmTest`  | `data/repository`, `data/db`, …     |
| Pure logic, ViewModels with fakes, text       | `commonTest` | same package as the code under test |

`commonTest` mirrors `commonMain` packages; sample data and fakes live there too. Room tests run
on JVM because the in-memory database needs the bundled driver there.

## Style: Kotest `FunSpec`

```kotlin
class LabelRepositoryImplTest :
    FunSpec({
        test("creating a group with a taken name fails with DuplicateName") {
            withFixture {
                group("Cảm xúc")
                repo.createGroup("cảm xúc", COLOR, LabelSelection.MULTI) shouldBe
                    Outcome.Failure(LabelError.DuplicateName)
            }
        }
    })
```

- Test names are sentences describing behaviour, in English.
- Assertions: `shouldBe`, `shouldContainExactly`, `shouldBeEmpty`… from kotest-assertions.
- A private `Fixture` class + `withFixture { }` builds the subject and always closes resources in
  `finally`. Small private helpers (`Fixture.group(name)`, `Outcome.value()`) keep tests short.
- Use Vietnamese sample text with diacritics (`Đà Lạt`, `Bài học`) — folding bugs hide behind ASCII.

## Time

- Inject a clock: `TestClock(start)` (`jvmTest/.../data/repository/TestClock.kt`) or a local
  `StepClock` you advance (`clock.now += 5.minutes`). Start from a fixed
  `Instant.parse("2026-11-14T01:00:00Z")`.
- Use a fixed `TimeZone.of("Asia/Ho_Chi_Minh")`, never the system zone, for anything date-based.

## Database tests

```kotlin
withTestDatabase { db -> /* fresh in-memory TusuDatabase on BundledSQLiteDriver */ }
```

`createTestDatabase()` / `withTestDatabase` are in `jvmTest/.../data/db/TestDatabase.kt`. Test the
**real** `XxxRepositoryImpl` against it: writes, the `Flow` re-emitting, soft delete, FTS search
with folded queries, failures as `Outcome.Failure`. Read flows with `flow.first()` (wrap in
`withTimeout` when waiting for an emission).

Migration and backup round-trip tests: see `tusu-data` (`references/schema-change.md`,
`references/backup.md`).

## ViewModel tests

```kotlin
Dispatchers.setMain(UnconfinedTestDispatcher())
try { /* build VM with fakes, call events, assert viewModel.uiState.value */ }
finally { scope.cancel(); Dispatchers.resetMain() }
```

- Use fakes, not mocks: `FakeEntryRepository`, `FakeLabelRepository`, `FakeMediaRepository`,
  `FakeSettingsRepository`, `FakeMediaFileStore`, `FakeMediaJobQueue`, `FakeAudioRecorder`,
  `FakeLocationProvider` (in `commonTest/.../ui/feature/composer/`), `FakeAppLock`
  (`.../feature/lock/`). Reuse them; add a fake next to its first user, and move it to a shared
  place when a second feature needs it.
- A fake records calls in plain lists (`saves`, `trashed`, `restored`) for assertions, exposes
  state through `Flow`s like the real repository, and has switches to fail
  (`failNextSave = true`) so error paths are testable.
- Assert errors reach the user: the posted `UiMessage` or the error in `UiState`.

## Auto-save timing

Use `StandardTestDispatcher`/`runTest` virtual time for `AutoSaver` (`util/AutoSaverTest.kt`):
`advanceTimeBy(499.milliseconds)` → nothing saved; `advanceTimeBy(1.milliseconds)` → one save; a
flush saves immediately. Never `delay` in real time in tests.

## Don't test

UI components and composables (they have `@Preview`s), simple models, trivial getters/setters,
generated Room code.

## Running

```bash
./gradlew -q --console=plain :app:shared:allTests
./gradlew -q --console=plain :app:shared:jvmTest --tests 'vn.id.tozydev.tusu.data.repository.EntryRepositoryImplTest'
```

For Kotest API details, the generic `kotest-skills:kotest` skill applies.
