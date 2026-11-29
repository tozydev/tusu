package vn.id.tozydev.tusu.domain.model

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class RecentSearchesTest :
    FunSpec(
        {
            test("a search moves to the front, trimmed and without duplicates") {
                AppSettings(recentSearches = listOf("demo", "mẹ"))
                    .withRecentSearch("  Mẹ ")
                    .recentSearches shouldBe listOf("Mẹ", "demo")
            }

            test("a blank search is not remembered") {
                AppSettings(recentSearches = listOf("demo"))
                    .withRecentSearch("   ")
                    .recentSearches shouldBe listOf("demo")
            }

            test("the list keeps only the most recent searches") {
                val full = (1..MAX_RECENT_SEARCHES).map { "q$it" }
                val updated =
                    AppSettings(recentSearches = full).withRecentSearch("new").recentSearches

                updated.size shouldBe MAX_RECENT_SEARCHES
                updated.first() shouldBe "new"
                updated.last() shouldBe "q${MAX_RECENT_SEARCHES - 1}"
            }
        },
    )
