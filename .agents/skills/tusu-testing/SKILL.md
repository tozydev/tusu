---
name: tusu-testing
description: Minimal, high-value testing strategy for Tusu - Kotest FunSpec on JUnit 6, no mocks, no UI tests, no coverage targets, testing only non-trivial pure logic (commonTest) and real in-memory Room persistence, migrations and backup round trips (jvmTest). Use when deciding whether a change needs a test or writing/running Kotest specs.
---

# Tusu testing

**Minimize tests.** No test pyramid, no mocks, no UI tests, no coverage targets. Only write a test when it protects non-trivial logic or data integrity that the compiler and `@Preview`s cannot catch.

## What to test (and where)

| Worth testing | Source set | Examples |
|---|---|---|
| Non-trivial pure logic | `commonTest` | Diacritic folding, hashtag/text parsing, `core/util/AutoSaver` timing |
| Critical persistence & data integrity | `jvmTest` | Complex Room queries/filters, FTS search, schema migrations, ZIP backup export → import round trip (including legacy pre-v1 import) |

## Do NOT test

- UI screens, composables, dialogs or sheets (covered by `@Preview`s in `tusu-ui`)
- ViewModels with mock/fake repositories
- Simple data classes, enums, trivial mappers or pass-through CRUD
- Generated Room or Metro DI code

## Style: Kotest `FunSpec`

```kotlin
class DiacriticFoldingTest : FunSpec() {
    init {
        test("folds Vietnamese diacritics including đ to d") {
            foldDiacritics("Đà Lạt") shouldBe "da lat"
        }
    }
}
```

- Test names are concise English sentences describing behaviour.
- Use `kotest-assertions` (`shouldBe`, `shouldContainExactly`, `shouldBeEmpty`) and assert `kotlin-result` outcomes directly (`Ok(...)`, `Err(...)`).
- Include Vietnamese text with diacritics (`Đà Lạt`, `Bài học`) for any text or search test — ASCII hides folding bugs.
- Always close resources (in-memory DB, temp directories) in `finally`.

## Real database tests (`jvmTest`)

Build a fresh in-memory `TusuDatabase` with `Room.inMemoryDatabaseBuilder<TusuDatabase>(factory = TusuDatabaseConstructor::initialize)` and `BundledSQLiteDriver`. Test the real DAO/repository directly — never mock Room or repositories. For migrations and backup round trips, see `tusu-data` (`references/schema-change.md`, `references/backup.md`).

## Time and virtual timing

- Inject a fixed `Clock` and `TimeZone.of("Asia/Ho_Chi_Minh")` for date-sensitive logic; never depend on the system clock or zone.
- For `core/util/AutoSaver` debounce/flush/retry behaviour, use `StandardTestDispatcher` + `runTest` virtual time (`advanceTimeBy`) — never real-time `delay`.

## Running

```bash
./gradlew -q --console=plain :app:shared:allTests
./gradlew -q --console=plain :app:shared:jvmTest --tests '<fqcn>'
```
