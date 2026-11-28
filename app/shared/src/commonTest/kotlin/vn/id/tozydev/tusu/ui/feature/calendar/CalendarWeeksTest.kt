package vn.id.tozydev.tusu.ui.feature.calendar

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

class CalendarWeeksTest :
    FunSpec(
        {
            // November 2026 starts on a Sunday, so its first week holds one day.
            val november = YearMonth(2026, 11)

            test("weeks count from Monday, with the leading days of the month in week 0") {
                weekCount(november) shouldBe 6
                weekIndexOf(november, LocalDate(2026, 11, 1)) shouldBe 0
                weekIndexOf(november, LocalDate(2026, 11, 2)) shouldBe 1
                weekIndexOf(november, LocalDate(2026, 11, 30)) shouldBe 5
            }

            test("a date of another month falls back to the first week") {
                weekIndexOf(november, LocalDate(2026, 12, 3)) shouldBe 0
            }

            test("a jump to the current month selects today") {
                selectionAfterJump(november, today = LocalDate(2026, 11, 23)) shouldBe
                    LocalDate(2026, 11, 23)
            }

            test("a jump to another month selects its first day") {
                selectionAfterJump(YearMonth(2025, 2), today = LocalDate(2026, 11, 23)) shouldBe
                    LocalDate(2025, 2, 1)
            }
        },
    )
