package ai.calistir.feature.corridor.overlay

data class OverlayStop(
    val contact: String,
    val amount: String,
    val place: String,
    val vehicle: String,
    val plate: String,
    val agreedTime: String,
)

data class OverlayState(
    val expanded: Boolean = false,
    val redacted: Boolean = true,
    val stop: OverlayStop? = null,
    val etaLabel: String? = null,
)

/**
 * Overlay view-model logic. Redaction is applied at render time so a snapshot
 * of the pill never shows what the operator hid. Drag is clamped to the screen
 * with the pill's own size kept inside.
 */
class OverlayController(private val screenWidth: Int, private val screenHeight: Int) {

    var state = OverlayState()
        private set

    var x = 0
        private set
    var y = screenHeight / 3
        private set

    fun expand() { state = state.copy(expanded = true) }
    fun collapse() { state = state.copy(expanded = false) }
    fun toggleRedacted() { state = state.copy(redacted = !state.redacted) }

    fun update(stop: OverlayStop?, eta: String?) {
        state = state.copy(stop = stop, etaLabel = eta)
    }

    fun dragBy(dx: Int, dy: Int) {
        x = (x + dx).coerceIn(0, (screenWidth - PILL_W).coerceAtLeast(0))
        y = (y + dy).coerceIn(0, (screenHeight - PILL_H).coerceAtLeast(0))
    }

    /** Collapsed line: place and ETA only; contact only when not redacted. */
    fun collapsedText(): String {
        val stop = state.stop
        val place = if (state.redacted) REDACTED else stop?.place ?: "-"
        val eta = state.etaLabel ?: "--"
        return "$place · $eta"
    }

    fun expandedLines(): List<Pair<String, String>> {
        val stop = state.stop ?: return emptyList()
        return listOf(
            "CONTACT" to if (state.redacted) REDACTED else stop.contact,
            "AMOUNT" to if (state.redacted) REDACTED else stop.amount,
            "PLACE" to stop.place,
            "VEHICLE" to if (state.redacted) REDACTED else stop.vehicle,
            "PLATE" to if (state.redacted) REDACTED else stop.plate,
            "AGREED" to stop.agreedTime,
        )
    }

    companion object {
        const val PILL_W = 220
        const val PILL_H = 140
        const val REDACTED = "•••"
    }
}
