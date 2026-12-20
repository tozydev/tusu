package vn.id.tozydev.tusu.domain.model

import androidx.compose.ui.graphics.Color

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val themeColor: ThemeColor = ThemeColor.Tusu,
    val isOnboardingCompleted: Boolean = false,
)

enum class ThemeMode {
    System,
    Light,
    Dark,
}

enum class ThemeColor(val seedColor: Color) {
    Tusu(Color(0xFF3A9338)),
}
