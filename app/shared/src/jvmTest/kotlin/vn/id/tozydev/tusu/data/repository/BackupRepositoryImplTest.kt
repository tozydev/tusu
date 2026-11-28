package vn.id.tozydev.tusu.data.repository

import com.mohamedrejeb.richeditor.json.toJson
import com.mohamedrejeb.richeditor.model.RichTextState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import java.nio.file.Files
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import kotlinx.io.Buffer
import kotlinx.io.RawSource
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readByteArray
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.label.LabelEntity
import vn.id.tozydev.tusu.data.db.label.LabelGroupEntity
import vn.id.tozydev.tusu.data.db.media.toDomain
import vn.id.tozydev.tusu.data.db.place.PlaceEntity
import vn.id.tozydev.tusu.data.db.withTestDatabase
import vn.id.tozydev.tusu.data.media.MediaStore
import vn.id.tozydev.tusu.domain.error.BackupError
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.BackupSummary
import vn.id.tozydev.tusu.domain.model.EntryDraft
import vn.id.tozydev.tusu.domain.model.EntryLocation
import vn.id.tozydev.tusu.domain.model.LabelSelection
import vn.id.tozydev.tusu.domain.model.MediaType
import vn.id.tozydev.tusu.platform.JavaZipArchiver
import vn.id.tozydev.tusu.platform.JvmAppInfo

private val T0 = Instant.parse("2026-11-01T03:00:00Z")
private val HCM = TimeZone.of("Asia/Ho_Chi_Minh")

private fun body(text: String) = RichTextState().apply { setText(text) }.toJson()

private fun bytesOf(text: String): RawSource = Buffer().also { it.write(text.encodeToByteArray()) }

/** A database and a media folder of its own, both thrown away after [block]. */
private suspend fun withSide(
    block: suspend (TusuDatabase, MediaStore, BackupRepositoryImpl) -> Unit,
) {
    val dir = Files.createTempDirectory("tusu-backup-test").toFile()
    try {
        withTestDatabase { db ->
            val files = MediaStore(Path(dir.absolutePath))
            val repo =
                BackupRepositoryImpl(db, files, JavaZipArchiver(), TestClock(T0), JvmAppInfo())
            block(db, files, repo)
        }
    } finally {
        dir.deleteRecursively()
    }
}

/**
 * Fills [db] with one of everything: a labelled entry with a photo and a voice note, a trashed
 * entry and a place.
 */
private suspend fun seed(db: TusuDatabase, files: MediaStore): Uuid {
    val entries = EntryRepositoryImpl(db, files, TestClock(T0))
    val media = MediaRepositoryImpl(db, files, TestClock(T0))
    val group = Uuid.random()
    val label = Uuid.random()
    db.labelDao()
        .upsertGroup(
            LabelGroupEntity(
                group,
                "Người",
                0xFF1E88E5.toInt(),
                LabelSelection.MULTI,
                true,
                false,
                0,
                T0,
                null,
            ),
        )
    db.labelDao().upsertLabel(LabelEntity(label, group, "Mẹ", false, false, 0, T0, null))
    val entry = Uuid.random()
    entries.save(
        EntryDraft(
            id = entry,
            body = body("Đi dạo công viên với mẹ"),
            emoji = "🌿",
            occurredAt = T0,
            timeZone = HCM,
            location = EntryLocation(name = "Công viên", address = "Quận 3", coordinates = null),
        ),
    )
    entries.setLabels(entry, setOf(label))
    val photoPath = files.newRelativePath(Uuid.random(), "jpg")
    files.write(photoPath, bytesOf("photo-bytes"))
    media.add(
        mediaRow(Uuid.random(), entry, type = MediaType.PHOTO)
            .copy(localPath = photoPath)
            .toDomain(),
    )
    val voicePath = files.newRelativePath(Uuid.random(), "m4a")
    files.write(voicePath, bytesOf("voice-bytes"))
    media.add(
        mediaRow(Uuid.random(), entry, type = MediaType.AUDIO, position = 1)
            .copy(localPath = voicePath, waveform = listOf(0.1f, 0.5f))
            .toDomain(),
    )
    val trashed = Uuid.random()
    entries.save(
        EntryDraft(id = trashed, body = body("Bỏ"), occurredAt = T0 + 1.hours, timeZone = HCM),
    )
    entries.moveToTrash(trashed)
    db.placeDao().upsert(PlaceEntity(Uuid.random(), "Nhà", null, 10.0, 106.0, 0, T0, null))
    return entry
}

private suspend fun TusuDatabase.snapshot() =
    listOf(
        entryDao().getAll().sortedBy { it.id.toString() },
        mediaDao().getAll().sortedBy { it.id.toString() },
        labelDao().getAllGroups().sortedBy { it.id.toString() },
        labelDao().getAllLabels().sortedBy { it.id.toString() },
        labelDao().getAllEntryLabels().sortedBy { it.entryId.toString() + it.labelId },
        placeDao().getAll().sortedBy { it.id.toString() },
    )

private suspend fun zipOf(vararg files: Pair<String, String>): Buffer {
    val buffer = Buffer()
    JavaZipArchiver().write(buffer) {
        files.forEach { (name, text) -> add(name, text.encodeToByteArray()) }
    }
    return buffer
}

