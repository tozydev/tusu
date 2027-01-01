package vn.id.tozydev.tusu.core.designsystem.message

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.error.RichTextError
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.error_entry_files_not_deleted
import vn.id.tozydev.tusu.generated.resources.error_entry_invalid_time_zone
import vn.id.tozydev.tusu.generated.resources.error_entry_label_not_found
import vn.id.tozydev.tusu.generated.resources.error_entry_not_found
import vn.id.tozydev.tusu.generated.resources.error_entry_storage_failed
import vn.id.tozydev.tusu.generated.resources.error_entry_unreadable_body
import vn.id.tozydev.tusu.generated.resources.error_rich_text_malformed
import vn.id.tozydev.tusu.generated.resources.error_rich_text_unsupported_version

@Composable
fun EntryError.message(): String =
    when (this) {
        EntryError.NotFound -> stringResource(Res.string.error_entry_not_found)
        EntryError.UnreadableBody -> stringResource(Res.string.error_entry_unreadable_body)
        EntryError.InvalidTimeZone -> stringResource(Res.string.error_entry_invalid_time_zone)
        EntryError.LabelNotFound -> stringResource(Res.string.error_entry_label_not_found)
        is EntryError.FilesNotDeleted ->
            stringResource(Res.string.error_entry_files_not_deleted, count)
        EntryError.StorageFailed -> stringResource(Res.string.error_entry_storage_failed)
    }

@Composable
fun RichTextError.message(): String =
    when (this) {
        RichTextError.Malformed -> stringResource(Res.string.error_rich_text_malformed)
        RichTextError.UnsupportedVersion ->
            stringResource(Res.string.error_rich_text_unsupported_version)
    }
