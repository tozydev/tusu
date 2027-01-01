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
public val money_off: ImageVector
    get() {
        if (_money_off != null) {
            return requireNotNull(_money_off)
        }
        _money_off =
            ImageVector.Builder(
                    name = "money_off",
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
                        moveTo(11f, 5.1f)
                        verticalLineTo(4f)
                        quadTo(11f, 3.57f, 11.29f, 3.29f)
                        reflectiveQuadTo(12f, 3f)
                        reflectiveQuadToRelative(0.71f, 0.29f)
                        reflectiveQuadTo(13f, 4f)
                        verticalLineTo(5.05f)
                        quadToRelative(0.75f, 0.15f, 1.41f, 0.54f)
                        reflectiveQuadToRelative(1.16f, 0.96f)
                        quadToRelative(0.28f, 0.35f, 0.24f, 0.76f)
                        quadTo(15.78f, 7.72f, 15.43f, 8f)
                        quadTo(15.08f, 8.27f, 14.66f, 8.24f)
                        reflectiveQuadTo(13.98f, 7.85f)
                        quadTo(13.63f, 7.43f, 13.13f, 7.19f)
                        reflectiveQuadTo(12.05f, 6.95f)
                        quadToRelative(-0.28f, 0f, -0.54f, 0.07f)
                        reflectiveQuadTo(11f, 7.22f)
                        quadTo(10.6f, 7.4f, 10.21f, 7.25f)
                        quadTo(9.83f, 7.1f, 9.65f, 6.7f)
                        reflectiveQuadTo(9.63f, 5.91f)
                        reflectiveQuadTo(10.18f, 5.35f)
                        quadToRelative(0.2f, -0.1f, 0.41f, -0.15f)
                        reflectiveQuadTo(11f, 5.1f)
                        close()
                        moveToRelative(8.1f, 16.8f)
                        lineTo(15.2f, 18f)
                        quadToRelative(-0.38f, 0.38f, -1.03f, 0.61f)
                        reflectiveQuadTo(13f, 18.9f)
                        verticalLineTo(20f)
                        quadToRelative(0f, 0.43f, -0.29f, 0.71f)
                        reflectiveQuadTo(12f, 21f)
                        reflectiveQuadTo(11.29f, 20.71f)
                        quadTo(11f, 20.43f, 11f, 20f)
                        verticalLineTo(18.85f)
                        quadTo(9.9f, 18.58f, 9.08f, 17.94f)
                        reflectiveQuadTo(7.75f, 16.35f)
                        quadTo(7.55f, 15.95f, 7.68f, 15.53f)
                        reflectiveQuadTo(8.2f, 14.9f)
                        quadTo(8.63f, 14.7f, 9.04f, 14.85f)
                        reflectiveQuadTo(9.68f, 15.4f)
                        quadToRelative(0.38f, 0.7f, 1.01f, 1.15f)
                        reflectiveQuadTo(12.2f, 17f)
                        quadToRelative(0.45f, 0f, 0.82f, -0.11f)
                        reflectiveQuadToRelative(0.72f, -0.34f)
                        lineTo(2.1f, 4.9f)
                        quadTo(1.83f, 4.63f, 1.83f, 4.2f)
                        reflectiveQuadTo(2.1f, 3.5f)
                        quadTo(2.38f, 3.22f, 2.8f, 3.22f)
                        reflectiveQuadTo(3.5f, 3.5f)
                        lineToRelative(17f, 17f)
                        quadToRelative(0.28f, 0.27f, 0.28f, 0.7f)
                        reflectiveQuadTo(20.5f, 21.9f)
                        quadToRelative(-0.27f, 0.28f, -0.7f, 0.28f)
                        reflectiveQuadTo(19.1f, 21.9f)
                        close()
                    }
                }
                .build()
        return requireNotNull(_money_off)
    }

private var _money_off: ImageVector? = null
