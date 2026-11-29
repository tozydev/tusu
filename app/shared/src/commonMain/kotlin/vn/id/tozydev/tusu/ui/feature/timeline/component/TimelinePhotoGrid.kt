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
import vn.id.tozydev.tusu.ui.component.media.MediaThumbnail
import vn.id.tozydev.tusu.ui.component.media.MediaUi
import vn.id.tozydev.tusu.ui.theme.AppTheme

private val GridGap = 4.dp
private val Outer = 20.dp
private val Inner = 6.dp
private val MosaicHeight = 168.dp
private val AlbumTopHeight = 150.dp
private val AlbumBottomHeight = 96.dp
private const val DefaultRatio = 4f / 3f
private const val MinRatio = 0.75f
private const val MaxRatio = 1.6f
private const val MosaicCells = 3
private const val AlbumCells = 5

/** How the feed lays out an entry's photos. */
sealed interface PhotoGridLayout {
    data object Single : PhotoGridLayout

    data object Pair : PhotoGridLayout

    /** One large photo on the left and two stacked on the right; the last counts [hidden]. */
    data class Mosaic(val hidden: Int) : PhotoGridLayout

    /** A wide photo and one more on top, three below; the last counts [hidden]. */
    data class Album(val hidden: Int) : PhotoGridLayout
}

/** [album] is for a card of photos alone, which has room for five of them. */
internal fun photoGridLayout(count: Int, album: Boolean = false): PhotoGridLayout? =
    when {
        count <= 0 -> null
        count == 1 -> PhotoGridLayout.Single
        count == 2 -> PhotoGridLayout.Pair
        album && count >= AlbumCells -> PhotoGridLayout.Album(hidden = count - AlbumCells)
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
 * The photos of one entry as the design's mosaic: the outer corners of the group follow the card
 * ([top] and [bottom]) and the inner ones are tight. [album] lays out a card of photos alone, where
 * a single photo gets a fixed [singleHeight] and five or more make an album.
 */
@Composable
fun TimelinePhotoGrid(
    photos: List<MediaUi>,
    modifier: Modifier = Modifier,
    top: Dp = Outer,
    bottom: Dp = Outer,
    album: Boolean = false,
    singleHeight: Dp? = null,
) {
    when (val layout = photoGridLayout(photos.size, album)) {
        null -> Unit
        PhotoGridLayout.Single -> {
            val photo = photos.first()
            val shape = corners(top, top, bottom, bottom)
            if (singleHeight != null) {
                PhotoTile(photo, shape, modifier.fillMaxWidth().height(singleHeight), null)
            } else {
                PhotoTile(
                    photo = photo,
                    shape = shape,
                    modifier = modifier.fillMaxWidth(),
                    aspectRatio = singlePhotoAspectRatio(photo.width, photo.height),
                )
            }
        }
        PhotoGridLayout.Pair ->
            Row(
                modifier.fillMaxWidth().height(MosaicHeight),
                horizontalArrangement = Arrangement.spacedBy(GridGap),
            ) {
                val cell = Modifier.weight(1f).fillMaxHeight()
                PhotoTile(photos[0], corners(top, Inner, Inner, bottom), cell, aspectRatio = null)
                PhotoTile(photos[1], corners(Inner, top, bottom, Inner), cell, aspectRatio = null)
            }
        is PhotoGridLayout.Mosaic -> Mosaic(photos, layout.hidden, top, bottom, modifier)
        is PhotoGridLayout.Album -> Album(photos, layout.hidden, top, bottom, modifier)
    }
}

@Composable
private fun Mosaic(photos: List<MediaUi>, hidden: Int, top: Dp, bottom: Dp, modifier: Modifier) {
    Row(
        modifier.fillMaxWidth().height(MosaicHeight),
        horizontalArrangement = Arrangement.spacedBy(GridGap),
    ) {
        PhotoTile(
            photo = photos[0],
            shape = corners(top, Inner, Inner, bottom),
            modifier = Modifier.weight(1f).fillMaxHeight(),
            aspectRatio = null,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GridGap)) {
            PhotoTile(
                photo = photos[1],
                shape = corners(Inner, top, Inner, Inner),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                aspectRatio = null,
            )
            CountedTile(
                photos[2],
                corners(Inner, Inner, bottom, Inner),
                hidden,
                Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Album(photos: List<MediaUi>, hidden: Int, top: Dp, bottom: Dp, modifier: Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GridGap)) {
        Row(
            Modifier.fillMaxWidth().height(AlbumTopHeight),
            horizontalArrangement = Arrangement.spacedBy(GridGap),
        ) {
            PhotoTile(
                photo = photos[0],
                shape = corners(top, Inner, Inner, Inner),
                modifier = Modifier.weight(2f).fillMaxHeight(),
                aspectRatio = null,
            )
            PhotoTile(
                photo = photos[1],
                shape = corners(Inner, top, Inner, Inner),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                aspectRatio = null,
            )
        }
        Row(
            Modifier.fillMaxWidth().height(AlbumBottomHeight),
            horizontalArrangement = Arrangement.spacedBy(GridGap),
        ) {
            PhotoTile(
                photo = photos[2],
                shape = corners(Inner, Inner, Inner, bottom),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                aspectRatio = null,
            )
            PhotoTile(
                photo = photos[3],
                shape = RoundedCornerShape(Inner),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                aspectRatio = null,
            )
            CountedTile(
                photos[4],
                corners(Inner, Inner, bottom, Inner),
                hidden,
                Modifier.weight(1f),
            )
        }
    }
}

/** A cell that may carry a "+N" scrim for the photos left out. */
@Composable
private fun CountedTile(photo: MediaUi, shape: Shape, hidden: Int, modifier: Modifier) {
    Box(modifier.fillMaxWidth().fillMaxHeight()) {
        PhotoTile(photo, shape, Modifier.matchParentSize(), aspectRatio = null)
        if (hidden > 0) OverflowScrim(hidden, shape, Modifier.matchParentSize())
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
        // Grid cells take their size from the rows, so they pass no ratio.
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

@Preview
@Composable
private fun TimelinePhotoGridAlbumPreview() {
    AppTheme { TimelinePhotoGrid(photos = samplePhotos(12), album = true) }
}
