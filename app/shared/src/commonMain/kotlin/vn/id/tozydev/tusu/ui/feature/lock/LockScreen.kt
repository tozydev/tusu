package vn.id.tozydev.tusu.ui.feature.lock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.PIN_LENGTH
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.app_name
import vn.id.tozydev.tusu.generated.resources.ic_lock_24px
import vn.id.tozydev.tusu.generated.resources.lock_prompt
import vn.id.tozydev.tusu.generated.resources.lock_prompt_pin
import vn.id.tozydev.tusu.generated.resources.lock_too_many_attempts
import vn.id.tozydev.tusu.generated.resources.lock_wrong_pin
import vn.id.tozydev.tusu.ui.component.PinDots
import vn.id.tozydev.tusu.ui.component.PinPad
import vn.id.tozydev.tusu.ui.format.asString
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** Covers the app until the PIN or a biometric prompt unlocks it. */
@Composable
fun LockScreen(
    state: LockUiState,
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    onBiometric: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The prompt opens once by itself, so the fingerprint works without a tap.
    LaunchedEffect(state.canUseBiometrics) { if (state.canUseBiometrics) onBiometric() }
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            LockHeader(state)
            Spacer(Modifier.height(40.dp))
            PinPad(
                onDigit = onDigit,
                onDelete = onDelete,
                onBiometric = if (state.canUseBiometrics) onBiometric else null,
                enabled = !state.isChecking,
            )
        }
    }
}

@Composable
private fun LockHeader(state: LockUiState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_lock_24px),
                contentDescription = null,
                modifier = Modifier.padding(24.dp).size(36.dp),
            )
        }
        Text(
            text = stringResource(Res.string.app_name).lowercase(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
        )
        LockStatus(state)
        PinDots(filled = state.pin.length, length = PIN_LENGTH, isError = state.isWrong)
    }
}

@Composable
private fun LockStatus(state: LockUiState) {
    val secondsLeft by blockedSecondsLeft(state.blockedUntil)
    val text =
        when {
            secondsLeft > 0 -> stringResource(Res.string.lock_too_many_attempts, secondsLeft)
            state.isWrong -> stringResource(Res.string.lock_wrong_pin)
            state.message != null -> state.message.asString()
            state.canUseBiometrics -> stringResource(Res.string.lock_prompt)
            else -> stringResource(Res.string.lock_prompt_pin)
        }
    val isError = secondsLeft > 0 || state.isWrong || state.message != null
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        color =
            if (isError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** Seconds until [until], ticking down once a second; 0 when tries are allowed. */
@Composable
private fun blockedSecondsLeft(until: Instant?) =
    produceState(initialValue = 0, until) {
        while (until != null) {
            val left = (until - Clock.System.now()).inWholeSeconds.toInt() + 1
            value = left.coerceAtLeast(0)
            if (left <= 0) break
            delay(1_000)
        }
        value = 0
    }

@Preview
@Composable
private fun LockScreenPreview() {
    AppTheme {
        LockScreen(
            state = LockUiState(pin = "12", canUseBiometrics = true),
            onDigit = {},
            onDelete = {},
            onBiometric = {},
        )
    }
}

@Preview
@Composable
private fun LockScreenWrongPreview() {
    AppTheme {
        LockScreen(
            state = LockUiState(isWrong = true),
            onDigit = {},
            onDelete = {},
            onBiometric = {},
        )
    }
}
