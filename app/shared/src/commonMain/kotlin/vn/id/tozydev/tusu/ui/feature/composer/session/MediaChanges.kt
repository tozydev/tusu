package vn.id.tozydev.tusu.ui.feature.composer.session

import kotlin.uuid.Uuid

/** The photos and voices one session added and removed, as they were when the session ended. */
internal class MediaChanges(val added: Set<Uuid>, val removed: Set<Uuid>)
