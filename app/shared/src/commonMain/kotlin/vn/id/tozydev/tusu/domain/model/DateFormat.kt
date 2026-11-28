package vn.id.tozydev.tusu.domain.model

/** Order of day, month and year in numeric dates. */
enum class DateFormat {
    /** `28/11/2026` */
    DAY_MONTH_YEAR,
    /** `11/28/2026` */
    MONTH_DAY_YEAR,
    /** `2026-11-28` */
    YEAR_MONTH_DAY,
}
