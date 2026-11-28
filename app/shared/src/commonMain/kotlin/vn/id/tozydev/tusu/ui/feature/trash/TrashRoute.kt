package vn.id.tozydev.tusu.ui.feature.trash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel

@Composable
fun TrashRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<TrashViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TrashScreen(
        state = state,
        onBack = onBack,
        onRestore = viewModel::onRestore,
        onDelete = viewModel::onDeletePermanently,
        onEmpty = viewModel::onEmptyTrash,
        modifier = modifier,
    )
}
