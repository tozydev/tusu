package vn.id.tozydev.tusu.data.db.migration

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import vn.id.tozydev.tusu.data.db.TusuDatabase
import vn.id.tozydev.tusu.data.db.TusuDatabaseConstructor

class MigrationTest : FunSpec() {
    init {
        lateinit var dir: Path
        lateinit var helper: MigrationTestHelper

        beforeTest {
            dir = tempdir("tusu-migration").toPath()
            helper = migrationHelper(dir.resolve("tusu.db"))
        }

        test("migration 1 to 2 keeps entries and adds derived text and search index") {
            helper.createDatabase(1).use { v1 ->
                v1.execSQL(
                    "insert into entries (id, body, emoji, occurred_at, timezone, " +
                        "local_date, created_at, updated_at, deleted_at) values " +
                        "('11111111-1111-4111-8111-111111111111', " +
                        "'{\"text\":\"Đà Lạt\"}', '🌄', 1000, " +
                        "'Asia/Ho_Chi_Minh', '2026-12-21', 1000, 1000, null)",
                )
                v1.execSQL(
                    "insert into entries (id, body, emoji, occurred_at, timezone, " +
                        "local_date, created_at, updated_at, deleted_at) values " +
                        "('22222222-2222-4222-8222-222222222222', 'Bãi học', null, " +
                        "2000, 'Asia/Ho_Chi_Minh', '2026-12-20', 2000, 2000, 3000)",
                )
            }

            helper.runMigrationsAndValidate(2, ALL_MIGRATIONS.toList()).use { v2 ->
                v2.prepare(
                        "select body, text_plain, text_search, emoji, deleted_at " +
                            "from entries order by occurred_at",
                    )
                    .use { stmt ->
                        stmt.step() shouldBe true
                        stmt.getText(0) shouldBe "{\"text\":\"Đà Lạt\"}"
                        stmt.getText(1) shouldBe ""
                        stmt.getText(2) shouldBe ""
                        stmt.getText(3) shouldBe "🌄"
                        stmt.isNull(4) shouldBe true

                        stmt.step() shouldBe true
                        stmt.getText(0) shouldBe "Bãi học"
                        stmt.getText(1) shouldBe ""
                        stmt.getText(2) shouldBe ""
                        stmt.isNull(3) shouldBe true
                        stmt.isNull(4) shouldBe false
                        stmt.step() shouldBe false
                    }

                // The FTS5 table is ready for the repository to index entries.
                v2.execSQL(
                    "insert into entries_fts (entry_id, text_search, label_names) " +
                        "values ('11111111-1111-4111-8111-111111111111', " +
                        "'da lat', 'ky niem')",
                )
                v2.prepare("select entry_id from entries_fts where entries_fts match 'da'").use {
                    stmt ->
                    stmt.step() shouldBe true
                    stmt.getText(0) shouldBe "11111111-1111-4111-8111-111111111111"
                }
            }
        }
    }
}

private fun migrationHelper(databasePath: Path) =
    MigrationTestHelper(
        schemaDirectoryPath = Path.of("schemas"),
        databasePath = databasePath,
        driver = BundledSQLiteDriver(),
        databaseClass = TusuDatabase::class,
        databaseFactory = TusuDatabaseConstructor::initialize,
    )
