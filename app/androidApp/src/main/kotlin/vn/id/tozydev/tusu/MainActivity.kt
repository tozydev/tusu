package vn.id.tozydev.tusu

import android.app.Activity
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.android.ActivityKey
import vn.id.tozydev.tusu.di.AndroidAppGraph
import vn.id.tozydev.tusu.ui.App

/** A FragmentActivity, because the biometric prompt of the app lock is a fragment. */
@ContributesIntoMap(AppScope::class, binding<Activity>())
@ActivityKey
class MainActivity(private val appGraph: AndroidAppGraph) : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        appGraph.currentActivity.attach(this)

        setContent { App(appGraph) }
    }

    override fun onDestroy() {
        appGraph.currentActivity.detach(this)
        super.onDestroy()
    }
}
