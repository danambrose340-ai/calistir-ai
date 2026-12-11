package ai.calistir.core.model

/**
 * The operator's physical state. Every promise the reply engine makes is
 * clamped by the active envelope. Sealed so every `when` is total.
 */
sealed interface Mode {
    val id: String

    data object Dark : Mode { override val id = "dark" }
    data object StationaryHold : Mode { override val id = "stationary_hold" }
    data object StationaryOpen : Mode { override val id = "stationary_open" }
    data object MobileEnRoute : Mode { override val id = "mobile_en_route" }
    data object ParkedBrief : Mode { override val id = "parked_brief" }
    data object WindDown : Mode { override val id = "wind_down" }

    val isStationary: Boolean
        get() = this != MobileEnRoute && this != Dark

    companion object {
        val all: List<Mode> by lazy {
            listOf(
            Dark, StationaryHold, StationaryOpen, MobileEnRoute, ParkedBrief, WindDown,
            )
        }
        fun fromId(id: String): Mode? = all.firstOrNull { it.id == id }
    }
}

/** What may be promised while a mode is active. */
data class PromiseEnvelope(
    val mode: Mode,
    val allowQuantity: Boolean,
    val allowEtaMinutes: Boolean,
    val allowExactPlace: Boolean,
    val allowNewStop: Boolean,
    val maxDetourMinutes: Int,
    val autoSendAllowed: Boolean,
) {
    init {
        require(maxDetourMinutes >= 0) { "maxDetourMinutes" }
    }
}

data class ModeSnapshot(
    val mode: Mode,
    val sinceMillis: Long,
    val inferred: Boolean,
    val reason: String,
)

sealed interface ModeChange {
    data class Accepted(val snapshot: ModeSnapshot) : ModeChange
    data class Rejected(val wanted: Mode, val reason: String) : ModeChange
}

sealed interface Promise {
    data object Quantity : Promise
    data object Eta : Promise
    data object ExactPlace : Promise
    data class NewStop(val detourMinutes: Int) : Promise
}

/** Pure policy. Implementations must be total over [Mode]. */
interface ModePolicy {
    fun envelopeFor(mode: Mode): PromiseEnvelope
    fun permits(mode: Mode, promise: Promise): Boolean
}

/** Reference envelope table. Phase 7 refines inference, not the table. */
class TableModePolicy : ModePolicy {
    override fun envelopeFor(mode: Mode): PromiseEnvelope = when (mode) {
        Mode.Dark -> env(mode, quantity = false, eta = false, place = false, stop = false, detour = 0, auto = false)
        Mode.StationaryHold -> env(mode, quantity = true, eta = true, place = false, stop = false, detour = 0, auto = true)
        Mode.StationaryOpen -> env(mode, quantity = true, eta = true, place = true, stop = true, detour = 15, auto = true)
        Mode.MobileEnRoute -> env(mode, quantity = true, eta = false, place = false, stop = false, detour = 0, auto = true)
        Mode.ParkedBrief -> env(mode, quantity = true, eta = true, place = true, stop = true, detour = 5, auto = true)
        Mode.WindDown -> env(mode, quantity = false, eta = false, place = true, stop = false, detour = 0, auto = false)
    }

    override fun permits(mode: Mode, promise: Promise): Boolean {
        val envelope = envelopeFor(mode)
        return when (promise) {
            Promise.Quantity -> envelope.allowQuantity
            Promise.Eta -> envelope.allowEtaMinutes
            Promise.ExactPlace -> envelope.allowExactPlace
            is Promise.NewStop -> envelope.allowNewStop && promise.detourMinutes <= envelope.maxDetourMinutes
        }
    }

    private fun env(
        mode: Mode,
        quantity: Boolean,
        eta: Boolean,
        place: Boolean,
        stop: Boolean,
        detour: Int,
        auto: Boolean,
    ) = PromiseEnvelope(mode, quantity, eta, place, stop, detour, auto)
}
