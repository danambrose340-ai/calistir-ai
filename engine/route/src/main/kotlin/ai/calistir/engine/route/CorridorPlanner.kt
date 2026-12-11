package ai.calistir.engine.route

import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.Place
import ai.calistir.core.model.ScoredPlace
import ai.calistir.core.model.Tier

data class CorridorStop(
    val place: Place,
    val detourMinutes: Double,
    val score: Double,
    val softHold: Boolean = false,
    val holdUntil: Long? = null,
)

sealed interface InsertResult {
    data class Inserted(val stop: CorridorStop) : InsertResult
    data class OverCap(val stop: CorridorStop, val capMinutes: Int) : InsertResult
    data class Refused(val reason: String) : InsertResult
}

/**
 * Corridor brief. Stops are scanned, ranked and held softly; a soft hold does
 * not touch reservations until T-10 ([PROMOTE_BEFORE_MS]).
 */
class CorridorPlanner(
    private val capFor: (Tier) -> Int = { tier -> if (tier == Tier.AList) 15 else 5 },
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val holds = linkedMapOf<String, CorridorStop>()

    fun brief(
        ranked: List<ScoredPlace>,
        tier: Tier,
        detourOf: (Place) -> Double = { 0.0 },
        maxStops: Int = 5,
    ): List<CorridorStop> {
        return ranked.filter { it.eligible && !it.place.expectsClosure }
            .map { CorridorStop(it.place, detourOf(it.place), it.score) }
            .sortedBy { it.detourMinutes }
            .take(maxStops)
            .map { stop -> stop.copy(softHold = true, holdUntil = clock() + DEFAULT_ETA_MS) }
            .also { list -> list.forEach { holds[it.place.id] = it } }
    }

    /** Hold is promoted (reserve allowed) only inside T-10. */
    fun promotable(stopId: String): Boolean {
        val eta = holds[stopId]?.holdUntil ?: return false
        return eta - clock() <= PROMOTE_BEFORE_MS
    }

    fun release(stopId: String): Boolean = holds.remove(stopId) != null

    fun releaseAll(): List<String> = holds.keys.toList().also { holds.clear() }

    /** Insert off-brief; over the tier cap it returns a prompt instead of a hijack. */
    fun insert(
        place: Place,
        detourMinutes: Double,
        score: Double,
        tier: Tier,
        etaAt: Long = clock() + DEFAULT_ETA_MS,
    ): InsertResult {
        if (place.expectsClosure) return InsertResult.Refused("closed")
        val cap = capFor(tier)
        val stop = CorridorStop(place, detourMinutes, score, softHold = true, holdUntil = etaAt)
        if (detourMinutes > cap) return InsertResult.OverCap(stop, cap)
        holds[place.id] = stop
        return InsertResult.Inserted(stop)
    }

    fun reorder(order: List<String>): Boolean {
        if (order.any { it !in holds }) return false
        val copy = holds.toMap()
        holds.clear()
        order.forEach { id -> copy[id]?.let { holds[id] = it } }
        return true
    }

    fun stops(): List<CorridorStop> = holds.values.toList()

    /** End of trip: release all holds; caller reconciles the ledger. */
    fun endTrip(): List<String> = releaseAll()

    companion object {
        const val PROMOTE_BEFORE_MS = 10 * 60_000L
        const val DEFAULT_ETA_MS = 30 * 60_000L
    }
}
