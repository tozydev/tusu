package vn.id.tozydev.tusu.data.db.entry

import kotlin.uuid.Uuid
import vn.id.tozydev.tusu.core.text.foldDiacritics
import vn.id.tozydev.tusu.data.db.TransactionScope
import vn.id.tozydev.tusu.data.db.TusuDatabase

/**
 * Rewrites the `entries_fts` rows of [entryIds] from the current entry text and label names. Ids
 * without an entry just lose their row. Trashed entries stay indexed, so restoring needs no work.
 */
context(_: TransactionScope)
suspend fun TusuDatabase.reindex(entryIds: Collection<Uuid>) {
    if (entryIds.isEmpty()) return
    val ids = entryIds.distinct()
    val dao = entryDao()
    dao.deleteSearchRows(ids)
    val labelNames = dao.labelNames(ids).groupBy({ it.entryId }, { it.name })
    dao.insertSearchRows(
        dao.findAll(ids).map { entry ->
            EntryFtsEntity(
                rowId = null,
                entryId = entry.id,
                textSearch = entry.textSearch,
                // One name per line, so that names with spaces stay recognisable.
                labelNames = foldDiacritics(labelNames[entry.id].orEmpty().joinToString("\n")),
            )
        },
    )
}
