package ai.calistir.engine.reply

/** One parsed line; [raw] is kept for the deck card. */
data class OrderLine(val variantId: String, val quantity: Double, val raw: String)

sealed interface ParseResult {
    val lines: List<OrderLine>

    data class Parsed(override val lines: List<OrderLine>) : ParseResult
    data class NeedsDeck(override val lines: List<OrderLine>, val reasons: List<String>) : ParseResult
}

/**
 * Multi-item order parser. Resolution is data: the caller supplies every
 * alias. Anything the parser cannot resolve or that collides goes to the deck
 * with a reason instead of a guess.
 */
class OrderParser(private val resolve: (alias: String) -> List<String>) {

    fun parse(text: String): ParseResult {
        val segments = text.lowercase()
            .split(SPLIT)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (segments.isEmpty()) return ParseResult.NeedsDeck(emptyList(), listOf("empty"))
        val lines = mutableListOf<OrderLine>()
        val reasons = mutableListOf<String>()
        segments.forEach { segment -> parseSegment(segment, lines, reasons) }
        return if (reasons.isEmpty()) {
            ParseResult.Parsed(lines)
        } else {
            ParseResult.NeedsDeck(lines, reasons)
        }
    }

    private fun parseSegment(segment: String, lines: MutableList<OrderLine>, reasons: MutableList<String>) {
        val words = segment.split(' ').filter { it.isNotEmpty() }
        var index = 0
        var quantity: Double? = null

        val first = words.firstOrNull()
        if (first != null) {
            quantity = numeral(first)
            if (quantity != null) index = 1
            while (index < words.size - 1 && words[index] in UNIT_WORDS) index += 1
            if (words.getOrNull(index) == "a" || words.getOrNull(index) == "an") {
                quantity = quantity ?: 1.0
                index += 1
            }
        }
        // Longest alias wins; units suffix (g, gram, grams) is dropped.
        var aliasLength = 0
        for (size in minOf(MAX_ALIAS_WORDS, words.size - index) downTo 1) {
            val candidate = words.subList(index, index + size).joinToString(" ")
            if (resolve(candidate).isNotEmpty()) {
                aliasLength = size
                break
            }
        }
        if (aliasLength == 0) {
            reasons += "unknown: ${words.drop(index).joinToString(" ").ifEmpty { segment }}"
            return
        }
        val alias = words.subList(index, index + aliasLength).joinToString(" ")
        val variantIds = resolve(alias)
        val qty = quantity ?: 1.0
        if (variantIds.size > 1) {
            reasons += "ambiguous: $alias (${variantIds.joinToString()})"
            return
        }
        if (qty <= 0) {
            reasons += "quantity: $alias"
            return
        }
        lines += OrderLine(variantIds.single(), qty, segment)
    }

    private fun numeral(word: String): Double? = when (word) {
        "a", "an", "one" -> 1.0
        "half" -> 0.5
        "couple", "two" -> 2.0
        "three" -> 3.0
        "four" -> 4.0
        "five" -> 5.0
        "ten" -> 10.0
        else -> word.removePrefix("x").toDoubleOrNull()
    }

    private companion object {
        val SPLIT = Regex("\\s+(?:and|plus)\\s+|,|\\+|&")
        const val MAX_ALIAS_WORDS = 3
        val UNIT_WORDS = setOf("of", "g", "gram", "grams", "unit", "units", "pack", "packs")
    }
}
