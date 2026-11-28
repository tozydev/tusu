package vn.id.tozydev.tusu.text

/**
 * Ranges of [text] that match a word of [query], compared folded so `cong` marks `công`. Ranges are
 * sorted, never overlap, and cover the combining marks of a matched letter.
 */
fun highlightRanges(text: String, query: String): List<IntRange> {
    val tokens =
        query.foldDiacritics().split(WHITESPACE).filter { token ->
            token.any { it.isLetterOrDigit() }
        }
    if (tokens.isEmpty()) return emptyList()

    // folded[i] came from text[sources[i]]; marks that fold to nothing have no entry.
    val folded = StringBuilder(text.length)
    val sources = ArrayList<Int>(text.length)
    text.forEachIndexed { index, ch ->
        foldDiacriticChar(ch)?.let {
            folded.append(it)
            sources += index
        }
    }

    val found = mutableListOf<IntRange>()
    for (token in tokens) {
        var from = 0
        while (true) {
            val start = folded.indexOf(token, from)
            if (start < 0) break
            val end = start + token.length - 1
            found += sources[start]..lastSourceOf(text, sources[end])
            from = start + 1
        }
    }
    return merge(found)
}

/** Extends [index] over the combining marks that follow it in [text]. */
private fun lastSourceOf(text: String, index: Int): Int {
    var last = index
    while (last + 1 < text.length && text[last + 1].code in COMBINING_MARKS) last++
    return last
}

private fun merge(ranges: List<IntRange>): List<IntRange> {
    val merged = mutableListOf<IntRange>()
    for (range in ranges.sortedBy { it.first }) {
        val previous = merged.lastOrNull()
        if (previous != null && range.first <= previous.last + 1) {
            merged[merged.lastIndex] = previous.first..maxOf(previous.last, range.last)
        } else {
            merged += range
        }
    }
    return merged
}

private val COMBINING_MARKS = 0x0300..0x036F
private val WHITESPACE = Regex("\\s+")
