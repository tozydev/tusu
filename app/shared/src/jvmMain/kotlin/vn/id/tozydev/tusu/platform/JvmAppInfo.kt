package vn.id.tozydev.tusu.platform

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

/** JVM is a build and test target, so it has no packaged version. */
@ContributesBinding(AppScope::class)
@Inject
class JvmAppInfo : AppInfo {
    override val versionName: String = "dev"
}
