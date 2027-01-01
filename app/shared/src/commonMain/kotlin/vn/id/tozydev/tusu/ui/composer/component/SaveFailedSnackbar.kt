package vn.id.tozydev.tusu.ui.composer.component

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.core.designsystem.message.message
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_retry

/** Stays for as long as [error] is set, and is silent while saving works. */
@Composable
fun SaveFailedSnackbar(error: EntryError?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val hostState = remember { SnackbarHostState() }
    val currentOnRetry = rememberUpdatedState(onRetry)
    val message = error?.message()
    val retry = stringResource(Res.string.action_retry)

    LaunchedEffect(message, retry) {
        if (message == null) return@LaunchedEffect
        // Leaving this effect, once a save succeeds, also removes the snackbar.
        while (
            hostState.showSnackbar(message, retry, duration = SnackbarDuration.Indefinite) ==
                SnackbarResult.ActionPerformed
        ) {
            currentOnRetry.value()
            // Gives the save time to succeed before saying again that it failed.
            delay(1.seconds)
        }
    }

    SnackbarHost(hostState, modifier)
}
