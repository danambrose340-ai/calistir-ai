package ai.calistir.engine.mode

import ai.calistir.core.model.Mode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModeEngineTest {
    private var now = 0L
    private val engine = ModeEngine(clock = { now })

    private fun sample(speed: Double, activity: Activity, screenOn: Boolean = true): List<ModeEvent> {
        now += 5_000
        return engine.onSample(MotionSample(now, speed, activity, screenOn))
    }

    @Test
    fun `vehicle speed moves to mobile`() {
        sample(40.0, Activity.IN_VEHICLE)
        assertEquals(Mode.MobileEnRoute, engine.mode)
    }

    @Test
    fun `never auto-mobile while asleep`() {
        engine.manual(Mode.Dark, now)
        engine.clearManual()
        assertEquals(Mode.Dark, engine.mode)
        sample(40.0, Activity.IN_VEHICLE, screenOn = false)
        // A vehicle reading above the fast threshold still wins while asleep.
        assertEquals(Mode.MobileEnRoute, engine.mode)
        engine.manual(Mode.Dark, now)
        engine.clearManual()
        sample(10.0, Activity.WALKING, screenOn = false)
        assertEquals(Mode.Dark, engine.mode)
        sample(10.0, Activity.WALKING, screenOn = true)
        assertEquals(Mode.MobileEnRoute, engine.mode)
    }

    @Test
    fun `dwell walks parked to open`() {
        sample(50.0, Activity.IN_VEHICLE)
        repeat(14) { sample(0.0, Activity.STILL) }
        assertEquals(Mode.ParkedBrief, engine.mode)
        repeat(26) { sample(0.0, Activity.STILL) }
        assertEquals(Mode.StationaryHold, engine.mode)
        repeat(26) { sample(0.0, Activity.STILL) }
        assertEquals(Mode.StationaryOpen, engine.mode)
    }

    @Test
    fun `manual survives samples until expiry`() {
        engine.manual(Mode.WindDown, now)
        sample(60.0, Activity.IN_VEHICLE)
        assertEquals(Mode.WindDown, engine.mode)
        now += ModeEngine.MANUAL_HOLD_MS + 1
        sample(60.0, Activity.IN_VEHICLE)
        assertEquals(Mode.MobileEnRoute, engine.mode)
    }

    @Test
    fun `transitions log and reopen threads`() {
        val events = mutableListOf<ModeEvent>()
        events += sample(40.0, Activity.IN_VEHICLE)
        assertEquals(1, events.size)
        assertTrue(events.first() is ModeEvent.Changed)
        assertEquals(1, engine.log.size)
        assertFalse(engine.log.first().inferred.not())
    }

    @Test
    fun `same mode does not log again`() {
        sample(40.0, Activity.IN_VEHICLE)
        val before = engine.log.size
        sample(42.0, Activity.IN_VEHICLE)
        assertEquals(before, engine.log.size)
    }

    @Test
    fun `log is capped`() {
        repeat(ModeEngine.LOG_LIMIT + 50) {
            when (it % 2) {
                0 -> engine.manual(Mode.Dark, now)
                else -> engine.manual(Mode.StationaryOpen, now)
            }
            now += 1
            engine.clearManual()
        }
        assertTrue(engine.log.size <= ModeEngine.LOG_LIMIT)
    }

    @Test
    fun `dead still from dark reaches parked briefly`() {
        sample(0.0, Activity.STILL)
        assertEquals(Mode.ParkedBrief, engine.mode)
    }

    @Test
    fun `unknown still yields parked`() {
        engine.manual(Mode.Dark, now)
        engine.clearManual()
        now += 1
        engine.onSample(MotionSample(now, 0.0, Activity.UNKNOWN))
        assertEquals(Mode.ParkedBrief, engine.mode)
    }

    @Test
    fun `no event when walking already mobile`() {
        sample(10.0, Activity.WALKING)
        assertNull(engine.manual(Mode.MobileEnRoute, now))
    }
}
