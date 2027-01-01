package vn.id.tozydev.tusu.domain.error

sealed interface SettingsError {
    data object StorageFailed : SettingsError
}
