package vn.id.tozydev.tusu.core.text

/**
 * Lowercases [text] and strips Latin diacritics, `đ` included, so that search and name comparison
 * ignore them. Precomposed (NFC) and decomposed (NFD) input fold to the same result.
 */
fun foldDiacritics(text: String): String =
    buildString(text.length) {
        for (char in text.lowercase()) {
            if (char !in COMBINING_MARKS) append(BASE_LETTERS[char] ?: char)
        }
    }

private val COMBINING_MARKS = '\u0300'..'\u036F'

// Kotlin has no common Unicode normalizer, so precomposed letters are mapped to their base here.
private val BASE_LETTERS: Map<Char, Char> =
    listOf(
            "a" to "àáâãäåāăąǎǟǡǻȁȃȧḁạảấầẩẫậắằẳẵặ",
            "b" to "ḃḅḇ",
            "c" to "çćĉċčḉ",
            "d" to "ďḋḍḏḑḓđ",
            "e" to "èéêëēĕėęěȅȇȩḕḗḙḛḝẹẻẽếềểễệ",
            "f" to "ḟ",
            "g" to "ĝğġģǧǵḡ",
            "h" to "ĥȟḣḥḧḩḫẖ",
            "i" to "ìíîïĩīĭįǐȉȋḭḯỉị",
            "j" to "ĵǰ",
            "k" to "ķǩḱḳḵ",
            "l" to "ĺļľḷḹḻḽ",
            "m" to "ḿṁṃ",
            "n" to "ñńņňǹṅṇṉṋ",
            "o" to "òóôõöōŏőơǒǫǭȍȏȫȭȯȱṍṏṑṓọỏốồổỗộớờởỡợ",
            "p" to "ṕṗ",
            "r" to "ŕŗřȑȓṙṛṝṟ",
            "s" to "śŝşšșṡṣṥṧṩ",
            "t" to "ţťțṫṭṯṱẗ",
            "u" to "ùúûüũūŭůűųưǔǖǘǚǜȕȗṳṵṷṹṻụủứừửữự",
            "v" to "ṽṿ",
            "w" to "ŵẁẃẅẇẉẘ",
            "x" to "ẋẍ",
            "y" to "ýÿŷȳẏẙỳỵỷỹ",
            "z" to "źżžẑẓẕ",
        )
        .flatMap { [base, letters] -> letters.map { it to base.single() } }
        .toMap()
