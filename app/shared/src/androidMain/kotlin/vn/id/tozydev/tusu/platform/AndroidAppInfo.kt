package vn.id.tozydev.tusu.platform

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class AndroidAppInfo(private val context: Context) : AppInfo {
    override val versionName: String by lazy {
        // The package always exists for the running app; versionName is only null when the
        // manifest leaves it out, which the build never does.
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
}
