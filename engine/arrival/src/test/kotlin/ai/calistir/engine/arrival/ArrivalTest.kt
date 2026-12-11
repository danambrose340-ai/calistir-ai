package ai.calistir.engine.arrival

import ai.calistir.core.model.AckGrade
import ai.calistir.core.model.ArrivalSignal
import ai.calistir.core.model.BlindIndex
import ai.calistir.core.model.EtaEvidence
import ai.calistir.core.model.EtaRung
import ai.calistir.core.model.UrgencyProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class ArrivalEstimatorTest {
    private val id = BlindIndex("a".repeat(32))
    private val estimator = ArrivalEstimator()

    @Test
    fun `unknown stays unknown until evidence`() = runTest {
        assertTrue(estimator.unknown(id).isUnknown)
        estimator.ingest(ArrivalSignal(id, EtaEvidence.Geofence(0, EtaRung.GEOFENCE_400)))
        assertFalse(estimator.estimate(id)!!.isUnknown)
    }

    @Test
    fun `stronger rung wins and weaker is ignored`() = runTest {
        estimator.ingest(ArrivalSignal(id, EtaEvidence.Live(10)))
        estimator.ingest(ArrivalSignal(id, EtaEvidence.Geofence(20, EtaRung.GEOFENCE_400)))
        assertEquals(EtaRung.LIVE_LOCATION, estimator.estimate(id)!!.rung)
    }

    @Test
    fun `stated eta computes a time`() = runTest {
        estimator.ingest(ArrivalSignal(id, EtaEvidence.Stated(1_000, 5)))
        assertEquals(301_000, estimator.estimate(id)!!.etaMillis)
    }

    @Test
    fun `live evidence has no invented countdown`() = runTest {
        estimator.ingest(ArrivalSignal(id, EtaEvidence.Live(10)))
        assertEquals(null, estimator.estimate(id)!!.etaMillis)
    }

    @Test
    fun `clear removes`() = runTest {
        estimator.ingest(ArrivalSignal(id, EtaEvidence.Live(1)))
        estimator.clear(id)
        assertEquals(null, estimator.estimate(id))
    }
}

class AckTrackerTest {
    @Test
    fun `strong stops, soft pauses and expires`() {
        val tracker = AckTracker(pauseMillis = 100)
        tracker.acknowledge(AckGrade.Soft, 10)
        assertTrue(tracker.state.paused)
        tracker.unpauseIfExpired(50)
        assertTrue(tracker.state.paused)
        tracker.unpauseIfExpired(120)
        assertFalse(tracker.state.paused)

        tracker.acknowledge(AckGrade.Strong, 130)
        assertTrue(tracker.isStopped())
        tracker.unpauseIfExpired(999)
        assertTrue(tracker.isStopped())
    }

    @Test
    fun `not-ack does not pause`() {
        val tracker = AckTracker()
        tracker.acknowledge(AckGrade.None, 1)
        assertFalse(tracker.state.paused)
    }
}

class ImpatienceTest {
    @Test
    fun `tiers rise and intervals compress to a floor`() {
        val parser = ImpatienceParser { 0 }
        assertEquals(Impatience.ONE, parser.onMessage("im here"))
        assertEquals(Impatience.TWO, parser.onMessage("wya"))
        assertEquals(Impatience.THREE, parser.onMessage("come on bro"))
        assertTrue(parser.intervalFor(300_000) >= ImpatienceParser.MIN_INTERVAL)
        assertEquals(ImpatienceParser.MIN_INTERVAL, parser.intervalFor(100_000))
    }

    @Test
    fun `quiet decays the level`() {
        var now = 0L
        val parser = ImpatienceParser { now }
        parser.onMessage("wya")
        now += ImpatienceParser.DECAY_MS + 1
        assertEquals(Impatience.NONE, parser.onMessage("ok"))
    }

    @Test
    fun `level never drops on a weaker tier within decay`() {
        val parser = ImpatienceParser { 0 }
        parser.onMessage("come on")
        assertEquals(Impatience.THREE, parser.onMessage("im here"))
    }
}

class EscalationLadderTest {
    @Test
    fun `chill has no full screen, pushy does`() {
        val chill = EscalationLadder(UrgencyProfile.Chill, ImpatienceParser { 0 })
        assertTrue(chill.schedule(0).none { it.rung == AlertRung.FULL_SCREEN })
        val pushy = EscalationLadder(UrgencyProfile.Pushy, ImpatienceParser { 0 })
        assertTrue(pushy.schedule(0).any { it.rung == AlertRung.FULL_SCREEN })
    }

    @Test
    fun `rungs are ordered in time and on separate channels`() {
        val ladder = EscalationLadder(UrgencyProfile.Standard, ImpatienceParser { 0 })
        val events = ladder.schedule(1_000)
        assertTrue(events.zipWithNext().all { (a, b) -> a.dueAt < b.dueAt })
        assertEquals(events.size, events.map { it.channel }.toSet().size)
    }
}

class ArrivalBoardTest {
    @Test
    fun `collision warns, cap refuses, done clears`() {
        val board = ArrivalBoard(cap = 2)
        assertIs<PlaceResult.Placed>(board.place("a", 1, 0))
        val second = assertIs<PlaceResult.Placed>(board.place("b", 1, 0))
        assertTrue(second.collision)
        assertIs<PlaceResult.Full>(board.place("c", 2, 0))
        assertTrue(board.done("a"))
        assertEquals(1, board.size())
    }

    @Test
    fun `auto clear drops stale entries`() {
        val board = ArrivalBoard(autoClearMillis = 100)
        board.place("a", 1, 0)
        assertEquals(1, board.autoClear(200))
        assertEquals(0, board.size())
    }
}
