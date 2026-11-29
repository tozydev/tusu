package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.uuid.Uuid
import kotlinx.coroutines.Job

/** A recording a session started; [started] is set once the recorder runs. */
internal class ActiveRecording(val id: Uuid, val relativePath: String) {
    var startJob: Job? = null
    var levelsJob: Job? = null

    /** Written by [startJob] and read only after joining it. */
    var started = false
}
