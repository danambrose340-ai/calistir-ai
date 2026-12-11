package ai.calistir.engine.arrival

import ai.calistir.core.model.UrgencyProfile

/** One rung of the alert ladder. */
enum class AlertRung { HEADS_UP, NOTIFICATION, FULL_SCREEN }

data class AlertEvent(val rung: AlertRung, val dueAt: Long, val channel: String)

/**
 * Pure scheduler. Channels are per rung so the operator can silence one rung
 * without losing the next. Full-screen only when the profile allows it.
 */
class EscalationLadder(private val profile: UrgencyProfile, private val impatience: ImpatienceParser) {

    fun schedule(from: Long): List<AlertEvent> {
        val first = impatience.intervalFor(profile.firstEscalationMillis)
        val repeat = impatience.intervalFor(profile.repeatMillis)
        val rungs = mutableListOf(AlertEvent(AlertRung.HEADS_UP, from + first, CH_HEADSUP))
        rungs += AlertEvent(AlertRung.NOTIFICATION, from + first + repeat, CH_NOTIFY)
        if (profile.fullScreenAllowed) {
            rungs += AlertEvent(AlertRung.FULL_SCREEN, from + first + repeat * 2, CH_FULLSCREEN)
        }
        return rungs
    }

    fun channelOf(rung: AlertRung): String = when (rung) {
        AlertRung.HEADS_UP -> CH_HEADSUP
        AlertRung.NOTIFICATION -> CH_NOTIFY
        AlertRung.FULL_SCREEN -> CH_FULLSCREEN
    }

    companion object {
        const val CH_HEADSUP = "arrival.headsup"
        const val CH_NOTIFY = "arrival.notification"
        const val CH_FULLSCREEN = "arrival.fullscreen"
    }
}
