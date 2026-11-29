package vn.id.tozydev.tusu.ui.feature.onboarding.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_fingerprint_24px
import vn.id.tozydev.tusu.generated.resources.ic_location_on_24px
import vn.id.tozydev.tusu.generated.resources.ic_lock_24px
import vn.id.tozydev.tusu.generated.resources.onboarding_location_body
import vn.id.tozydev.tusu.generated.resources.onboarding_location_title
import vn.id.tozydev.tusu.generated.resources.onboarding_lock_biometric_body
import vn.id.tozydev.tusu.generated.resources.onboarding_lock_biometric_title
import vn.id.tozydev.tusu.generated.resources.onboarding_lock_pin_body
import vn.id.tozydev.tusu.generated.resources.onboarding_lock_pin_title
import vn.id.tozydev.tusu.generated.resources.onboarding_privacy_body
import vn.id.tozydev.tusu.generated.resources.onboarding_privacy_title
import vn.id.tozydev.tusu.ui.component.groupedItemShape
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The third page: the journal stays private, with switches for location and the app lock. */
@Composable
fun PrivacyPage(
    isLocationOn: Boolean,
    isLockOn: Boolean,
    biometricsAvailable: Boolean,
    onLocationToggle: (Boolean) -> Unit,
    onLockToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = 24.dp)) {
        PrivacyBadge(Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(22.dp))
        Text(
            text = stringResource(Res.string.onboarding_privacy_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(Res.string.onboarding_privacy_body),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            OnboardingSwitchRow(
                icon = painterResource(Res.drawable.ic_location_on_24px),
                container = colors.secondaryContainer,
                content = colors.onSecondaryContainer,
                title = stringResource(Res.string.onboarding_location_title),
                description = stringResource(Res.string.onboarding_location_body),
                checked = isLocationOn,
                onCheckedChange = onLocationToggle,
                shape = groupedItemShape(0, 2),
            )
            OnboardingSwitchRow(
                icon =
                    painterResource(
                        if (biometricsAvailable) Res.drawable.ic_fingerprint_24px
                        else Res.drawable.ic_lock_24px,
                    ),
                container = colors.tertiaryContainer,
                content = colors.onTertiaryContainer,
                title =
                    stringResource(
                        if (biometricsAvailable) Res.string.onboarding_lock_biometric_title
                        else Res.string.onboarding_lock_pin_title,
                    ),
                description =
                    stringResource(
                        if (biometricsAvailable) Res.string.onboarding_lock_biometric_body
                        else Res.string.onboarding_lock_pin_body,
                    ),
                checked = isLockOn,
                onCheckedChange = onLockToggle,
                shape = groupedItemShape(1, 2),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PrivacyBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialShapes.Clover4Leaf.toShape(),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.size(96.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(Res.drawable.ic_lock_24px),
                contentDescription = null,
                modifier = Modifier.size(38.dp),
            )
        }
    }
}

@Preview
@Composable
private fun PrivacyPagePreview() {
    AppTheme {
        Surface {
            PrivacyPage(
                isLocationOn = true,
                isLockOn = false,
                biometricsAvailable = true,
                onLocationToggle = {},
                onLockToggle = {},
            )
        }
    }
}
