package vn.id.tozydev.tusu.core.designsystem.theme

import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.materialkolor.material3.DynamicMaterialExpressiveTheme

@Composable
fun AppTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    seedColor: Color = TusuSeedColor,
    content: @Composable () -> Unit,
) {
    DynamicMaterialExpressiveTheme(
        seedColor = seedColor,
        motionScheme = MotionScheme.expressive(),
        isDark = isDark,
        animate = true,
        animationSpec = tween(durationMillis = 300),
        content = content,
    )
}
