package ai.calistir.engine.reply

/**
 * On-device voice model, deliberately small: bigrams from sent history plus
 * length and punctuation habits. Phase 15 may swap in a trained model behind
 * the same [VoiceProfile] shape.
 */
class VoiceProfile(history: List<String>) {

    val bigrams: Set<String>
    val averageWords: Double
    val usesLowercase: Boolean
    val usesPeriod: Boolean

    init {
        val cleaned = history.map { it.trim() }.filter { it.isNotEmpty() }
        averageWords = if (cleaned.isEmpty()) 4.0 else cleaned.sumOf { it.split(' ').size }.toDouble() / cleaned.size
        usesLowercase = cleaned.isNotEmpty() && cleaned.count { it.firstOrNull()?.isLowerCase() == true } >= cleaned.size / 2
        usesPeriod = cleaned.any { it.endsWith(".") }
        bigrams = cleaned.flatMap { line ->
            val words = line.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
            words.zipWithNext { a, b -> "$a $b" }
        }.toSet()
    }

    /** Applies the habits; truncates to the learned average length. */
    fun shape(text: String): String {
        val words = text.split(' ').filter { it.isNotBlank() }
        val limit = averageWords.roundToInt().coerceAtLeast(2)
        var out = words.take(limit).joinToString(" ")
        if (!usesPeriod) out = out.removeSuffix(".")
        if (usesLowercase) out = out.lowercase()
        return out
    }

    fun has(phrase: String): Boolean = bigrams.contains(phrase.lowercase())
}

private fun Double.roundToInt(): Int = kotlin.math.round(this).toInt()
