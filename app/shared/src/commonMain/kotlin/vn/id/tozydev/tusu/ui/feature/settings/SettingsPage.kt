package vn.id.tozydev.tusu.ui.feature.settings

import kotlinx.serialization.Serializable

/** A page opened from the main settings list. */
@Serializable
enum class SettingsPage {
    APPEARANCE,
    LANGUAGE_FORMAT,
    LOCATION,
    MEDIA,
    PRIVACY,
    DATA,
    ABOUT,
}
