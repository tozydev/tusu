package vn.id.tozydev.tusu.domain.model

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** ARGB seed of the colour scheme; null follows the system wallpaper where supported. */
    val seedColor: Int? = null,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val timeFormat: TimeFormat = TimeFormat.H24,
    val dateFormat: DateFormat = DateFormat.DAY_MONTH_YEAR,
    val locationMode: LocationMode = LocationMode.ALWAYS,
    val mediaQuality: MediaQuality = MediaQuality.BALANCED,
    /** Keep the uncompressed file next to the compressed one. */
    val keepOriginalMedia: Boolean = false,
    val isReminderEnabled: Boolean = false,
    val isOnboardingCompleted: Boolean = false,
    /** Emojis picked lately, most recent first; see [withRecentEmoji]. */
    val recentEmojis: List<String> = emptyList(),
    /** Searches the user ran lately, most recent first; see [withRecentSearch]. */
    val recentSearches: List<String> = emptyList(),
)
