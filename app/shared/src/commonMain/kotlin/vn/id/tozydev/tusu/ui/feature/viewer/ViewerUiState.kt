package vn.id.tozydev.tusu.ui.feature.viewer

import androidx.compose.runtime.Immutable
import vn.id.tozydev.tusu.domain.model.Entry
import vn.id.tozydev.tusu.ui.component.media.MediaUi

/** Photos of one entry in album order; [isLoading] stays true until the first load arrives. */
@Immutable
data class ViewerUiState(
    val isLoading: Boolean = true,
    val photos: List<MediaUi> = emptyList(),
    /** The entry the photos belong to, for the day and time on top; null until it loads. */
    val entry: Entry? = null,
)
