package vn.id.tozydev.tusu.text

import com.mohamedrejeb.richeditor.json.CURRENT_JSON_SCHEMA_VERSION
import com.mohamedrejeb.richeditor.json.MalformedRichTextJsonException
import com.mohamedrejeb.richeditor.json.UnsupportedRichTextJsonVersionException
import com.mohamedrejeb.richeditor.json.setJson
import com.mohamedrejeb.richeditor.model.RichTextState
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.error.RichTextError

/** Markdown of an entry body stored as Compose Rich Editor JSON; only the ZIP export uses it. */
fun richTextToMarkdown(bodyJson: String): Outcome<String, RichTextError> {
    if (bodyJson.isBlank()) return Outcome.Success("")
    return try {
        Outcome.Success(RichTextState().setJson(bodyJson).toMarkdown().trim())
    } catch (e: MalformedRichTextJsonException) {
        Outcome.Failure(RichTextError.MalformedJson)
    } catch (e: UnsupportedRichTextJsonVersionException) {
        Outcome.Failure(
            RichTextError.UnsupportedVersion(
                found = e.documentVersion,
                supported = CURRENT_JSON_SCHEMA_VERSION,
            ),
        )
    }
}
