package vn.id.tozydev.tusu.di

import dev.zacsweers.metrox.android.MetroAppComponentProviders
import vn.id.tozydev.tusu.platform.CurrentActivity

interface BaseAndroidAppGraph : AppGraph, MetroAppComponentProviders {
    /** The activity on screen; [MainActivity] attaches itself while it exists. */
    val currentActivity: CurrentActivity
}
