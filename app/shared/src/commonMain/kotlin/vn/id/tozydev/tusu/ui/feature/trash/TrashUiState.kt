package vn.id.tozydev.tusu.ui.feature.trash

data class TrashUiState(
    val isLoading: Boolean = true,
    /** Most recently deleted first. */
    val items: List<TrashItem> = emptyList(),
)
