package vn.id.tozydev.tusu.domain.usecase

import com.mohamedrejeb.richeditor.json.toJson
import com.mohamedrejeb.richeditor.model.RichTextState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.first
import kotlinx.datetime.TimeZone
import vn.id.tozydev.tusu.data.db.withTestDatabase
import vn.id.tozydev.tusu.data.repository.EntryRepositoryImpl
import vn.id.tozydev.tusu.data.repository.FakeMediaFileStore
import vn.id.tozydev.tusu.data.repository.TestClock
import vn.id.tozydev.tusu.domain.error.Outcome
import vn.id.tozydev.tusu.domain.model.EntryDraft

private val T0 = Instant.parse("2026-11-01T00:00:00Z")

private fun draft(id: Uuid) =
    EntryDraft(
        id = id,
        body = RichTextState().apply { setText("Hello") }.toJson(),
        occurredAt = T0,
        timeZone = TimeZone.UTC,
    )

class PurgeExpiredTrashUseCaseTest :
    FunSpec(
        {
            test("entries trashed more than 30 days ago are deleted, newer ones stay") {
                withTestDatabase { db ->
                    val clock = TestClock(T0)
                    val repo = EntryRepositoryImpl(db, FakeMediaFileStore(), clock)
                    val expired = Uuid.random()
                    val kept = Uuid.random()
                    repo.save(draft(expired))
                    repo.save(draft(kept))
                    repo.moveToTrash(expired)
                    clock.instant = T0 + 2.days
                    repo.moveToTrash(kept)

                    clock.instant = T0 + 30.days + 1.minutes
                    PurgeExpiredTrashUseCase(repo, clock)() shouldBe Outcome.Success(1)

                    repo.observeEntry(expired).first() shouldBe null
                    repo.observeEntry(kept).first()?.isDeleted shouldBe true
                }
            }
        },
    )
