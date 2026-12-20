package vn.id.tozydev.tusu.data.storage

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import vn.id.tozydev.tusu.domain.repository.MediaFileStore

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class MediaFileStoreImpl : MediaFileStore
