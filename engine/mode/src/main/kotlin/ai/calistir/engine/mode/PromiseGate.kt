package ai.calistir.engine.mode

import ai.calistir.core.model.Mode
import ai.calistir.core.model.ModePolicy
import ai.calistir.core.model.Promise

sealed interface GateResult {
    data object Allowed : GateResult
    data class Clamped(val promise: Promise, val removed: List<Promise>) : GateResult
    data class Refused(val promise: Promise, val reason: String) : GateResult
}

/**
 * Clamps a reply's promises to the active envelope. A reply that promises a
 * quantity in DARK loses the quantity rather than the whole reply.
 */
class PromiseGate(private val policy: ModePolicy) {

    fun clamp(mode: Mode, promises: List<Promise>): GateResult {
        val kept = promises.filter { policy.permits(mode, it) }
        if (kept.isEmpty() && promises.isNotEmpty()) {
            return GateResult.Refused(promises.first(), "nothing allowed in ${mode.id}")
        }
        if (kept.size == promises.size) return GateResult.Allowed
        val removed = promises - kept.toSet()
        return GateResult.Clamped(kept.first(), removed)
    }
}
