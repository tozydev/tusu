package vn.id.tozydev.tusu.ui.component.pin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_backspace_24px
import vn.id.tozydev.tusu.generated.resources.ic_fingerprint_24px
import vn.id.tozydev.tusu.generated.resources.lock_delete_digit
import vn.id.tozydev.tusu.generated.resources.lock_pin_keypad
import vn.id.tozydev.tusu.generated.resources.lock_use_biometrics
import vn.id.tozydev.tusu.ui.component.text
import vn.id.tozydev.tusu.ui.theme.AppTheme

private val KeySize = 76.dp

/** One dot per PIN digit, filled for the digits typed so far; red while [isError]. */
@Composable
fun PinDots(filled: Int, length: Int, modifier: Modifier = Modifier, isError: Boolean = false) {
    val color =
        if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(length) { index ->
            Box(
                Modifier.size(16.dp)
                    .then(
                        if (index < filled) Modifier.background(color, CircleShape)
                        else Modifier.border(2.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    ),
            )
        }
    }
}

/**
 * Digits 1–9 and 0, a delete key, and a fingerprint key when [onBiometric] is set. Disabled keys
 * ignore taps, for example while the PIN is being checked.
 */
@Composable
fun PinPad(
    onDigit: (Char) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onBiometric: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    val keypad = stringResource(Res.string.lock_pin_keypad)
    Column(
        modifier = modifier.semantics { contentDescription = keypad },
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { DigitKey(it, onDigit, enabled) }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(KeySize), contentAlignment = Alignment.Center) {
                if (onBiometric != null) {
                    FilledTonalIconButton(
                        onClick = onBiometric,
                        enabled = enabled,
                        modifier = Modifier.size(KeySize),
                        colors =
                            IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_fingerprint_24px),
                            contentDescription = stringResource(Res.string.lock_use_biometrics),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
            DigitKey('0', onDigit, enabled)
            IconButton(onClick = onDelete, enabled = enabled, modifier = Modifier.size(KeySize)) {
                Icon(
                    painter = painterResource(Res.drawable.ic_backspace_24px),
                    contentDescription = stringResource(Res.string.lock_delete_digit),
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
private fun DigitKey(digit: Char, onDigit: (Char) -> Unit, enabled: Boolean) {
    FilledTonalButton(
        onClick = { onDigit(digit) },
        enabled = enabled,
        shape = CircleShape,
        modifier = Modifier.size(KeySize),
        colors =
            ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
    ) {
        Text(
            text = digit.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview
@Composable
private fun PinPadPreview() {
    AppTheme {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            PinDots(filled = 2, length = 4)
            PinPad(onDigit = {}, onDelete = {}, onBiometric = {})
        }
    }
}
