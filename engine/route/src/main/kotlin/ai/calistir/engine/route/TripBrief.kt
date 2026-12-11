package ai.calistir.engine.route

/** Brief header: destination, stop count, total detour, guaranteed unknowns. */
data class TripBrief(
    val destination: String,
    val stops: List<CorridorStop>,
    val unknownEtaCount: Int,
    val totalDetourMinutes: Double,
) {
    val overCap: Boolean get() = totalDetourMinutes > MAX_TOTAL_MINUTES

    companion object {
        const val MAX_TOTAL_MINUTES = 45.0
    }
}
