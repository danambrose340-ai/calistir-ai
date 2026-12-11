package ai.feature.lock.decoy

import androidx.compose.runtime.Immutable

/** Keys are a closed tree; nothing else reaches the ViewModel. */
enum class DecoyKey {
    ZERO, ONE, TWO, THREE, FOUR, FIVE, SIX, SEVEN, EIGHT, NINE,
    DOT, ADD, SUB, MUL, DIV, EQUALS, CLEAR, SIGN, PERCENT,
    MEMORY_CLEAR, MEMORY_RECALL, MEMORY_ADD, MEMORY_SUB,
}

/** One-shot effects. */
sealed interface DecoyEffect {
    data class Error(val message: String) : DecoyEffect
    data object Unlock : DecoyEffect
}

/**
 * Complete decoy surface. Independent of the real volume by construction: it
 * holds strings, never crypto or storage handles.
 */
@Immutable
data class DecoyState(
    val entry: String = "0",
    val tokens: List<String> = emptyList(),
    val memory: String? = null,
    val history: List<String> = SEED_HISTORY,
    val error: String? = null,
    /** Semantic text for the result of the last equals; null on every other key. */
    val announcement: String? = null,
    /** Bumped once per evaluated equals so the display can flash. */
    val equalsPulse: Int = 0,
) {
    /** Display line: live expression when one exists, entry otherwise. */
    val display: String get() = if (tokens.isEmpty()) entry else tokens.joinToString(" ") + " " + entry
}

internal val SEED_HISTORY = listOf("18 × 20 = 360", "3.5 + 1.5 = 5", "120 ÷ 4 = 30")
