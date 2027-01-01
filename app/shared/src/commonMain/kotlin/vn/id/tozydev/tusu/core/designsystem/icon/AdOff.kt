package vn.id.tozydev.tusu.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val ad_off: ImageVector
    get() {
        if (_ad_off != null) {
            return requireNotNull(_ad_off)
        }
        _ad_off =
            ImageVector.Builder(
                    name = "ad_off",
                    defaultWidth = 24.dp,
                    defaultHeight = 24.dp,
                    viewportWidth = 24f,
                    viewportHeight = 24f,
                )
                .apply {
                    path(
                        fill = SolidColor(Color.Black),
                        fillAlpha = 1f,
                        stroke = null,
                        strokeAlpha = 1f,
                        strokeLineWidth = 1f,
                        strokeLineCap = StrokeCap.Butt,
                        strokeLineJoin = StrokeJoin.Bevel,
                        strokeLineMiter = 1f,
                        pathFillType = PathFillType.Companion.NonZero,
                    ) {
                        moveTo(5f, 21f)
                        quadTo(4.18f, 21f, 3.59f, 20.41f)
                        reflectiveQuadTo(3f, 19f)
                        verticalLineTo(5.82f)
                        lineTo(2.08f, 4.9f)
                        quadTo(1.8f, 4.63f, 1.8f, 4.21f)
                        reflectiveQuadTo(2.1f, 3.5f)
                        quadTo(2.38f, 3.22f, 2.8f, 3.22f)
                        reflectiveQuadTo(3.5f, 3.5f)
                        lineToRelative(17f, 17f)
                        quadToRelative(0.3f, 0.3f, 0.29f, 0.7f)
                        reflectiveQuadToRelative(-0.31f, 0.7f)
                        quadToRelative(-0.3f, 0.28f, -0.7f, 0.29f)
                        reflectiveQuadTo(19.08f, 21.9f)
                        lineTo(18.18f, 21f)
                        horizontalLineTo(5f)
                        close()
                        moveTo(5f, 19f)
                        horizontalLineTo(16.18f)
                        lineTo(5f, 7.82f)
                        verticalLineTo(19f)
                        close()
                        moveTo(20f, 17f)
                        quadToRelative(-0.38f, 0f, -0.69f, -0.26f)
                        reflectiveQuadTo(19f, 15.98f)
                        verticalLineTo(8f)
                        horizontalLineTo(11.65f)
                        quadTo(11.25f, 8f, 10.89f, 7.85f)
                        reflectiveQuadTo(10.25f, 7.43f)
                        lineTo(7.53f, 4.7f)
                        quadTo(7.28f, 4.45f, 7.24f, 4.17f)
                        reflectiveQuadTo(7.33f, 3.63f)
                        reflectiveQuadTo(7.68f, 3.17f)
                        reflectiveQuadTo(8.25f, 3f)
                        horizontalLineTo(19f)
                        quadToRelative(0.83f, 0f, 1.41f, 0.59f)
                        reflectiveQuadTo(21f, 5f)
                        verticalLineTo(16f)
                        quadToRelative(0f, 0.5f, -0.31f, 0.75f)
                        reflectiveQuadTo(20f, 17f)
                        close()
                    }
                }
                .build()
        return requireNotNull(_ad_off)
    }

private var _ad_off: ImageVector? = null
