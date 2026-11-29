package vn.id.tozydev.tusu.ui.feature.viewer.component

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import kotlin.uuid.Uuid
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.MediaStatus
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.viewer_thumbnail
import vn.id.tozydev.tusu.ui.component.media.MediaUi
import vn.id.tozydev.tusu.ui.theme.AppTheme

private val ThumbSize = 48.dp

/**
 * A row of small thumbnails under the photo. The [current] one has a ring and rounds into a circle,
 * and the row keeps it in view; tapping a thumbnail calls [onSelect] with its index.
 */
@Composable
fun ViewerFilmstrip(
    photos: List<MediaUi>,
    current: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(current) { listState.animateScrollToItem((current - 2).coerceAtLeast(0)) }
    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        itemsIndexed(photos, key = { _, it -> it.id.toString() }) { index, photo ->
            Thumb(
                photo = photo,
                selected = index == current,
                label = stringResource(Res.string.viewer_thumbnail, index + 1, photos.size),
                onClick = { onSelect(index) },
            )
        }
    }
}

@Composable
private fun Thumb(photo: MediaUi, selected: Boolean, label: String, onClick: () -> Unit) {
    val corner by animateDpAsState(if (selected) 24.dp else 12.dp)
    val shape = RoundedCornerShape(corner)
    Box(
        Modifier.size(ThumbSize)
            .clip(shape)
            .background(ViewerSurface)
            .then(
                if (selected) Modifier.border(BorderStroke(3.dp, Color.White), shape) else Modifier,
            )
            .semantics {
                contentDescription = label
                this.selected = selected
            }
            .clickable(role = Role.Tab, onClick = onClick),
    ) {
        AsyncImage(
            model = photo.path,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(ThumbSize),
        )
    }
}

@Preview
@Composable
private fun ViewerFilmstripPreview() {
    AppTheme {
        Box(Modifier.background(ViewerBackground)) {
            ViewerFilmstrip(
                photos =
                    List(7) {
                        MediaUi(Uuid.random(), "", MediaType.PHOTO, MediaStatus.READY, null, null)
                    },
                current = 0,
                onSelect = {},
            )
        }
    }
}
