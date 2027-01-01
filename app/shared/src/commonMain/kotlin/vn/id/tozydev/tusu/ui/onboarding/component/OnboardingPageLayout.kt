package vn.id.tozydev.tusu.ui.onboarding.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal data class OnboardingPoint(val icon: ImageVector, val title: StringResource)

private const val ClusterFraction = 0.52f
private val MinClusterHeight = 200.dp
private val MaxClusterHeight = 384.dp

/**
 * An emoji cluster over a left-aligned headline, its text and optional short points. Scrolls on
 * short screens instead of pushing the footer away.
 */
@Composable
internal fun OnboardingPageLayout(
    blobs: List<Blob>,
    title: StringResource,
    modifier: Modifier = Modifier,
    body: StringResource? = null,
    wordmark: String? = null,
    points: List<OnboardingPoint> = emptyList(),
) {
    BoxWithConstraints(modifier) {
        val clusterHeight =
            (maxHeight * ClusterFraction).coerceIn(MinClusterHeight, MaxClusterHeight)
        Column(
            Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
        ) {
            EmojiCluster(blobs, Modifier.fillMaxWidth().height(clusterHeight))
            Spacer(Modifier.height(16.dp))
            if (wordmark != null) {
                Text(
                    text = wordmark,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(12.dp))
            }
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
            if (body != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (points.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    points.forEach { PointChip(it) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun PointChip(point: OnboardingPoint, modifier: Modifier = Modifier) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = point.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(text = stringResource(point.title), style = MaterialTheme.typography.labelLarge)
        }
    }
}
