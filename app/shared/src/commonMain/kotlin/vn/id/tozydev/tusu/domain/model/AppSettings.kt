package vn.id.tozydev.tusu.domain.model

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

enum class ThemeColor {
    Tusu,
}
