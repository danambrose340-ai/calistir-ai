package ai.calistir.engine.reply

import ai.calistir.core.model.MessageIntent

data class IntentGuess(val intent: MessageIntent, val confidence: Double)

/**
 * Rule classifier, ordered most-specific first. UNKNOWN is deliberate: it
 * routes to the deck rather than guessing.
 */
class IntentClassifier(private val nowMillis: () -> Long = System::currentTimeMillis) {

    fun classify(text: String): IntentGuess {
        val body = text.lowercase().trim()
        val score = SCORES.firstOrNull { it.first.containsMatchIn(body) }
        return if (score == null) IntentGuess(MessageIntent.Unknown, 0.2) else IntentGuess(score.second, score.third)
    }

    private companion object {
        val SCORES = listOf(
            Triple(Regex("\\b(wya|where you at|nerede|im here|burada)\\b"), MessageIntent.Proximity, 0.8),
            Triple(Regex("\\b(how far|kac dk|kaç dk|minutes away|ne kadar uzak)\\b"), MessageIntent.Distance, 0.7),
            Triple(Regex("\\b(price|how much|kac para|kaç para|fiyat|ne kadar)\\b"), MessageIntent.Price, 0.8),
            Triple(Regex("\\b\\d+(?:[.,]\\d+)?\\s*(g|gram|blues?|bars?|pills?|adet)\\b"), MessageIntent.Quantity, 0.7),
            Triple(Regex("\\b(discount|indirim|too much|pahali|pahalı|pazarlik)\\b"), MessageIntent.Haggling, 0.7),
            Triple(Regex("\\b(ok|tamam|geliyorum|on my way|coming)\\b"), MessageIntent.Confirm, 0.6),
            Triple(Regex("\\b(cant|cannot|maybe|belki|sonra|later|busy)\\b"), MessageIntent.Flake, 0.5),
            Triple(Regex("^(selam|slm|hi|hey|hello|merhaba)\\b"), MessageIntent.Greeting, 0.6),
        )
    }
}
