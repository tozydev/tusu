package vn.id.tozydev.tusu.data.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import vn.id.tozydev.tusu.domain.repository.EntryRepository

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class EntryRepositoryImpl : EntryRepository
