---
name: tusu-errors
description: Typed error handling in Tusu end to end - kotlin-result (Result<V, E>, Ok, Err, toResultOr, andThen, binding/coroutineBinding, zip/zipOrAccumulate, runSuspendCatching, Flow/Iterable extensions), sealed XxxError per area, catching exceptions at data/core boundaries, CancellationException rules, and surfacing every error to the user with localized text and retry. Use when writing any function that can fail, catching an exception, adding an error case, or showing a failure in a ViewModel.
---

# Tusu error handling

**Typed errors, not exceptions.** Expected failures (I/O, permissions, missing data, invalid input) are returned as `com.github.michaelbull.result.Result<V, E>` values (never `kotlin.Result`). Exceptions only signal programmer bugs (`require`, `check`, `error`).

## The types (`kotlin-result` + `domain/error/`)

- **`Result<V, E>`** (inline value class, zero allocation on happy path): `Ok(value)` / `Err(error)`.
- **Creating & converting:** `Ok(...)`, `Err(...)`, and `nullable.toResultOr { XxxError.NotFound }`.
- **Error hierarchy:** one `sealed interface XxxError` per area in `domain/error/`. Cases are `data object`s, or `data class`es when carrying data. Each storage-backed area includes a `StorageFailed` case.

## Composing results

| Pattern | Use when |
|---|---|
| `map` / `mapError` | Transforming the success value or error type |
| `mapBoth` / `fold` | Handling both branches into a single value (e.g. `UiState`) |
| `andThen` | Linear pipelines where each step feeds directly into the next |
| `binding { .bind() }` | Multi-step flows where later steps need earlier values; short-circuits on first `Err` |
| `coroutineBinding { .bind() }` | Concurrent work (`async`) inside a `coroutineScope`; any failed `.bind()` cancels sibling coroutines |
| `zip` / `zipOrAccumulate` | Combining 2–5 independent results (fail-fast vs collecting `List<E>` for validation) |
| `combine` / `partition` / `filterOk` / `filterErr` | Working with `Iterable<Result<V, E>>` or `Flow<Result<V, E>>` |

```kotlin
import com.github.michaelbull.result.Result
import com.github.michaelbull.result.binding
import com.github.michaelbull.result.coroutines.coroutineBinding

fun validateInput(raw: String): Result<CleanInput, XxxError> = binding {
    val trimmed = parseText(raw).bind()
    val tag = parseTag(trimmed).bind()
    CleanInput(trimmed, tag)
}

suspend fun loadDashboard(id: Uuid): Result<Dashboard, XxxError> = coroutineBinding {
    val a = async { fetchA(id) }
    val b = async { fetchB(id) }
    Dashboard(a.await().bind(), b.await().bind())
}
```

## Catch at the boundary, map immediately

Third-party exceptions are caught only at `data/` and `core/` boundaries, right where they are thrown, and mapped to `Err(...)`:

```kotlin
private suspend fun <T> write(
    block: suspend context(TransactionScope) () -> Result<T, XxxError>,
): Result<T, XxxError> =
    try {
        database.transaction { block() }
    } catch (e: SQLiteException) {
        logger.error(e) { "Database write failed" }
        Err(XxxError.StorageFailed)
    }
```

- Prefer `try` / `catch` on the **specific** exception type (`SQLiteException`, `IOException`…), never `Exception` or `Throwable`.
- **Never swallow `CancellationException`:** never use stdlib `kotlin.runCatching` around suspend code (enforced by `verify.sh`). When wrapping a throwing suspend API generically at a boundary, use `runSuspendCatching` (from `kotlin-result-coroutines`, which rethrows `CancellationException`) paired with `throwIf` / `mapError` right away.
- No empty `catch`, no log-and-continue.

## Every error reaches the user

1. Add the case to `XxxError`, map it in an exhaustive `when` (no `else`) to localized UI text, and add `error_<area>_<case>` strings in `values/strings_errors.xml` and `values-vi/strings_errors.xml`.
2. In ViewModels (or helpers like `core/util/AutoSaver.kt`), fold `Result` into `UiState` or a one-off UI message:

```kotlin
result.fold(
    success = { SaveState.Saved },
    failure = { SaveState.Failed(it) },
)
```

   Offer a retry whenever repeating the action can succeed.
3. **Background failures are persisted**, not just logged, so the UI can show them with retry.

## Checklist for a new failure path

- [ ] Typed case in `domain/error/XxxError.kt` (KDoc only if the name isn't enough)
- [ ] Exception caught and mapped at the boundary, logged once without entry content
- [ ] Exhaustive UI text mapping + `error_…` string in `values/` and `values-vi/`
- [ ] Surfaced in `UiState` or one-off UI message, with retry when sensible
