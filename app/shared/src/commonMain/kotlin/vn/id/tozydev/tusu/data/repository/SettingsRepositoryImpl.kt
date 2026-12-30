package vn.id.tozydev.tusu.data.repository

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import vn.id.tozydev.tusu.domain.model.AppSettings
import vn.id.tozydev.tusu.domain.repository.SettingsRepository

@ContributesBinding(AppScope::class)
@SingleIn(AppScope::class)
@Inject
class SettingsRepositoryImpl : SettingsRepository {
    override val settings: Flow<AppSettings> = flowOf(AppSettings())
}
