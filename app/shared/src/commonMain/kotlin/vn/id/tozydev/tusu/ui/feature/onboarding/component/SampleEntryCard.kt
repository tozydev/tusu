package vn.id.tozydev.tusu.ui.feature.onboarding.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.onboarding_sample_label_grateful
import vn.id.tozydev.tusu.generated.resources.onboarding_sample_label_memory
import vn.id.tozydev.tusu.generated.resources.onboarding_sample_place
import vn.id.tozydev.tusu.generated.resources.onboarding_sample_text
import vn.id.tozydev.tusu.generated.resources.onboarding_sample_text_bold
import vn.id.tozydev.tusu.generated.resources.onboarding_sample_time
import vn.id.tozydev.tusu.generated.resources.timeline_more_photos
import vn.id.tozydev.tusu.ui.component.label.LabelChip
import vn.id.tozydev.tusu.ui.component.label.LabelChipData
import vn.id.tozydev.tusu.ui.theme.AppTheme

private val PhotoEnd = 16.dp
private val PhotoInner = 4.dp

/** A made-up entry that shows what one can hold; screen readers skip it, the text says it all. */
@Composable
fun SampleEntryCard(modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth().clearAndSetSemantics {},
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SampleHeader()
            Text(text = sampleText(), style = MaterialTheme.typography.bodyLarge)
            SamplePhotos()
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val color = MaterialTheme.colorScheme.tertiary
                LabelChip(
                    LabelChipData(stringResource(Res.string.onboarding_sample_label_memory), color),
                )
                LabelChip(
                    LabelChipData(
                        stringResource(Res.string.onboarding_sample_label_grateful),
                        color,
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SampleHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("🌿", style = MaterialTheme.typography.titleLarge)
            }
        }
        Column(Modifier.padding(start = 10.dp)) {
            Text(
                text = stringResource(Res.string.onboarding_sample_time),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(Res.string.onboarding_sample_place),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun sampleText() =
    stringResource(Res.string.onboarding_sample_text_bold).let { bold ->
        val text = stringResource(Res.string.onboarding_sample_text, bold)
        val start = text.indexOf(bold)
        buildAnnotatedString {
            if (start < 0) {
                append(text)
            } else {
                append(text.substring(0, start))
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
                append(text.substring(start + bold.length))
            }
        }
    }

@Composable
private fun SamplePhotos() {
    val tones =
        with(MaterialTheme.colorScheme) {
            listOf(secondaryContainer, surfaceContainerHighest, primaryFixedDim)
        }
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        SamplePhoto(96.dp, tones[0], photoShape(start = PhotoEnd, end = PhotoInner))
        SamplePhoto(72.dp, tones[1], RoundedCornerShape(PhotoInner))
        Box(
            Modifier.size(72.dp).background(tones[2], photoShape(PhotoInner, PhotoEnd)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.timeline_more_photos, 4),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryFixed,
            )
        }
    }
}

@Composable
private fun SamplePhoto(width: Dp, color: Color, shape: Shape) {
    Box(Modifier.size(width = width, height = 72.dp).background(color, shape))
}

private fun photoShape(start: Dp, end: Dp) =
    RoundedCornerShape(topStart = start, bottomStart = start, topEnd = end, bottomEnd = end)

@Preview
@Composable
private fun SampleEntryCardPreview() {
    AppTheme { Surface { SampleEntryCard(Modifier.padding(16.dp)) } }
}
