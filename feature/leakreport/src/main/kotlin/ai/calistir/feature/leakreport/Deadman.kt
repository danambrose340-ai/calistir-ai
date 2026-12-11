package ai.calistir.feature.leakreport

/**
 * 72 h dead-man. Opening the app disarms; the next launch after the window
 * arms a visible countdown that fires the burn on expiry.
 */
class Deadman(private val windowMillis: Long = 72L * 60 * 60 * 1000) {

    var lastOpen = -1L
        private set

    fun markOpen(now: Long) {
        lastOpen = now
    }

    fun expired(now: Long): Boolean = lastOpen >= 0 && now - lastOpen >= windowMillis

    fun remaining(now: Long): Long = (windowMillis - (now - lastOpen)).coerceAtLeast(0)
}
