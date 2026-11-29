package vn.id.tozydev.tusu.ui.feature.onboarding.component

import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import vn.id.tozydev.tusu.ui.theme.AppTheme

/** The width the blob layout was drawn at; wider or narrower screens scale it. */
private val LayoutWidth = 350.dp
private val LayoutHeight = 340.dp
private val FloatDistance = 6.dp

private class Blob(
    val emoji: String,
    val shape: RoundedPolygon,
    val x: Dp,
    val y: Dp,
    val size: Dp,
    val rotation: Float,
    val periodMillis: Int,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val Blobs =
    listOf(
        Blob("🌿", MaterialShapes.Cookie9Sided, 18.dp, 24.dp, 132.dp, -8f, 3200),
        Blob("📷", MaterialShapes.Clover4Leaf, 196.dp, 0.dp, 112.dp, 12f, 2700),
        Blob("🎙️", MaterialShapes.Flower, 214.dp, 148.dp, 120.dp, -14f, 3600),
        Blob("😌", MaterialShapes.Circle, 64.dp, 188.dp, 104.dp, 0f, 2900),
        Blob("✍️", MaterialShapes.Pill, 146.dp, 96.dp, 76.dp, 24f, 3300),
    )

/** Five emojis in expressive shapes, each bobbing on its own beat. Decoration only. */
@Composable
fun FloatingEmojis(modifier: Modifier = Modifier) {
    val colors =
        with(MaterialTheme.colorScheme) {
            listOf(
                primaryContainer,
                tertiaryContainer,
                secondaryContainer,
                surfaceContainerHighest,
                primaryFixedDim,
            )
        }
    val transition = rememberInfiniteTransition()
    BoxWithConstraints(modifier.fillMaxWidth().clearAndSetSemantics {}) {
        val scale = (maxWidth / LayoutWidth).coerceAtMost(1.2f)
        Box(Modifier.fillMaxWidth().height(LayoutHeight * scale)) {
            Blobs.forEachIndexed { index, blob ->
                FloatingBlob(blob, colors[index], scale, transition)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FloatingBlob(blob: Blob, color: Color, scale: Float, transition: InfiniteTransition) {
    val distance = with(LocalDensity.current) { FloatDistance.toPx() }
    val shift by
        transition.animateFloat(
            initialValue = -distance,
            targetValue = distance,
            animationSpec = infiniteRepeatable(tween(blob.periodMillis), RepeatMode.Reverse),
        )
    val size = blob.size * scale
    Surface(
        shape = blob.shape.toShape(),
        color = color,
        modifier =
            Modifier.offset(blob.x * scale, blob.y * scale)
                .graphicsLayer { translationY = shift }
                .rotate(blob.rotation)
                .size(size),
    ) {
        Box(contentAlignment = Alignment.Center) {
            val fontSize = with(LocalDensity.current) { (size * 0.4f).toSp() }
            Text(blob.emoji, fontSize = fontSize, modifier = Modifier.rotate(-blob.rotation))
        }
    }
}

@Preview
@Composable
private fun FloatingEmojisPreview() {
    AppTheme { Surface { FloatingEmojis() } }
}
