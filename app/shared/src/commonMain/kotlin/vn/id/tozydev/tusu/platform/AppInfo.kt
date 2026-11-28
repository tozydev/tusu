package vn.id.tozydev.tusu.platform

/** Facts about the installed app shown in Settings → About. */
interface AppInfo {
    /** CalVer version, for example `2026.11.0`. */
    val versionName: String
}
