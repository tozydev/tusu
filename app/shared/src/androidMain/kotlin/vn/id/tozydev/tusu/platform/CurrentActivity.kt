package vn.id.tozydev.tusu.platform

import androidx.fragment.app.FragmentActivity
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.lang.ref.WeakReference

/**
 * The activity on screen, for APIs that need one, such as the biometric prompt. The reference is
 * weak so a destroyed activity is never kept alive.
 */
@SingleIn(AppScope::class)
@Inject
class CurrentActivity {
    private var reference: WeakReference<FragmentActivity>? = null

    val activity: FragmentActivity?
        get() = reference?.get()

    fun attach(activity: FragmentActivity) {
        reference = WeakReference(activity)
    }

    fun detach(activity: FragmentActivity) {
        if (reference?.get() === activity) reference = null
    }
}
