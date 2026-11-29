package vn.id.tozydev.tusu.ui.feature.onboarding.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.ic_check_24px
import vn.id.tozydev.tusu.generated.resources.ic_media_24px
import vn.id.tozydev.tusu.generated.resources.ic_sell_24px
import vn.id.tozydev.tusu.generated.resources.onboarding_entry_labels_body
import vn.id.tozydev.tusu.generated.resources.onboarding_entry_labels_title
import vn.id.tozydev.tusu.generated.resources.onboarding_entry_media_body
import vn.id.tozydev.tusu.generated.resources.onboarding_entry_media_title
import vn.id.tozydev.tusu.generated.resources.onboarding_entry_save_body
import vn.id.tozydev.tusu.generated.resources.onboarding_entry_save_title
import vn.id.tozydev.tusu.generated.resources.onboarding_entry_title
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The second page: a sample entry and three things to know about entries. */
@Composable
fun EntryPage(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier.padding(horizontal = 24.dp)) {
        SampleEntryCard(Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(Res.string.onboarding_entry_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            EntryPoint(
                icon = Res.drawable.ic_media_24px,
                title = stringResource(Res.string.onboarding_entry_media_title),
                body = stringResource(Res.string.onboarding_entry_media_body),
                container = colors.primaryContainer,
                content = colors.onPrimaryContainer,
                shape = RoundedCornerShape(20.dp),
            )
            EntryPoint(
                icon = Res.drawable.ic_sell_24px,
                title = stringResource(Res.string.onboarding_entry_labels_title),
                body = stringResource(Res.string.onboarding_entry_labels_body),
                container = colors.tertiaryContainer,
                content = colors.onTertiaryContainer,
                shape = RoundedCornerShape(12.dp),
            )
            EntryPoint(
                icon = Res.drawable.ic_check_24px,
                title = stringResource(Res.string.onboarding_entry_save_title),
                body = stringResource(Res.string.onboarding_entry_save_body),
                container = colors.secondaryContainer,
                content = colors.onSecondaryContainer,
                shape = RoundedCornerShape(20.dp, 8.dp, 20.dp, 8.dp),
            )
        }
    }
}

@Composable
private fun EntryPoint(
    icon: DrawableResource,
    title: String,
    body: String,
    container: Color,
    content: Color,
    shape: Shape,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ToneIcon(painterResource(icon), container, content, shape = shape)
        Column(Modifier.padding(top = 1.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun EntryPagePreview() {
    AppTheme { Surface { EntryPage() } }
}
