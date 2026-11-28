package vn.id.tozydev.tusu.ui.feature.lock

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Shows [content] under the lock screen while [gate] is locked. The content stays composed, so an
 * open composer keeps its state, but it is hidden from accessibility services.
 */
@Composable
fun LockGate(gate: AppLockGate, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val locked by gate.isLocked.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { gate.onBackground() }
    LifecycleEventEffect(Lifecycle.Event.ON_START) { gate.onForeground() }
    Box(modifier.fillMaxSize()) {
        // Until the lock settings are read nothing is shown, so no entry flashes on screen.
        val current = locked ?: return@Box
        Box(
            Modifier.fillMaxSize()
                .then(if (current) Modifier.clearAndSetSemantics {} else Modifier),
        ) {
            content()
        }
        if (current) LockRoute()
    }
}
