package vn.id.tozydev.tusu.data.repository

import androidx.paging.testing.asSnapshot
import androidx.room3.Room
import androidx.room3.useReaderConnection
import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.unwrap
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZoneContext
import kotlinx.io.Buffer
import kotlinx.io.files.Path
import kotlinx.io.writeString
import vn.id.tozydev.tusu.core.util.newUuid
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.TusuDatabaseConstructor
import vn.id.tozydev.tusu.data.db.buildTusuDatabase
import vn.id.tozydev.tusu.data.storage.MediaFileStoreImpl
import vn.id.tozydev.tusu.domain.error.EntryError
import vn.id.tozydev.tusu.domain.error.LabelError
import vn.id.tozydev.tusu.domain.model.EntryDraft
import vn.id.tozydev.tusu.domain.model.LabelSelection
import vn.id.tozydev.tusu.domain.model.MediaImport

private class MutableClock(var time: Instant) : Clock {
    override fun now(): Instant = time
}

private class Journal(mediaDir: File) {
    val clock = MutableClock(Instant.parse("2026-12-31T20:00:00Z"))
    val timeZoneContext = TimeZoneContext.System
    val database: TusuDatabase =
        buildTusuDatabase(
            Room.inMemoryDatabaseBuilder<TusuDatabase>(
                factory = TusuDatabaseConstructor::initialize,
            ),
        )
    private val fileStore = MediaFileStoreImpl(Path(mediaDir.absolutePath), clock)
    val entries = EntryRepositoryImpl(database, fileStore, clock, timeZoneContext)
    val labels = LabelRepositoryImpl(database, clock)
    val media = MediaRepositoryImpl(database, fileStore, clock)

    suspend fun save(id: Uuid = clock.newUuid(), text: String = "Đà Lạt"): Uuid {
        val body = """{"v":1,"blocks":[{"type":"paragraph","text":"$text","spans":[]}]}"""
        entries.save(EntryDraft(id, body, "🌄", clock.time, "Asia/Ho_Chi_Minh")) shouldBe Ok(Unit)
        return id
    }

    suspend fun entry(id: Uuid) = entries.observe(id).first()

    /** The `entries_fts` rows as "text|label names". */
    suspend fun searchRows(): List<String> = database.useReaderConnection { connection ->
        connection.usePrepared("select text_search, label_names from entries_fts") { row ->
            buildList { while (row.step()) add("${row.getText(0)}|${row.getText(1)}") }
        }
    }
}

class JournalRepositoryTest : FunSpec() {
    init {
        lateinit var mediaDir: File
        lateinit var journal: Journal

        beforeTest {
            mediaDir = tempdir("tusu-media")
            journal = Journal(mediaDir)
        }
        afterTest { journal.database.close() }

        fun mediaFiles() = mediaDir.walk().filter { it.isFile }.toList()

        fun photo() =
            MediaImport("Ảnh.JPG", null) { Buffer().apply { writeString("original bytes") } }

        test("saving indexes the text once and keeps the local date of the entry's zone") {
            val id = journal.save(text = "Bài học")
            journal.save(id, text = "Đà Lạt")

            journal.searchRows() shouldContainExactly listOf("da lat|")
            journal.entry(id)?.localDate shouldBe LocalDate(2027, 1, 1)
        }

        test("an unreadable body leaves the saved entry untouched") {
            val id = journal.save()

            journal.entries.save(
                EntryDraft(id, "not json", null, journal.clock.time, "Asia/Ho_Chi_Minh"),
            ) shouldBe Err(EntryError.UnreadableBody)

            journal.entry(id)?.textPlain shouldBe "Đà Lạt"
        }

        test("renaming and deleting a label rewrites the search index") {
            val id = journal.save()
            val label = journal.labels.createLabel("Kỷ niệm", null).unwrap()
            journal.entries.setLabels(id, listOf(label)) shouldBe Ok(Unit)
            journal.searchRows() shouldContainExactly listOf("da lat|ky niem")

            journal.labels.renameLabel(label, "Du lịch") shouldBe Ok(Unit)
            journal.searchRows() shouldContainExactly listOf("da lat|du lich")

            journal.labels.deleteLabel(label) shouldBe Ok(Unit)
            journal.searchRows() shouldContainExactly listOf("da lat|")
            journal.entry(id)?.labels?.shouldBeEmpty()
        }

        test("label names are unique ignoring case and diacritics") {
            journal.labels.createLabel("Đi chơi", null).unwrap()

            journal.labels.createLabel(" DI CHOI ", null) shouldBe Err(LabelError.DuplicateName)
        }

        test("a single selection group keeps the last label and deleting it ungroups labels") {
            val id = journal.save()
            val group = journal.labels.createGroup("Tâm trạng", 0, LabelSelection.Single).unwrap()
            val happy = journal.labels.createLabel("Vui", group).unwrap()
            val sad = journal.labels.createLabel("Buồn", group).unwrap()

            journal.entries.setLabels(id, listOf(happy))
            journal.entries.setLabels(id, listOf(happy, sad))
            journal.entry(id)?.labels?.map { it.id } shouldBe listOf(sad)

            journal.labels.deleteGroup(group) shouldBe Ok(Unit)
            journal.entry(id)?.labels?.map { it.groupId } shouldBe listOf(null)
        }

        test("trashing twice keeps the first timestamp and restoring brings the entry back") {
            val id = journal.save()
            val trashedAt = journal.clock.time
            journal.entries.trash(id)
            journal.clock.time += 1.days
            journal.entries.trash(id)

            journal.entries.observeTrash().first().single().deletedAt shouldBe trashedAt
            journal.entries.timeline().asSnapshot().shouldBeEmpty()

            journal.entries.restore(id) shouldBe Ok(Unit)
            journal.entries.timeline().asSnapshot().map { it.id } shouldBe listOf(id)
        }

        test("removed media is hidden but its file stays") {
            val id = journal.save()
            val mediaId = journal.media.add(id, photo()).unwrap()
            val added = checkNotNull(journal.entry(id)).media.single()
            File(mediaDir, added.localPath).readText() shouldBe "original bytes"
            // Sharded on the random tail of the id, not on its timestamp.
            val [first, second, file] = added.localPath.split("/")
            file.substringBefore(".").takeLast(4) shouldBe first + second
            added.mimeType shouldBe "image/jpeg"
            added.fileSize shouldBe 14L

            journal.media.remove(mediaId) shouldBe Ok(Unit)

            journal.entry(id)?.media?.shouldBeEmpty()
            mediaFiles().size shouldBe 1
        }

        test("purging deletes rows, files and index rows of entries trashed for 30 days") {
            val expired = journal.save()
            journal.media.add(expired, photo()).unwrap()
            journal.entries.trash(expired)
            journal.clock.time += 1.days
            val recent = journal.save(text = "Huế")
            journal.entries.trash(recent)
            journal.clock.time += 29.days

            journal.entries.purgeExpired() shouldBe Ok(1)

            journal.entries.observeTrash().first().map { it.id } shouldBe listOf(recent)
            journal.searchRows() shouldContainExactly listOf("hue|")
            mediaFiles().shouldBeEmpty()
        }
    }
}
