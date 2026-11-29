package vn.id.tozydev.tusu.ui.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A dashed outline along [shape]. The design marks every "add" control this way: an empty emoji, "+
 * Label", "Add location".
 */
fun Modifier.dashedBorder(shape: Shape, color: Color, width: Dp = 1.5.dp): Modifier = drawBehind {
    val stroke = width.toPx()
    drawOutline(
        outline = shape.createOutline(size, layoutDirection, this),
        color = color,
        style =
            Stroke(
                width = stroke,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(stroke * 4, stroke * 3)),
            ),
    )
}
