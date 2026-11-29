package vn.id.tozydev.tusu.ui.feature.timeline.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.timeline_more_photos
import vn.id.tozydev.tusu.ui.component.MediaThumbnail
import vn.id.tozydev.tusu.ui.component.MediaUi
import vn.id.tozydev.tusu.ui.theme.AppTheme

private val GridGap = 4.dp
private val Outer = 20.dp
private val Inner = 6.dp
private val MosaicHeight = 168.dp
private const val DefaultRatio = 4f / 3f
private const val MinRatio = 0.75f
private const val MaxRatio = 1.6f
private const val MosaicCells = 3

/** How the feed lays out an entry's photos. */
sealed interface PhotoGridLayout {
    data object Single : PhotoGridLayout

    data object Pair : PhotoGridLayout

    /** One large photo on the left and two stacked on the right; the last counts [hidden]. */
    data class Mosaic(val hidden: Int) : PhotoGridLayout
}

internal fun photoGridLayout(count: Int): PhotoGridLayout? =
    when {
        count <= 0 -> null
        count == 1 -> PhotoGridLayout.Single
        count == 2 -> PhotoGridLayout.Pair
        else -> PhotoGridLayout.Mosaic(hidden = count - MosaicCells)
    }

/**
 * Aspect ratio of a lone photo from its size, clamped so a panorama or a tall shot stays usable.
 */
internal fun singlePhotoAspectRatio(width: Int?, height: Int?): Float =
    if (width != null && height != null && width > 0 && height > 0) {
        (width.toFloat() / height).coerceIn(MinRatio, MaxRatio)
    } else {
        DefaultRatio
    }

/**
 * The photos of one entry as the design's mosaic: the outer corners of the group are round and the
 * inner ones tight. [outer] matches the card the grid sits in.
 */
@Composable
fun TimelinePhotoGrid(photos: List<MediaUi>, modifier: Modifier = Modifier, outer: Dp = Outer) {
    when (val layout = photoGridLayout(photos.size)) {
        null -> Unit
        PhotoGridLayout.Single -> {
            val photo = photos.first()
            PhotoTile(
                photo = photo,
                shape = RoundedCornerShape(outer),
                modifier = modifier.fillMaxWidth(),
                aspectRatio = singlePhotoAspectRatio(photo.width, photo.height),
            )
        }
        PhotoGridLayout.Pair ->
            Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(GridGap)) {
                PhotoTile(photos[0], corners(outer, Inner, Inner, outer), Modifier.weight(1f))
                PhotoTile(photos[1], corners(Inner, outer, outer, Inner), Modifier.weight(1f))
            }
        is PhotoGridLayout.Mosaic -> Mosaic(photos, layout.hidden, outer, modifier)
    }
}

@Composable
private fun Mosaic(photos: List<MediaUi>, hidden: Int, outer: Dp, modifier: Modifier) {
    Row(
        modifier.fillMaxWidth().height(MosaicHeight),
        horizontalArrangement = Arrangement.spacedBy(GridGap),
    ) {
        PhotoTile(
            photo = photos[0],
            shape = corners(outer, Inner, Inner, outer),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            aspectRatio = null,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GridGap)) {
            PhotoTile(
                photo = photos[1],
                shape = corners(Inner, outer, Inner, Inner),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                aspectRatio = null,
            )
            val lastShape = corners(Inner, Inner, outer, Inner)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                PhotoTile(photos[2], lastShape, Modifier.matchParentSize(), aspectRatio = null)
                if (hidden > 0) OverflowScrim(hidden, lastShape, Modifier.matchParentSize())
            }
        }
    }
}

/** Corners in reading order: top start, top end, bottom end, bottom start. */
private fun corners(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): Shape =
    RoundedCornerShape(topStart, topEnd, bottomEnd, bottomStart)

@Composable
private fun PhotoTile(
    photo: MediaUi,
    shape: Shape,
    modifier: Modifier = Modifier,
    aspectRatio: Float? = 1f,
) {
    MediaThumbnail(
        model = photo.path,
        type = MediaType.PHOTO,
        status = photo.status,
        shape = shape,
        modifier = modifier,
        // Mosaic cells take their size from the row, so they pass no ratio.
        aspectRatio = aspectRatio,
    )
}

@Composable
private fun OverflowScrim(count: Int, shape: Shape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clip(shape).background(Color.Black.copy(alpha = 0.42f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(Res.string.timeline_more_photos, count),
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.padding(4.dp),
        )
    }
}

@Preview
@Composable
private fun TimelinePhotoGridOnePreview() {
    AppTheme { TimelinePhotoGrid(photos = samplePhotos(1)) }
}

@Preview
@Composable
private fun TimelinePhotoGridTwoPreview() {
    AppTheme { TimelinePhotoGrid(photos = samplePhotos(2)) }
}

@Preview
@Composable
private fun TimelinePhotoGridSevenPreview() {
    AppTheme { TimelinePhotoGrid(photos = samplePhotos(7)) }
}
