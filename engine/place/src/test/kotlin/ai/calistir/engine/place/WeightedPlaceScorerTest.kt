package ai.calistir.engine.place

import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.HardGate
import ai.calistir.core.model.Place
import ai.calistir.core.model.PlaceMemory
import ai.calistir.core.model.PlaceTag
import ai.calistir.core.model.ScoreContext
import ai.calistir.core.model.Tier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WeightedPlaceScorerTest {
    private val scorer = WeightedPlaceScorer()
    private val origin = GeoPoint(41.0, 29.0)
    private val destination = GeoPoint(41.05, 29.05)
    private val context = ScoreContext(100, Tier.BList, origin, destination, detourCapMinutes = 5)

    @Test
    fun `caps by tier`() {
        assertEquals(15, scorer.capFor(Tier.AList, 0))
        assertEquals(5, scorer.capFor(Tier.Unknown, 0))
        assertEquals(3, scorer.capFor(Tier.BList, 3))
        assertEquals(20, scorer.capFor(Tier.AList, 20))
    }

    @Test
    fun `closed places gate out`() {
        val closed = Place("p", origin, "X", expectsClosure = true)
        assertTrue(scorer.score(listOf(closed), context).single().hardGateFailures.contains(HardGate.CLOSED))
    }

    @Test
    fun `wrong side gates out and right side does not`() {
        val left = Place("L", GeoPoint(41.03, 29.0), "L")
        val right = Place("R", GeoPoint(41.0, 29.03), "R")
        val scored = scorer.score(listOf(left, right), context).associateBy { it.place.id }
        assertTrue(scored.getValue("L").eligible)
        assertFalse(scored.getValue("R").eligible)
    }

    @Test
    fun `far place over cap gates out`() {
        val far = Place("F", GeoPoint(41.2, 29.3), "F")
        assertTrue(scorer.score(listOf(far), context).single().hardGateFailures.contains(HardGate.DETOUR_OVER_CAP))
    }

    @Test
    fun `memory decays over a fortnight`() {
        val place = Place("P", origin, "P")
        val fresh = PlaceMemory("P", PlaceTag.PAST_SUCCESS, 1.0, 0)
        val old = fresh.copy(lastSeenMillis = -20L * 86_400_000L)
        val freshScore = scorer.score(listOf(place), context.copy(nowMillis = 0, memories = listOf(fresh))).single().score
        val oldScore = scorer.score(listOf(place), context.copy(nowMillis = 0, memories = listOf(old))).single().score
        assertTrue(freshScore > oldScore)
    }

    @Test
    fun `lit quiet sheltered beats bare`() {
        val good = Place("G", origin, "G", setOf(PlaceTag.LIT, PlaceTag.QUIET, PlaceTag.SHELTERED))
        val bare = Place("B", GeoPoint(41.001, 29.001), "B")
        val scored = scorer.score(listOf(bare, good), context).associateBy { it.place.id }
        assertTrue(scored.getValue("G").score > scored.getValue("B").score)
    }
}
