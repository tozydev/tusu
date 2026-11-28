package vn.id.tozydev.tusu.ui.feature.lock

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.zacsweers.metrox.viewmodel.metroViewModel

/** The lock screen over the app; back is consumed so it cannot reach the content behind. */
@Composable
fun LockRoute(modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<LockViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = true,
        onBackCompleted = {},
    )
    LockScreen(
        state = state,
        onDigit = viewModel::onDigit,
        onDelete = viewModel::onDelete,
        onBiometric = viewModel::onBiometric,
        modifier = modifier,
    )
}
