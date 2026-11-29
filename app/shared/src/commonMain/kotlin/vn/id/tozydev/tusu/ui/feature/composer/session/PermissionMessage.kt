package vn.id.tozydev.tusu.ui.feature.composer.session

import vn.id.tozydev.tusu.domain.error.PermissionError
import vn.id.tozydev.tusu.generated.resources.Res
import vn.id.tozydev.tusu.generated.resources.action_open_settings
import vn.id.tozydev.tusu.ui.format.UiText
import vn.id.tozydev.tusu.ui.message.UiMessage
import vn.id.tozydev.tusu.ui.message.UiMessageAction

/** Only system settings can undo a permanent refusal, so that message links there. */
internal fun permissionMessage(
    text: UiText,
    error: PermissionError,
    openSettings: () -> Unit,
): UiMessage =
    if (error is PermissionError.DeniedPermanently) {
        UiMessage(text, UiMessageAction(UiText.of(Res.string.action_open_settings), openSettings))
    } else {
        UiMessage(text)
    }
