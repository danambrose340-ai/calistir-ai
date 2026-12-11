package ai.calistir.engine.route

import ai.calistir.core.model.GeoPoint
import ai.calistir.core.model.Place
import ai.calistir.core.model.ScoredPlace
import ai.calistir.core.model.Tier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CorridorPlannerTest {
    private var now = 0L
    private val planner = CorridorPlanner(clock = { now })
    private fun place(id: String) = Place(id, GeoPoint(41.0, 29.0), id)
    private fun ranked(id: String, detour: Double) = ScoredPlace(place(id), 1.0 - detour)

    @Test
    fun `brief holds softly and orders by detour`() {
        val stops = planner.brief(
            listOf(ranked("A", 1.0), ranked("B", 4.0), ranked("C", 2.0)),
            Tier.AList,
            detourOf = { id -> mapOf("A" to 1.0, "B" to 4.0, "C" to 2.0).getValue(id.id) },
        )
        assertEquals(listOf("A", "C", "B"), stops.map { it.place.id })
        assertTrue(stops.all { it.softHold })
        assertEquals(3, planner.stops().size)
    }

    @Test
    fun `soft hold is not promotable before T-10`() {
        planner.brief(listOf(ranked("A", 1.0)), Tier.AList, detourOf = { 1.0 })
        assertFalse(planner.promotable("A"))
        now += CorridorPlanner.DEFAULT_ETA_MS - CorridorPlanner.PROMOTE_BEFORE_MS
        assertTrue(planner.promotable("A"))
    }

    @Test
    fun `over-cap insert prompts instead of inserting`() {
        val result = assertIs<InsertResult.OverCap>(planner.insert(place("X"), detourMinutes = 9.0, score = 1.0, tier = Tier.Unknown))
        assertEquals(5, result.capMinutes)
        assertTrue(planner.stops().isEmpty())
    }

    @Test
    fun `within-cap insert holds`() {
        assertIs<InsertResult.Inserted>(planner.insert(place("X"), 3.0, 1.0, Tier.Unknown))
        assertEquals(1, planner.stops().size)
    }

    @Test
    fun `reorder respects known ids only`() {
        planner.insert(place("A"), 1.0, 1.0, Tier.AList)
        planner.insert(place("B"), 2.0, 1.0, Tier.AList)
        assertTrue(planner.reorder(listOf("B", "A")))
        assertEquals(listOf("B", "A"), planner.stops().map { it.place.id })
        assertFalse(planner.reorder(listOf("B", "Z")))
    }

    @Test
    fun `end trip releases everything`() {
        planner.insert(place("A"), 1.0, 1.0, Tier.AList)
        assertEquals(listOf("A"), planner.endTrip())
        assertTrue(planner.stops().isEmpty())
    }
}
