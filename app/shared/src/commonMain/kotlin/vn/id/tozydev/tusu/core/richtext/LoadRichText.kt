package vn.id.tozydev.tusu.core.richtext

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import com.mohamedrejeb.richeditor.annotation.ExperimentalRichTextApi
import com.mohamedrejeb.richeditor.json.MalformedRichTextJsonException
import com.mohamedrejeb.richeditor.json.UnsupportedRichTextJsonVersionException
import com.mohamedrejeb.richeditor.json.setJson
import com.mohamedrejeb.richeditor.model.RichTextState
import io.github.oshai.kotlinlogging.KotlinLogging
import vn.id.tozydev.tusu.domain.error.RichTextError

private val logger = KotlinLogging.logger {}

/** Replaces the editor content with a stored body; on failure the editor is left as it was. */
@OptIn(ExperimentalRichTextApi::class)
fun RichTextState.load(json: String): Result<Unit, RichTextError> =
    try {
        setJson(json)
        Ok(Unit)
    } catch (_: UnsupportedRichTextJsonVersionException) {
        Err(RichTextError.UnsupportedVersion)
    } catch (_: MalformedRichTextJsonException) {
        // The exception message can quote the body, so it is not logged.
        logger.error { "Stored rich text is malformed" }
        Err(RichTextError.Malformed)
    }
