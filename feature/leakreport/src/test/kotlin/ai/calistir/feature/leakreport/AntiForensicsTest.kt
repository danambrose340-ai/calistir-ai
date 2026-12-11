package ai.calistir.feature.leakreport

import ai.calistir.core.model.Coverage
import ai.calistir.core.model.PlaintextAudit
import ai.calistir.core.model.SurfaceArea
import ai.calistir.core.model.SurfaceId
import ai.calistir.core.model.SurfaceRow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BurnTest {
    @Test
    fun `order shreds keys before deleting the database`() {
        val steps = BurnSequence.steps
        assertTrue(steps.indexOf(BurnStep.SHRED_KEYS) < steps.indexOf(BurnStep.DELETE_DB))
        assertTrue(steps.indexOf(BurnStep.VACUUM_DB) < steps.indexOf(BurnStep.DELETE_DB))
        assertEquals(BurnStep.FRESH_EMPTY_DB, steps.last())
        assertTrue(steps.indexOf(BurnStep.CLEAR_CLIPBOARD) > steps.indexOf(BurnStep.DELETE_DB))
    }

    @Test
    fun `a failing step does not stop the rest`() {
        val done = BurnSequence.run { step ->
            if (step == BurnStep.VACUUM_DB) error("disk gone")
        }
        assertFalse(done.contains(BurnStep.VACUUM_DB))
        assertTrue(done.contains(BurnStep.DELETE_DB))
        assertTrue(done.contains(BurnStep.FRESH_EMPTY_DB))
    }

    @Test
    fun `two factors inside ten seconds`() {
        val arming = BurnArming(windowMillis = 10_000)
        assertIs<ArmingState.Armed>(arming.arm(0))
        assertFalse(arming.confirm(false, 1_000))
        assertTrue(arming.confirm(true, 2_000))
        assertEquals(ArmingState.Fired, arming.state)
    }

    @Test
    fun `window expiry disarms`() {
        val arming = BurnArming(windowMillis = 10_000)
        arming.arm(0)
        assertFalse(arming.confirm(true, 11_000))
        assertEquals(ArmingState.Idle, arming.state)
        arming.arm(20_000)
        assertTrue(arming.expire(31_000))
    }
}

class DeadmanTest {
    @Test
    fun `arm after seventy-two hours without open`() {
        val dead = Deadman()
        dead.markOpen(0)
        assertFalse(dead.expired(71 * 3_600_000L))
        assertTrue(dead.expired(72 * 3_600_000L))
        assertEquals(0, dead.remaining(100 * 3_600_000L))
    }
}

class RemoteKillTest {
    private val kill = RemoteKill(ByteArray(32) { 5 }) { 1_000 }

    @Test
    fun `valid mac fires, tamper and replay do not`() {
        val mac = kill.mac("i1", "n1", 500)
        assertTrue(kill.verify(KillPush("i1", "n1", 500, mac)))
        assertFalse(kill.verify(KillPush("i2", "n1", 500, mac)))
        assertFalse(kill.verify(KillPush("i1", "n1", 500, mac.dropLast(2))))
    }

    @Test
    fun `stale push rejected`() {
        val mac = kill.mac("i1", "n1", 1_000 - RemoteKill.REPLAY_WINDOW_MS - 1)
        assertFalse(kill.verify(KillPush("i1", "n1", 1_000 - RemoteKill.REPLAY_WINDOW_MS - 1, mac)))
    }
}

class DriftTest {
    @Test
    fun `six keys hashed and change is per key`() {
        val values = mutableMapOf("adb.enabled" to "0", "developer.options" to "0")
        val monitor = DriftMonitor(DriftMonitor.WATCHED) { values[it] ?: "0" }
        val baseline = monitor.snapshot()
        assertEquals(6, baseline.size)
        assertTrue(monitor.changed(baseline).isEmpty())
        values["adb.enabled"] = "1"
        assertEquals(listOf("adb.enabled"), monitor.changed(baseline))
        assertFalse(monitor.digest() == baseline.keys.joinToString())
    }
}

class LeakReportTest {
    private class Audit(private val open: Int) : PlaintextAudit {
        override fun rows(): List<SurfaceRow> = SurfaceId.entries.mapIndexed { i, id ->
            SurfaceRow(id, SurfaceArea.OS, "r", if (i < open) Coverage.Uncovered else Coverage.Covered("t"))
        }
    }

    @Test
    fun `grade drops per open row`() {
        assertEquals("A", LeakReport(Audit(0)).build("STRONGBOX", "verified").grade)
        assertEquals("B", LeakReport(Audit(0)).build("TEE", "none").grade)
        assertEquals("C", LeakReport(Audit(2)).build("TEE", "verified").grade)
        assertEquals("D", LeakReport(Audit(5)).build("SOFTWARE", "none").grade)
        assertEquals(2, LeakReport(Audit(2)).build("TEE", "x").uncovered)
    }
}
