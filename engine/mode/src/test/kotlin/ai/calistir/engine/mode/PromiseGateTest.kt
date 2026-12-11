package ai.calistir.engine.mode

import ai.calistir.core.model.Mode
import ai.calistir.core.model.Promise
import ai.calistir.core.model.TableModePolicy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PromiseGateTest {
    private val gate = PromiseGate(TableModePolicy())

    @Test
    fun `dark clamps quantity away and keeps place never`() {
        val result = assertIs<GateResult.Refused>(gate.clamp(Mode.Dark, listOf(Promise.Quantity)))
        assertEquals(Promise.Quantity, result.promise)
    }

    @Test
    fun `hold keeps quantity but drops the place`() {
        val result = assertIs<GateResult.Clamped>(
            gate.clamp(Mode.StationaryHold, listOf(Promise.Quantity, Promise.ExactPlace)),
        )
        assertTrue(result.removed.contains(Promise.ExactPlace))
        assertEquals(Promise.Quantity, result.promise)
    }

    @Test
    fun `open allows everything including a capped stop`() {
        val promises = listOf(Promise.Quantity, Promise.Eta, Promise.ExactPlace, Promise.NewStop(10))
        assertEquals(GateResult.Allowed, gate.clamp(Mode.StationaryOpen, promises))
    }

    @Test
    fun `over-cap stop refused`() {
        assertIs<GateResult.Refused>(gate.clamp(Mode.StationaryHold, listOf(Promise.NewStop(10))))
    }

    @Test
    fun `fuzz every mode and promise never crashes and matches policy`() {
        val policy = TableModePolicy()
        val promises = listOf(Promise.Quantity, Promise.Eta, Promise.ExactPlace, Promise.NewStop(0), Promise.NewStop(999))
        Mode.all.forEach { mode ->
            promises.forEach { promise ->
                val result = gate.clamp(mode, listOf(promise))
                if (policy.permits(mode, promise)) {
                    assertEquals(GateResult.Allowed, result)
                } else {
                    assertIs<GateResult.Refused>(result)
                }
            }
        }
    }

    @Test
    fun `empty list is allowed`() {
        assertEquals(GateResult.Allowed, gate.clamp(Mode.Dark, emptyList()))
    }
}
