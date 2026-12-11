package ai.calistir.feature.settings.hardening

/** Every failure degrades with a readable line; none is silent. */
enum class Failure { AIRPLANE, DEAD_BATTERY, SERVICE_KILLED, CLOCK_SKEW, RELAY_DOWN, TILES_MISSING }

data class Degradation(val failure: Failure, val message: String, val readOnly: Boolean, val retry: Boolean)

object FailureModes {

    fun describe(failure: Failure): Degradation = when (failure) {
        Failure.AIRPLANE -> Degradation(failure, "No network: live ETA paused, WIRE still draws", readOnly = false, retry = true)
        Failure.DEAD_BATTERY -> Degradation(failure, "Battery low: sync paused, vault sealed", readOnly = false, retry = true)
        Failure.SERVICE_KILLED -> Degradation(failure, "Tracking stopped: reopen to resume the corridor", readOnly = false, retry = true)
        Failure.CLOCK_SKEW -> Degradation(failure, "Clock moved: ETA shown as unknown until resync", readOnly = false, retry = true)
        Failure.RELAY_DOWN -> Degradation(failure, "Relay unreachable: queue holds, licence grace continues", readOnly = false, retry = true)
        Failure.TILES_MISSING -> Degradation(failure, "Tiles missing: bare-line sketch, HUD unchanged", readOnly = false, retry = true)
    }

    fun all(): List<Degradation> = Failure.entries.map(::describe)
}
