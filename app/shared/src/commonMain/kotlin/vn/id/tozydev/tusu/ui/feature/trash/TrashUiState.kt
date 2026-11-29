package vn.id.tozydev.tusu.ui.feature.trash

import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.ui.component.media.MediaUi

data class TrashUiState(
    val isLoading: Boolean = true,
    /** Most recently deleted first. */
    val items: List<TrashItem> = emptyList(),
)

/** A trashed entry with the first photo as its thumbnail and the days it has left. */
data class TrashItem(val entry: Entry, val thumbnail: MediaUi?, val daysLeft: Int)
