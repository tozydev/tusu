---
name: tusu-ui
description: Building Tusu screens and components with Compose Multiplatform and Material 3 Expressive - flattened ui/<feature>/ layout, MVVM/MVI (UiState + sealed Action via onAction), Route/Screen split, breaking up large composables, shared UI in core/designsystem/, previews (splitting dialogs/modals into container + previewable content), AppTheme, auto-save, and hiding unfinished features. Use when adding or changing a screen, ViewModel, composable, dialog or sheet, or wiring a new destination into navigation.
---

# Tusu UI

Compose Multiplatform, Material 3 Expressive, and MaterialKolor (`core/designsystem/theme/Theme.kt` → `AppTheme` using `DynamicMaterialExpressiveTheme` + `MotionScheme.expressive()`). `App.kt` provides `LocalMetroViewModelFactory`.

## Feature folder (`ui/<name>/`)

```
ui/<name>/
├── <Name>Route.kt        gets the ViewModel, collects state, forwards onAction and nav callbacks
├── <Name>Screen.kt       stateless: state + onAction → UI; arranges sections; @Previews
├── <Name>ViewModel.kt    exposes uiState: StateFlow<<Name>UiState> and onAction(<Name>Action)
├── <Name>Contract.kt     immutable <Name>UiState + sealed interface <Name>Action (or separate files)
└── component/            feature-only composables (split out when large)
```

Feature packages under `ui/` never import each other (enforced by `verify.sh`). They only import `ui/navigation/` (to push an `AppRoute`) and shared UI in `core/designsystem/`.

## MVVM / MVI (`Route`, `ViewModel`, `UiState`, `Action`)

```kotlin
sealed interface XxxAction {
    data class Select(val id: Uuid) : XxxAction
    data object Retry : XxxAction
}

@Composable
fun XxxRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<XxxViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    XxxScreen(state = state, onAction = viewModel::onAction, onBack = onBack, modifier = modifier)
}

@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class XxxViewModel(
    private val entryRepository: EntryRepository,
) : ViewModel() {
    val uiState: StateFlow<XxxUiState> =
        entryRepository.observeItems()
            .map { items -> XxxUiState(isLoading = false, items = items) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), XxxUiState())

    fun onAction(action: XxxAction) {
        when (action) {
            is XxxAction.Select -> viewModelScope.launch { /* call repository, fold Result */ }
            XxxAction.Retry -> { /* retry failed work */ }
        }
    }
}
```

- Derive `uiState` from repository `Flow`s; never patch UI state optimistically after a write.
- Keep all screen user intents in a sealed `XxxAction` handled by a single `onAction(action: XxxAction)` method. Navigation callbacks (`onBack`, `onOpenXxx`) stay separate lambdas passed from `ui/navigation/`.
- Launch screen-bound work in `viewModelScope`; work that must outlive the screen (finishing a save on close) uses the injected `appScope: CoroutineScope`.
- Surface `kotlin-result` `Err` values through `UiState` or a one-off UI message with retry where sensible (see `tusu-errors`). Shared error texts are `XxxError.message()` in `core/designsystem/message/ErrorMessages.kt`.
- If a ViewModel grows complex, delegate cohesive parts to helper classes in the same feature package.

## Saving: no Save button

Editors debounce writes ~500 ms (at most 5 s while typing never pauses) with `core/util/AutoSaver` (`SaveState`) and flush immediately when the app leaves the foreground (`LifecycleEventEffect(ON_STOP)`) and when the screen closes. Saving is silent: show nothing while it works, and a snackbar with retry only after a failure.

## Composables

- **Avoid large composables:** `XxxScreen` only arranges top-level layout and sections; break large or multi-responsibility composables into small, focused composables as soon as they grow unwieldy.
- Keep composables stateless where possible; `modifier: Modifier = Modifier` is the **first optional** parameter; pass only the data needed by a sub-composable, not the entire `UiState`.
- Mark small UI models `@Immutable` when they hold lists or lambdas.
- Read all text via `stringResource(Res.string.xxx)` from area-split XML files in `values/` and `values-vi/`, including content descriptions.
- Confirm destructive actions before executing.
- **Reuse existing components first:** prefer existing components in `core/designsystem/` and Material 3 Expressive; only create a new component when existing ones do not meet the requirement. Use theme tokens (`MaterialTheme.colorScheme`, `typography`, `shapes`); no hard-coded colours or text sizes.
- Hide unfinished features; never ship a dead control. Model platform-dependent actions as nullable callbacks (`onTakePhoto: (() -> Unit)?`) so unsupported targets omit the button.

## Previews (screens, components, dialogs & modals)

- **Always add `@Preview`** for every screen and every component — covering meaningful states (loaded, empty, error) wrapped in `AppTheme` with natural Vietnamese sample text.
- **Dialogs and modals (`AlertDialog`, `ModalBottomSheet`, etc.):** modal windows do not render in Compose previews. Always split them into:
  1. A **container** composable (`XxxDialog`, `XxxSheet`) that hosts the modal wrapper and dismissal handling.
  2. A stateless **content** composable (`XxxDialogContent`, `XxxSheetContent`) that renders the inner UI and carries the `@Preview`s.

```kotlin
@Preview
@Composable
private fun XxxScreenEmptyPreview() {
    AppTheme { XxxScreen(state = XxxUiState(isLoading = false), onAction = {}, onBack = {}) }
}
```

Previews replace UI tests — never write UI unit or instrumented tests (see `tusu-testing`).