class BackupRepositoryImplTest :
    FunSpec(
        {
            test("export then import into an empty app gives the same rows and files") {
                withSide { sourceDb, sourceFiles, source ->
                    seed(sourceDb, sourceFiles)
                    val archive = Buffer()
                    source.exportTo(archive) shouldBe
                        Outcome.Success(BackupSummary(entries = 2, media = 2))

                    withSide { targetDb, targetFiles, target ->
                        target.importFrom(archive) shouldBe
                            Outcome.Success(BackupSummary(entries = 2, media = 2))

                        targetDb.snapshot() shouldBe sourceDb.snapshot()
                        for (row in sourceDb.mediaDao().getAll()) {
                            val expected = sourceFiles.read(row.localPath)
                            targetFiles.read(row.localPath) shouldBe expected
                        }
                    }
                }
            }

            test("imported entries can be searched") {
                withSide { sourceDb, sourceFiles, source ->
                    seed(sourceDb, sourceFiles)
                    val archive = Buffer()
                    source.exportTo(archive)

                    withSide { targetDb, targetFiles, target ->
                        target.importFrom(archive)
                        targetDb.entryDao().searchEntryIds("\"cong\"*").first().size shouldBe 1
                    }
                }
            }

            test("the archive holds the data, one Markdown file per live entry and the media") {
                withSide { db, files, repo ->
                    val entry = seed(db, files)
                    val archive = Buffer()
                    repo.exportTo(archive)

                    val names = mutableListOf<String>()
                    var markdown = ""
                    JavaZipArchiver().read(archive) { name, content ->
                        names += name
                        if (name.endsWith(".md"))
                            markdown = content.readByteArray().decodeToString()
                    }

                    names.first() shouldBe "tusu.json"
                    names.count { it.endsWith(".md") } shouldBe 1
                    names.count { it.startsWith("media/") } shouldBe 2
                    names shouldContain "entries/2026-11-01-$entry.md"
                    markdown shouldContain "Đi dạo công viên với mẹ"
                    markdown shouldContain "labels: [Mẹ]"
                }
            }

            test("importing twice changes nothing the second time") {
                withSide { sourceDb, sourceFiles, source ->
                    seed(sourceDb, sourceFiles)
                    val archive = Buffer()
                    source.exportTo(archive)
                    val copy = archive.copy()

                    withSide { targetDb, _, target ->
                        target.importFrom(archive)
                        val first = targetDb.snapshot()
                        target.importFrom(copy) shouldBe Outcome.Success(BackupSummary(0, 0))
                        targetDb.snapshot() shouldBe first
                    }
                }
            }

            test("a newer local row is kept and an older one is replaced") {
                withSide { sourceDb, sourceFiles, source ->
                    val entry = seed(sourceDb, sourceFiles)
                    val archive = Buffer()
                    source.exportTo(archive)

                    withSide { targetDb, targetFiles, target ->
                        target.importFrom(archive.copy())
                        val local = targetDb.entryDao().getById(entry)!!
                        targetDb
                            .entryDao()
                            .upsert(local.copy(emoji = "🎉", updatedAt = T0 + 5.hours))

                        target.importFrom(archive)

                        targetDb.entryDao().getById(entry)?.emoji shouldBe "🎉"
                    }
                }
            }

            test("media without a file in the archive are left out and counted") {
                val entry = Uuid.random().toString()
                val media = Uuid.random().toString()
                val json =
                    """
                    {"schemaVersion":1,"exportedAt":"2026-11-01T00:00:00Z","appVersion":"x",
                     "entries":[{"id":"$entry","body":"","textPlain":"","textSearch":"","occurredAt":"2026-11-01T00:00:00Z",
                       "timezone":"UTC","localDate":"2026-11-01","createdAt":"2026-11-01T00:00:00Z","updatedAt":"2026-11-01T00:00:00Z"}],
                     "media":[{"id":"$media","entryId":"$entry","type":"PHOTO","localPath":"ab/cd/x.jpg","position":0,
                       "status":"READY","updatedAt":"2026-11-01T00:00:00Z"}]}
                    """
                        .trimIndent()
                withSide { db, _, repo ->
                    repo.importFrom(zipOf("tusu.json" to json)) shouldBe
                        Outcome.Success(BackupSummary(entries = 1, media = 0, missingMedia = 1))
                    db.mediaDao().getAll() shouldBe emptyList()
                }
            }

            test("a file that is not a Tusu archive is reported") {
                withSide { _, _, repo ->
                    repo.importFrom(bytesOf("not a zip")) shouldBe
                        Outcome.Failure(BackupError.InvalidArchive)
                    repo.importFrom(zipOf("other.txt" to "x")) shouldBe
                        Outcome.Failure(BackupError.InvalidArchive)
                    repo.importFrom(zipOf("tusu.json" to "{oops")) shouldBe
                        Outcome.Failure(BackupError.InvalidArchive)
                }
            }

            test("an archive from a newer app is refused and changes nothing") {
                withSide { db, _, repo ->
                    val json =
                        """{"schemaVersion":99,"exportedAt":"2026-11-01T00:00:00Z","appVersion":"x"}"""
                    repo.importFrom(zipOf("tusu.json" to json)) shouldBe
                        Outcome.Failure(
                            BackupError.UnsupportedSchemaVersion(found = 99, supported = 1),
                        )
                    db.entryDao().getAll() shouldBe emptyList()
                }
            }

            test("an empty journal exports and imports") {
                withSide { _, _, source ->
                    val archive = Buffer()
                    source.exportTo(archive) shouldBe Outcome.Success(BackupSummary(0, 0))
                    withSide { _, _, target ->
                        target
                            .importFrom(archive)
                            .shouldBeInstanceOf<Outcome.Success<BackupSummary>>()
                    }
                }
            }
        },
    )

private fun MediaStore.read(path: String): String =
    SystemFileSystem.source(resolve(path)).buffered().use { it.readByteArray() }.decodeToString()
