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

// Rich Editor writes the lowest version that holds a document: 2 adds code blocks; 3 adds tasks,
// quotes, dividers, tables, formulas and blocks inside list items.
private val SUPPORTED_VERSIONS = 1..3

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
    return blocks.flatMap { block -> readBlock(block, version) ?: return null }
}

/** Returns the lines of one block, or null when the block is malformed. */
private fun readBlock(element: JsonElement, version: Int): List<String>? {
    val block = element as? JsonObject ?: return null
    // Dividers, tables and formulas have no "text", and a newer block type may not have one either.
    if (version >= 3) {
        when (block.string("type")) {
            "divider" -> return emptyList()
            "table" -> return readTable(block)
            "math" -> return block.string("latex")?.let(::listOf)
            "paragraph",
            "heading",
            "list-item",
            "code-block" -> Unit
            else -> return listOfNotNull(block.string("text"))
        }
    }
    return block.string("text")?.let(::listOf)
}

/** One line per table row, header first. */
private fun readTable(table: JsonObject): List<String>? {
    val header = table["header"] ?: return null
    val rows = table["rows"] as? JsonArray ?: return null
    return (listOf(header) + rows).map { row ->
        val cells = row as? JsonArray ?: return null
        cells.map { (it as? JsonObject)?.string("text") ?: return null }.joinToString(" ")
    }
}

private fun JsonObject.string(key: String): String? =
    (get(key) as? JsonPrimitive)?.takeIf { it.isString }?.content
