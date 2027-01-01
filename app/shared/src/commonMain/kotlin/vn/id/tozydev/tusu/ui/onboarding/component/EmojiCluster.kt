package vn.id.tozydev.tusu.ui.onboarding.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import vn.id.tozydev.tusu.core.designsystem.theme.AppTheme

/** Theme colour roles a blob can take, so the cluster follows the chosen seed colour. */
internal enum class BlobTone {
    Primary,
    Secondary,
    Tertiary,
    Neutral,
    PrimaryDim,
}

/** One emoji on a shape, placed in the cluster's [ClusterWidth] wide design space. */
@Immutable
internal class Blob(
    val emoji: String,
    val shape: RoundedPolygon,
    val tone: BlobTone,
    val x: Dp,
    val y: Dp,
    val size: Dp,
)

private val ClusterWidth = 340.dp
private val ClusterHeight = 320.dp
private const val MaxScale = 1.2f
private const val EmojiRatio = 0.4f

/** Emojis on soft shapes, scaled to fit the space given. Decoration only. */
@Composable
internal fun EmojiCluster(blobs: List<Blob>, modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier.clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        val scale = minOf(maxWidth / ClusterWidth, maxHeight / ClusterHeight, MaxScale)
        Box(Modifier.size(ClusterWidth * scale, ClusterHeight * scale)) {
            blobs.forEach { EmojiBlob(it, scale) }
        }
    }
}

@Composable
private fun EmojiBlob(blob: Blob, scale: Float, modifier: Modifier = Modifier) {
    val size = blob.size * scale
    // Sized from the shape, so a larger system font does not overflow it.
    val fontSize = with(LocalDensity.current) { (size * EmojiRatio).toSp() }
    Surface(
        shape = blob.shape.toShape(),
        color = blob.tone.color(),
        modifier = modifier.offset(blob.x * scale, blob.y * scale).size(size),
    ) {
        Box(contentAlignment = Alignment.Center) { Text(blob.emoji, fontSize = fontSize) }
    }
}

@Composable
private fun BlobTone.color(): Color =
    with(MaterialTheme.colorScheme) {
        when (this@color) {
            BlobTone.Primary -> primaryContainer
            BlobTone.Secondary -> secondaryContainer
            BlobTone.Tertiary -> tertiaryContainer
            BlobTone.Neutral -> surfaceContainerHighest
            BlobTone.PrimaryDim -> primaryFixedDim
        }
    }

@Preview
@Composable
private fun EmojiClusterPreview() {
    AppTheme {
        Surface {
            EmojiCluster(
                blobs =
                    listOf(
                        Blob(
                            "🌿",
                            MaterialShapes.Cookie9Sided,
                            BlobTone.Primary,
                            12.dp,
                            12.dp,
                            144.dp,
                        ),
                        Blob(
                            "📷",
                            MaterialShapes.Cookie7Sided,
                            BlobTone.Tertiary,
                            208.dp,
                            0.dp,
                            116.dp,
                        ),
                    ),
                modifier = Modifier.fillMaxWidth().height(320.dp),
            )
        }
    }
}
