package vn.id.tozydev.tusu.ui.feature.settings.component

import org.jetbrains.compose.resources.StringResource
import vn.id.tozydev.tusu.domain.model.AppLanguage
import vn.id.tozydev.tusu.domain.model.DateFormat
import vn.id.tozydev.tusu.domain.model.LocationMode
import vn.id.tozydev.tusu.domain.model.MediaQuality
import vn.id.tozydev.tusu.domain.model.ThemeMode
import vn.id.tozydev.tusu.domain.model.TimeFormat
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.date_format_dmy
import vn.id.tozydev.tusu.generated.resources.date_format_mdy
import vn.id.tozydev.tusu.generated.resources.date_format_ymd
import vn.id.tozydev.tusu.generated.resources.language_english
import vn.id.tozydev.tusu.generated.resources.language_system
import vn.id.tozydev.tusu.generated.resources.language_vietnamese
import vn.id.tozydev.tusu.generated.resources.location_mode_always
import vn.id.tozydev.tusu.generated.resources.location_mode_always_description
import vn.id.tozydev.tusu.generated.resources.location_mode_off
import vn.id.tozydev.tusu.generated.resources.location_mode_off_description
import vn.id.tozydev.tusu.generated.resources.location_mode_suggest
import vn.id.tozydev.tusu.generated.resources.location_mode_suggest_description
import vn.id.tozydev.tusu.generated.resources.media_quality_balanced
import vn.id.tozydev.tusu.generated.resources.media_quality_balanced_description
import vn.id.tozydev.tusu.generated.resources.media_quality_compact
import vn.id.tozydev.tusu.generated.resources.media_quality_compact_description
import vn.id.tozydev.tusu.generated.resources.media_quality_high
import vn.id.tozydev.tusu.generated.resources.media_quality_high_description
import vn.id.tozydev.tusu.generated.resources.theme_mode_dark
import vn.id.tozydev.tusu.generated.resources.theme_mode_light
import vn.id.tozydev.tusu.generated.resources.theme_mode_system
import vn.id.tozydev.tusu.generated.resources.time_format_12
import vn.id.tozydev.tusu.generated.resources.time_format_24

// Display names of setting values; each `when` lists every case so a new value needs a name.

val ThemeMode.label: StringResource
    get() =
        when (this) {
            ThemeMode.SYSTEM -> Res.string.theme_mode_system
            ThemeMode.LIGHT -> Res.string.theme_mode_light
            ThemeMode.DARK -> Res.string.theme_mode_dark
        }

val AppLanguage.label: StringResource
    get() =
        when (this) {
            AppLanguage.SYSTEM -> Res.string.language_system
            AppLanguage.VIETNAMESE -> Res.string.language_vietnamese
            AppLanguage.ENGLISH -> Res.string.language_english
        }

val TimeFormat.label: StringResource
    get() =
        when (this) {
            TimeFormat.H24 -> Res.string.time_format_24
            TimeFormat.H12 -> Res.string.time_format_12
        }

val DateFormat.label: StringResource
    get() =
        when (this) {
            DateFormat.DAY_MONTH_YEAR -> Res.string.date_format_dmy
            DateFormat.MONTH_DAY_YEAR -> Res.string.date_format_mdy
            DateFormat.YEAR_MONTH_DAY -> Res.string.date_format_ymd
        }

val LocationMode.label: StringResource
    get() =
        when (this) {
            LocationMode.ALWAYS -> Res.string.location_mode_always
            LocationMode.SUGGEST -> Res.string.location_mode_suggest
            LocationMode.OFF -> Res.string.location_mode_off
        }

val LocationMode.description: StringResource
    get() =
        when (this) {
            LocationMode.ALWAYS -> Res.string.location_mode_always_description
            LocationMode.SUGGEST -> Res.string.location_mode_suggest_description
            LocationMode.OFF -> Res.string.location_mode_off_description
        }

val MediaQuality.label: StringResource
    get() =
        when (this) {
            MediaQuality.HIGH -> Res.string.media_quality_high
            MediaQuality.BALANCED -> Res.string.media_quality_balanced
            MediaQuality.COMPACT -> Res.string.media_quality_compact
        }

val MediaQuality.description: StringResource
    get() =
        when (this) {
            MediaQuality.HIGH -> Res.string.media_quality_high_description
            MediaQuality.BALANCED -> Res.string.media_quality_balanced_description
            MediaQuality.COMPACT -> Res.string.media_quality_compact_description
        }
