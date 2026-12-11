package ai.calistir.engine.arrival

import ai.calistir.core.model.AckGrade

data class AckState(
    val grade: AckGrade = AckGrade.None,
    val acknowledgedAt: Long = 0,
    val paused: Boolean = false,
)

/**
 * Strong stops the ladder dead. Soft pauses the interval but does not cancel:
 * if the operator never confirms, escalation resumes after the pause window.
 */
class AckTracker(private val pauseMillis: Long = 30_000) {

    var state = AckState()
        private set

    fun acknowledge(grade: AckGrade, now: Long): AckState {
        state = when (grade) {
            AckGrade.Strong -> AckState(grade, now, paused = false)
            AckGrade.Soft -> AckState(grade, now, paused = true)
            AckGrade.None -> AckState(grade, now, paused = false)
        }
        return state
    }

    fun unpauseIfExpired(now: Long): AckState {
        if (state.paused && now - state.acknowledgedAt >= pauseMillis) {
            state = state.copy(paused = false)
        }
        return state
    }

    fun isStopped(): Boolean = state.grade is AckGrade.Strong

    fun reset() {
        state = AckState()
    }
}
