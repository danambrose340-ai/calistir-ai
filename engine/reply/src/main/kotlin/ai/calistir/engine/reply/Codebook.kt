package ai.calistir.engine.reply

import ai.calistir.core.model.CrypticLevel

/**
 * Per-customer codebook built from that customer's own words. The operator
 * maps their vocabulary to tenant terms; PARANOID output uses only learned
 * words and drops digits and clock times.
 */
class Codebook(private val vocabulary: Map<String, String> = emptyMap()) {

    fun translate(text: String): String {
        if (vocabulary.isEmpty()) return text
        return text.split(Regex("\\b")).joinToString("") { token ->
            vocabulary[token.lowercase()] ?: token
        }
    }

    fun apply(level: CrypticLevel, text: String): String {
        val translated = translate(text)
        if (level.allowsTime) return translated
        val noTime = translated.replace(TIME, "").trim()
        val noDigits = if (level.allowsQuantity) noTime else noTime.replace(DIGITS, "").replace(Regex(" +"), " ").trim()
        return noDigits.ifBlank { translated }
    }

    private companion object {
        val TIME = Regex("\\b\\d{1,2}[:.h]\\d{2}\\b|\\bin \\d+ ?min\\b")
        val DIGITS = Regex("\\d+(?:[.,]\\d+)?")
    }
}
