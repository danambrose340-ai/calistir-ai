package ai.calistir.feature.onboarding

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PrereqGateTest {
    @Test
    fun `required steps block until satisfied`() {
        val gate = PrereqGate()
        assertEquals(OnboardStep.NOTIFICATIONS, gate.next())
        gate.satisfy(OnboardStep.NOTIFICATIONS)
        assertEquals(OnboardStep.PROFILE, gate.next())
    }

    @Test
    fun `optional steps do not block`() {
        val gate = PrereqGate()
        gate.block(OnboardStep.BATTERY, "denied")
        assertIs<StepState.Blocked>(gate.state(OnboardStep.BATTERY))
        gate.satisfy(OnboardStep.NOTIFICATIONS)
        gate.satisfy(OnboardStep.PROFILE)
        gate.satisfy(OnboardStep.PIN)
        gate.satisfy(OnboardStep.FIRST_PLACE)
        assertTrue(gate.complete())
        assertEquals(100, gate.progressPercent())
    }

    @Test
    fun `blocked required step still blocks`() {
        val gate = PrereqGate()
        gate.block(OnboardStep.PIN, "weak")
        gate.satisfy(OnboardStep.NOTIFICATIONS)
        gate.satisfy(OnboardStep.PROFILE)
        assertFalse(gate.complete())
        assertEquals(OnboardStep.PIN, gate.next())
    }
}

class ConfigPushTest {
    private val push = ConfigPush(ByteArray(32) { 2 })

    @Test
    fun `valid signature applies a patch`() {
        val payload = "slang.blues=berries;default.urgency=chill"
        var applied: Map<String, String> = emptyMap()
        assertTrue(push.accept(SignedConfig(payload, push.sign(payload)), mapOf("a" to "1")) { applied = it })
        assertEquals("berries", applied["slang.blues"])
        assertEquals("1", applied["a"])
    }

    @Test
    fun `bad signature leaves config untouched`() {
        var applied: Map<String, String> = mapOf("a" to "1")
        assertFalse(push.accept(SignedConfig("x=y", "deadbeef"), applied) { applied = it })
        assertEquals(mapOf("a" to "1"), applied)
    }
}
