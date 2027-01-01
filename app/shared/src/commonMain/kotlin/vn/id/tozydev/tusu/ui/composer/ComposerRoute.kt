package vn.id.tozydev.tusu.ui.composer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import kotlin.uuid.Uuid

@Composable
fun ComposerRoute(
    entryId: Uuid,
    isNew: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Restored after process death, a new page may already be stored and has to be read.
    var wasOpened by rememberSaveable { mutableStateOf(false) }
    val viewModel =
        assistedMetroViewModel<ComposerViewModel, ComposerViewModel.Factory> {
            create(entryId, startsBlank = isNew && !wasOpened)
        }
    SideEffect { wasOpened = true }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NavigationBackHandler(state = rememberNavigationEventState(NavigationEventInfo.None)) {
        viewModel.onAction(ComposerAction.Close)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onAction(ComposerAction.Flush) }
    LaunchedEffect(state.isClosed) {
        if (state.isClosed) onClose()
    }

    ComposerScreen(
        state = state,
        richTextState = viewModel.richTextState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}
