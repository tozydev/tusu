---
name: tusu-errors
description: Typed error handling in Tusu end to end - Outcome<T, E>, the Raise context scope (outcome {}, raise, ensure, bind), sealed XxxError per area, catching third-party exceptions at the data/platform boundary, CancellationException rules, and surfacing every error to the user via toUiText, UiMessage and retry. Use when writing any function that can fail, catching an exception, adding an error case, or showing a failure in a ViewModel.
---

# Tusu error handling

**Typed errors, not exceptions.** Expected failures (I/O, permissions, missing data, invalid
input) are values. Exceptions only signal bugs (`require`, `check`, `error`).

## The types (`domain/error/`)

- `Outcome<T, E>`: `Success(value)` / `Failure(error)`, with `fold`, `map`, `mapError`,
  `onSuccess`, `onFailure`, `getOrNull`, `errorOrNull`.
- One `sealed interface XxxError` per area: `EntryError`, `MediaError`, `LabelError`,
  `BackupError`, `PlaceError`, `LocationError`, `SettingsError`, `AppLockError`,
  `PermissionError`, `RichTextError`… Cases are `data object`s, or `data class`es when they carry
  data (`PermissionRequired(val error: PermissionError)`). Each area has a `StorageFailed` case
  for "the database could not be written".
- `Raise<E>` scope: write the happy path, fail with `raise(...)`, `ensure(cond) { err }`,
  `ensureNotNull(x) { err }`, unwrap another outcome with `.bind()`; open it with `outcome { }`.

```kotlin
context(raise: Raise<LabelError>)
private fun cleanName(name: String): String {
    val trimmed = name.trim()
    ensure(trimmed.isNotEmpty()) { LabelError.BlankName }
    return trimmed
}

suspend operator fun invoke(...): Outcome<Media, MediaError> = outcome {
    files.write(relativePath, source).bind()
    register(entryId, id, relativePath, type).bind()
}
```

## Catch at the boundary, map immediately

Third-party exceptions are caught only in `data/` and `platform/`, right where they are thrown,
and turned into a typed error. The repository pattern (from `LabelRepositoryImpl`):

```kotlin
private suspend fun <T> write(
    block: suspend context(TransactionScope, Raise<LabelError>) () -> T,
): Outcome<T, LabelError> =
    try {
        outcome<T, LabelError> { database.transaction { block() } }
    } catch (e: SQLiteException) {
        logger.error(e) { "Label write failed" }
        Outcome.Failure(LabelError.StorageFailed)
    }
```

- Catch the **specific** exception type (`SQLiteException`, `IOException`,
  `MalformedRichTextJsonException`…), never `Exception`/`Throwable`.
- Rich text: map `MalformedRichTextJsonException` → `RichTextError.MalformedJson` and
  `UnsupportedRichTextJsonVersionException` → `RichTextError.UnsupportedVersion` (see `text/RichText.kt`).
- **Never swallow `CancellationException`**; no bare `runCatching` around suspend code. (`Raise`
  travels as a `CancellationException` subclass on purpose, so handlers that rethrow cancellation
  let it through.)
- No empty `catch`, no log-and-continue.

## Every error reaches the user

1. Add the case to `XxxError`, then a branch in `ui/format/ErrorMessages.kt`
   (`fun XxxError.toUiText(): UiText` — an exhaustive `when`, no `else`), then the strings
   `error_<area>_<case>` in **both** `values/` and `values-vi/`.
2. In the ViewModel, map the outcome to either `UiState` (an error the screen shows in place, e.g.
   a load failure) or a one-off message:

```kotlin
when (val outcome = action()) {
    is Outcome.Success -> appMessages.post(UiMessage(UiText.of(Res.string.trash_restored)))
    is Outcome.Failure -> appMessages.post(UiMessage.retryable(outcome.error.toUiText(), retry))
}
```

   Offer a retry whenever repeating the action can succeed (`UiMessage.retryable`); messages with
   an action stay until the user acts or dismisses them.
3. **Background failures are persisted**, not just logged: e.g. a failed compression sets
   `media.status = FAILED`, the UI shows it with a retry, and the job runner resets it to
   `PROCESSING` when retried.

## Checklist for a new failure path

- [ ] Typed case in `domain/error/XxxError.kt` (KDoc only if the name isn't enough)
- [ ] Exception caught and mapped where it is thrown, logged once, without entry content
- [ ] `toUiText()` branch + `error_…` string in `values/` and `values-vi/`
- [ ] ViewModel surfaces it (state or `UiMessage`, retry when sensible)
- [ ] Test asserts the `Outcome.Failure(...)` for the failing input
