package vn.id.tozydev.tusu.ui.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.zacsweers.metrox.viewmodel.metroViewModel
import vn.id.tozydev.tusu.domain.model.AppPermission
import vn.id.tozydev.tusu.ui.component.WritingPrompt
import vn.id.tozydev.tusu.ui.platform.rememberPermissionRequester

/**
 * The first-run pages. [onWriteFirst] opens the composer with the chosen prompt; it runs before
 * onboarding is marked done, so the composer is already there when onboarding goes away.
 */
@Composable
fun OnboardingRoute(onWriteFirst: (WritingPrompt) -> Unit, modifier: Modifier = Modifier) {
    val viewModel = metroViewModel<OnboardingViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val location = rememberPermissionRequester(AppPermission.LOCATION)
    // Back walks the pages; on the first one it leaves the app as usual.
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.step != OnboardingStep.WELCOME,
        onBackCompleted = { viewModel.onBack() },
    )
    OnboardingScreen(
        state = state,
        actions =
            OnboardingActions(
                onBack = { viewModel.onBack() },
                onSkip = viewModel::onFinish,
                onNext = {
                    // The location switch is on by default, so the permission is asked when
                    // the user moves past it rather than only when it is toggled.
                    if (state.step == OnboardingStep.PRIVACY && state.isLocationOn) {
                        location.request { error ->
                            viewModel.onLocationPermissionResult(error, location::openSettings)
                        }
                    }
                    viewModel.onNext()
                },
                onStepSelect = viewModel::onStepSelect,
                onLocationToggle = viewModel::onLocationToggle,
                onLockToggle = viewModel::onLockToggle,
                onPromptSelect = viewModel::onPromptSelect,
                onWriteFirst = {
                    onWriteFirst(state.prompt)
                    viewModel.onFinish()
                },
                onLater = viewModel::onFinish,
                onPinDigit = viewModel::onPinDigit,
                onPinDelete = viewModel::onPinDelete,
                onPinCancel = viewModel::onPinCancel,
            ),
        modifier = modifier,
    )
}
