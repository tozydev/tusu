package vn.id.tozydev.tusu.ui.feature.trash

import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.ui.component.media.MediaUi

/** A trashed entry with the first photo as its thumbnail and the days it has left. */
data class TrashItem(val entry: Entry, val thumbnail: MediaUi?, val daysLeft: Int)
