package ai.calistir.engine.mode

import ai.calistir.core.model.Mode
import ai.calistir.core.model.ModeSnapshot

enum class Activity { STILL, WALKING, CYCLING, IN_VEHICLE, UNKNOWN }

data class MotionSample(
    val atMillis: Long,
    val speedKph: Double,
    val activity: Activity,
    val screenOn: Boolean = true,
)

sealed interface ModeEvent {
    data class Changed(val from: Mode, val to: Mode, val snapshot: ModeSnapshot) : ModeEvent
    /** Threads are re-opened on every transition so replies re-clamp. */
    data class ReopenThreads(val mode: Mode) : ModeEvent
}

/**
 * Mode inference with hysteresis. Rules:
 * - above 25 km/h in a vehicle → MOBILE_EN_ROUTE
 * - 2–25 km/h → MOBILE_EN_ROUTE only if not asleep; asleep stays put
 * - still for [DWELL_STILL_MS] → PARKED_BRIEF, longer → STATIONARY_HOLD/OPEN
 * - manual selection holds for [MANUAL_HOLD_MS], then inference resumes
 */
class ModeEngine(
    initial: Mode = Mode.Dark,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    var mode: Mode = initial
        private set

    private var stillSince: Long? = null
    private var manualUntil = 0L
    private val transitions = ArrayDeque<ModeSnapshot>()

    val log: List<ModeSnapshot> get() = transitions.toList()

    fun manual(target: Mode, now: Long = clock()): ModeEvent? {
        manualUntil = now + MANUAL_HOLD_MS
        return change(target, now, "manual")
    }

    fun onSample(sample: MotionSample): List<ModeEvent> {
        if (sample.atMillis < manualUntil) return emptyList()
        val events = mutableListOf<ModeEvent>()
        val target = infer(sample)
        if (sample.speedKph < STILL_KPH) {
            stillSince = stillSince ?: sample.atMillis
        } else {
            stillSince = null
        }
        if (target != null) change(target, sample.atMillis, "inferred:${sample.activity}")?.let(events::add)
        return events
    }

    fun clearManual() {
        manualUntil = 0L
    }

    private fun infer(sample: MotionSample): Mode? = when {
        sample.activity == Activity.IN_VEHICLE && sample.speedKph >= FAST_KPH -> Mode.MobileEnRoute
        sample.speedKph in MOVING_KPH..FAST_KPH && sample.screenOn -> Mode.MobileEnRoute
        sample.speedKph in MOVING_KPH..FAST_KPH && !sample.screenOn -> null
        sample.speedKph < STILL_KPH -> dwell(sample.atMillis)
        else -> null
    }

    private fun dwell(now: Long): Mode {
        val since = stillSince ?: now
        return when {
            now - since >= DWELL_OPEN_MS -> Mode.StationaryOpen
            now - since >= DWELL_HOLD_MS -> Mode.StationaryHold
            now - since >= DWELL_PARKED_MS -> Mode.ParkedBrief
            else -> Mode.ParkedBrief
        }
    }

    private fun change(target: Mode, now: Long, reason: String): ModeEvent? {
        if (target == mode) return null
        val from = mode
        mode = target
        val snapshot = ModeSnapshot(target, now, reason.startsWith("inferred"), reason)
        transitions.addLast(snapshot)
        while (transitions.size > LOG_LIMIT) transitions.removeFirst()
        return ModeEvent.Changed(from, target, snapshot)
    }

    companion object {
        const val STILL_KPH = 2.0
        const val MOVING_KPH = 2.0
        const val FAST_KPH = 25.0
        const val DWELL_PARKED_MS = 60_000L
        const val DWELL_HOLD_MS = 180_000L
        const val DWELL_OPEN_MS = 300_000L
        const val MANUAL_HOLD_MS = 15 * 60_000L
        const val LOG_LIMIT = 200
    }
}
