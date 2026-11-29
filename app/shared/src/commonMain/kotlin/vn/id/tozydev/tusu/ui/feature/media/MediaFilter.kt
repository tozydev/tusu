package vn.id.tozydev.tusu.ui.feature.media

import vn.id.tozydev.tusu.domain.model.MediaType

/** Which kind of media the library shows; video joins once it is supported. */
enum class MediaFilter(val type: MediaType?) {
    ALL(null),
    PHOTO(MediaType.PHOTO),
    VOICE(MediaType.AUDIO),
}
