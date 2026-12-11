package ai.calistir.engine.place

import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.HardGate
import ai.calistir.core.model.Place
import ai.calistir.core.model.PlaceMemory
import ai.calistir.core.model.PlaceScorer
import ai.calistir.core.model.PlaceTag
import ai.calistir.core.model.ScoreContext
import ai.calistir.core.model.ScoredPlace
import ai.calistir.core.model.Tier
import kotlin.math.abs

/**
 * Weighted scorer with hard gates first: closed now, over the tier detour cap,
 * or on the wrong side of the route. Memory decays with a 14-day half-life.
 */
class WeightedPlaceScorer : PlaceScorer {

    override fun score(candidates: List<Place>, context: ScoreContext): List<ScoredPlace> =
        candidates.map { place ->
            val gates = buildList {
                if (place.expectsClosure) add(HardGate.CLOSED)
                val detour = detourMinutes(context.origin, context.destination, place.point)
                if (detour > capFor(context.tier, context.detourCapMinutes)) add(HardGate.DETOUR_OVER_CAP)
                if (sideOfRoute(context.origin, context.destination, place.point) < 0) add(HardGate.WRONG_SIDE_OF_ROUTE)
            }
            ScoredPlace(place, weight(place, context), gates)
        }.sortedByDescending { it.score }

    private fun weight(place: Place, context: ScoreContext): Double {
        val memory = context.memories.filter { it.placeId == place.id }.sumOf { decayed(it, context.nowMillis) }
        val tags = place.tags
        var score = memory
        if (tags.contains(PlaceTag.LIT)) score += 0.2
        if (tags.contains(PlaceTag.QUIET)) score += 0.15
        if (tags.contains(PlaceTag.SHELTERED)) score += 0.1
        score += when (context.tier) {
            Tier.AList -> 0.05
            Tier.BList -> 0.0
            Tier.Unknown -> -0.1
        }
        return score
    }

    private fun decayed(memory: PlaceMemory, now: Long): Double {
        val ageDays = ((now - memory.lastSeenMillis).coerceAtLeast(0)) / DAY_MS.toDouble()
        return memory.weight * Math.pow(0.5, ageDays / HALF_LIFE_DAYS)
    }

    fun capFor(tier: Tier, override: Int): Int = when (tier) {
        Tier.AList -> if (override > 0) override else 15
        else -> if (override > 0) minOf(override, 5) else 5
    }

    /** Rough detour cost: distance off the straight line, in minutes at 20 km/h. */
    fun detourMinutes(origin: GeoPoint, destination: GeoPoint, point: GeoPoint): Double {
        val straight = haversine(origin, destination)
        val via = haversine(origin, point) + haversine(point, destination)
        return (via - straight) / 1000.0 / 20.0 * 60.0
    }

    /** Positive = left of the direction of travel. */
    fun sideOfRoute(origin: GeoPoint, destination: GeoPoint, point: GeoPoint): Double {
        val cross = (destination.lon - origin.lon) * (point.lat - origin.lat) -
            (destination.lat - origin.lat) * (point.lon - origin.lon)
        return if (abs(cross) < 1e-9) 0.0 else cross
    }

    private fun haversine(a: GeoPoint, b: GeoPoint): Double {
        val r = 6_371_000.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val h = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(a.lat)) * Math.cos(Math.toRadians(b.lat)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
        return 2 * r * Math.asin(Math.sqrt(h))
    }

    private companion object {
        const val DAY_MS = 86_400_000L
        const val HALF_LIFE_DAYS = 14.0
    }
}
