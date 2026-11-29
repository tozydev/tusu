---
name: tusu-ui
description: Building Tusu screens and components with Compose Multiplatform and Material 3 Expressive - the Route/Screen split, ViewModel and immutable UiState, feature folder layout (component/, session/), where shared components go, stateless composables, previews, theme, one-off messages, auto-save and background flush, and hiding unfinished features. Use when adding or changing a screen, ViewModel, composable, dialog or sheet, or wiring a new destination into navigation.
---

# Tusu UI

Compose Multiplatform, Material 3 Expressive, MaterialKolor (`AppTheme` →
`DynamicMaterialExpressiveTheme` seeded from settings or the system accent).

## Feature folder

```
ui/feature/<name>/
├── <Name>Route.kt        gets the ViewModel, collects state, passes callbacks
├── <Name>Screen.kt       stateless: state + callbacks → UI; only arranges sections; @Previews
├── <Name>ViewModel.kt    events as plain functions, uiState: StateFlow<<Name>UiState>
├── <Name>UiState.kt      immutable data class
├── <Name>Actions.kt      optional: groups many callbacks (see ComposerActions)
├── component/            composables used only by this feature
└── session/              optional: parts of a ViewModel that does several things
```

Features never import each other (enforced by `verify.sh`). A composable used by two features
moves to `ui/component/` (root for primitives, or `datetime/ emoji/ label/ media/ pin/ place/`).

## Route

```kotlin
@Composable
fun TrashRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<TrashViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TrashScreen(state = state, onBack = onBack, onRestore = viewModel::onRestore, modifier = modifier)
}
```

Then register it: a `@Serializable` member of `AppRoute`, an `entry<AppRoute.Xxx> { XxxRoute(…) }`
in `ui/navigation/AppNavigation.kt`, and a back-stack helper if other screens open it.

## ViewModel

```kotlin
@ContributesIntoMap(AppScope::class)
@ViewModelKey
@Inject
class TrashViewModel(
    private val entryRepository: EntryRepository,
    private val clock: Clock,
    private val appMessages: AppMessages,
) : ViewModel() {
    val uiState: StateFlow<TrashUiState> =
        entryRepository.observeTrash()
            .map { entries -> TrashUiState(isLoading = false, items = entries.map { it.toItem() }) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TrashUiState())

    fun onRestore(id: Uuid) { viewModelScope.launch { /* call repo, post UiMessage */ } }
}
```

- State is derived from repository `Flow`s; never patched optimistically after a write.
- Events are plain functions named `onXxx`. Work launches in `viewModelScope`; work that must
  outlive the screen (finishing a save on close) uses the injected app `CoroutineScope`.
- Errors → `UiState` or `appMessages.post(UiMessage…)` with `toUiText()` (see `tusu-errors`).
  Successes worth confirming post a `UiMessage` too.
- A ViewModel doing several things delegates to classes in `session/` and only forwards events
  (`ComposerViewModel` → `ComposerSession`, `ComposerLabels`, `ComposerMedia`, `ComposerUndo`…).

## Saving: no Save button

Editors debounce writes ~500 ms with `util/AutoSaver` and flush immediately when the app leaves
the foreground (`OnBackgroundEffect` → `LifecycleEventEffect(ON_STOP)`) and when the screen closes.
Show progress/failure with the save indicator, with retry.

## Composables

- `XxxScreen` only arranges sections; each visual section is its own composable. Split as soon as
  a composable does more than one thing or grows past ~80 lines.
- Stateless where possible; `modifier: Modifier = Modifier` is the **first optional** parameter;
  pass only the data rendered, never the whole `UiState`.
- Mark small UI models `@Immutable` when they hold lists or lambdas (`ComposerActions`).
- All text from `stringResource(Res.string.xxx)` — vi + en, including content descriptions.
- Destructive actions confirm first (`TrashConfirmDialog`).
- Use M3 Expressive components and theme tokens (`MaterialTheme.colorScheme`, `typography`,
  `ui/theme/Shape.kt`); no hard-coded colours or text sizes.
- Hide unfinished features; never ship a control that does nothing. Platform-dependent actions
  are nullable callbacks that hide their button when null (`onTakePhoto: (() -> Unit)?`).

## Previews

Every screen and component gets a `@Preview` — one per meaningful state (loaded, empty, error):

```kotlin
@Preview
@Composable
private fun TrashScreenEmptyPreview() {
    AppTheme { TrashScreen(state = TrashUiState(isLoading = false), onBack = {}, onRestore = {}) }
}
```

Wrap in `AppTheme` (and `ProvideAppDateTimeFormatter` when dates show). Use Vietnamese sample
text. Previews replace UI tests — composables are not unit-tested (see `tusu-testing`).

## Related skills

`navigation-3` (Nav3 APIs, scenes), `adaptive` (window sizes, panes), `edge-to-edge` (insets),
`jetpack-compose-performance` (recomposition).
