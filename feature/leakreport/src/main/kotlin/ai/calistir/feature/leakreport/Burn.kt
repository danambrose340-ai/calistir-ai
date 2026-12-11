package ai.calistir.feature.leakreport

enum class BurnStep { DISARM_BIOMETRIC, SHRED_KEYS, VACUUM_DB, DELETE_DB, PURGE_CACHE, PURGE_PREFS, CLEAR_CLIPBOARD, CLEAR_NOTIFICATIONS, FRESH_EMPTY_DB }

/**
 * Burn order is law: keys first, so even a partial burn leaves nothing
 * decryptable; then vacuum, delete, purge, and finally a fresh empty DB.
 */
object BurnSequence {
    val steps: List<BurnStep> = listOf(
        BurnStep.DISARM_BIOMETRIC,
        BurnStep.SHRED_KEYS,
        BurnStep.VACUUM_DB,
        BurnStep.DELETE_DB,
        BurnStep.PURGE_CACHE,
        BurnStep.PURGE_PREFS,
        BurnStep.CLEAR_CLIPBOARD,
        BurnStep.CLEAR_NOTIFICATIONS,
        BurnStep.FRESH_EMPTY_DB,
    )

    fun run(step: (BurnStep) -> Unit): List<BurnStep> {
        val done = mutableListOf<BurnStep>()
        steps.forEach { current ->
            runCatching { step(current) }.onSuccess { done += current }
        }
        return done
    }
}

sealed interface ArmingState {
    data object Idle : ArmingState
    data class Armed(val at: Long, val expiresAt: Long) : ArmingState
    data object Fired : ArmingState
}

/**
 * Two-factor burn: spoken phrase A arms a 10 s window; phrase B (typed or
 * spoken) fires it. A second voice while armed fires immediately.
 */
class BurnArming(private val windowMillis: Long = 10_000) {
    var state: ArmingState = ArmingState.Idle
        private set

    fun arm(now: Long): ArmingState {
        state = ArmingState.Armed(now, now + windowMillis)
        return state
    }

    fun confirm(phraseMatches: Boolean, now: Long): Boolean {
        val armed = state as? ArmingState.Armed ?: return false
        if (now > armed.expiresAt) {
            state = ArmingState.Idle
            return false
        }
        if (!phraseMatches) return false
        state = ArmingState.Fired
        return true
    }

    fun expire(now: Long): Boolean {
        val armed = state as? ArmingState.Armed ?: return false
        if (now <= armed.expiresAt) return false
        state = ArmingState.Idle
        return true
    }

    fun reset() {
        state = ArmingState.Idle
    }
}
