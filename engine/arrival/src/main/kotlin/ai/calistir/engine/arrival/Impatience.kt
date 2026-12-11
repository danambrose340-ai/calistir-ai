package ai.calistir.engine.arrival

enum class Impatience { NONE, ONE, TWO, THREE }

/**
 * "im here" = 1, "wya"/"hello?" = 2, "come on"/"bro" = 3. Each tier compresses
 * the interval by 15 s, floor 90 s; after [DECAY_MS] of quiet it drops back.
 */
class ImpatienceParser(private val clock: () -> Long = System::currentTimeMillis) {

    var level = Impatience.NONE
        private set
    private var lastAt = -1L

    fun onMessage(text: String): Impatience {
        val now = clock()
        if (lastAt >= 0 && now - lastAt > DECAY_MS) level = Impatience.NONE
        val tier = when {
            TIER3.containsMatchIn(text) -> Impatience.THREE
            TIER2.containsMatchIn(text) -> Impatience.TWO
            TIER1.containsMatchIn(text) -> Impatience.ONE
            else -> return level
        }
        if (tier.ordinal > level.ordinal) level = tier
        lastAt = now
        return level
    }

    fun intervalFor(base: Long): Long = (base - level.ordinal * 15_000L).coerceAtLeast(MIN_INTERVAL)

    companion object {
        const val MIN_INTERVAL = 90_000L
        const val DECAY_MS = 10 * 60_000L
        private val TIER3 = Regex("\\b(come on|hadi|bro|abi)\\b")
        private val TIER2 = Regex("\\b(wya|hello\\?|nerede|hala)\\b")
        private val TIER1 = Regex("\\b(im here|here|burada|geldim)\\b")
    }
}
