package vn.id.tozydev.tusu.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.emoji_badge_add
import vn.id.tozydev.tusu.generated.resources.ic_add_reaction_24px
import vn.id.tozydev.tusu.ui.theme.AppTheme

private const val EmojiScale = 0.52f

/** The cookie the design puts every entry emoji in. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val EmojiBadgeShape: Shape
    @Composable get() = MaterialShapes.Cookie9Sided.toShape()

/**
 * The tint behind [emoji]. It follows from the emoji itself, so the same feeling has the same
 * colour everywhere, and neighbouring entries rarely share one.
 */
@Composable
fun emojiBadgeColor(emoji: String?): Color {
    val colors = MaterialTheme.colorScheme
    if (emoji == null) return colors.surfaceContainerHighest
    val tones =
        listOf(
            colors.secondaryContainer,
            colors.primaryContainer,
            colors.tertiaryContainer,
            colors.surfaceContainerHighest,
        )
    return tones[emoji.hashCode().mod(tones.size)]
}

/**
 * One emoji in the design's cookie shape. Without an [emoji] it shows a dashed "add" placeholder,
 * which only makes sense together with [onClick].
 */
@Composable
fun EmojiBadge(
    emoji: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    onClick: (() -> Unit)? = null,
    contentDescription: String? = null,
    color: Color = emojiBadgeColor(emoji),
) {
    val shape = EmojiBadgeShape
    val description =
        contentDescription
            ?: if (emoji == null) stringResource(Res.string.emoji_badge_add) else null
    val clickableModifier =
        if (onClick != null) Modifier.minimumInteractiveComponentSize() else Modifier
    val semanticsModifier =
        if (description != null) Modifier.semantics { this.contentDescription = description }
        else Modifier
    val content: @Composable () -> Unit = { EmojiBadgeContent(emoji, size, shape) }
    val containerModifier = modifier.then(clickableModifier).then(semanticsModifier).size(size)
    // The placeholder is only an outline, so it has no fill of its own.
    val fill = if (emoji == null) Color.Transparent else color
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = containerModifier,
            shape = shape,
            color = fill,
            content = content,
        )
    } else {
        Surface(modifier = containerModifier, shape = shape, color = fill, content = content)
    }
}

@Composable
private fun dashedOutline(shape: Shape): Modifier {
    val color = MaterialTheme.colorScheme.outline
    val density = LocalDensity.current
    return Modifier.drawBehind {
        val stroke = with(density) { 1.5.dp.toPx() }
        drawOutline(
            outline = shape.createOutline(size, layoutDirection, density),
            color = color,
            style =
                Stroke(
                    width = stroke,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(stroke * 4, stroke * 3)),
                ),
        )
    }
}

@Composable
private fun EmojiBadgeContent(emoji: String?, size: Dp, shape: Shape) {
    val outline = if (emoji == null) dashedOutline(shape) else Modifier
    Box(Modifier.fillMaxSize().then(outline), contentAlignment = Alignment.Center) {
        if (emoji != null) {
            val fontSize = with(LocalDensity.current) { (size * EmojiScale).toSp() }
            Text(text = emoji, fontSize = fontSize, maxLines = 1)
        } else {
            Icon(
                painter = painterResource(Res.drawable.ic_add_reaction_24px),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(size * 0.5f),
            )
        }
    }
}

@Preview
@Composable
private fun EmojiBadgePreview() {
    AppTheme {
        Surface {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                EmojiBadge(emoji = "😊", size = 32.dp)
                EmojiBadge(emoji = "🌱", modifier = Modifier.padding(start = 12.dp), onClick = {})
                EmojiBadge(emoji = null, modifier = Modifier.padding(start = 12.dp), onClick = {})
                EmojiBadge(emoji = "📔", modifier = Modifier.padding(start = 12.dp), size = 72.dp)
            }
        }
    }
}
