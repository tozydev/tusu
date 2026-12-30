package vn.id.tozydev.tusu.data.db.entry

import com.github.michaelbull.result.Result
import com.github.michaelbull.result.map
import com.github.michaelbull.result.toResultOr
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import vn.id.tozydev.tusu.core.text.foldDiacritics
import vn.id.tozydev.tusu.domain.error.EntryError

data class DerivedText(val plain: String, val search: String)

// Rich Editor writes version 2 only for documents with a code block, and 1 otherwise.
private val SUPPORTED_VERSIONS = 1..2

/** Reads the text of each block of a Compose Rich Editor JSON [body], one block per line. */
fun deriveText(body: String): Result<DerivedText, EntryError> =
    readBlocks(body)
        .toResultOr { EntryError.UnreadableBody }
        .map { lines ->
            val plain = lines.joinToString("\n")
            DerivedText(plain, foldDiacritics(plain))
        }

private fun readBlocks(body: String): List<String>? {
    val root: JsonElement =
        try {
            Json.parseToJsonElement(body)
        } catch (_: SerializationException) {
            return null
        }
    val document = root as? JsonObject ?: return null
    val version = (document["v"] as? JsonPrimitive)?.intOrNull ?: return null
    if (version !in SUPPORTED_VERSIONS) return null
    val blocks = document["blocks"] as? JsonArray ?: return null
    return blocks.map { block ->
        val text = (block as? JsonObject)?.get("text") as? JsonPrimitive
        text?.takeIf { it.isString }?.content ?: return null
    }
}
