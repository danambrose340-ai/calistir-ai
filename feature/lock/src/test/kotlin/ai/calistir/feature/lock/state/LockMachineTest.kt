package ai.calistir.feature.lock.state

import ai.calistir.feature.lock.credential.PinVerifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LockMachineTest {

    private val pins = mapOf("1111" to PinRole.Real, "2222" to PinRole.Decoy, "9999" to PinRole.Duress)
    private var last = "real"
    private var now = 1_000L

    private fun machine(
        config: LockConfig = LockConfig.Default(),
    ) = LockMachine(
        config = config,
        verifier = PinVerifier { pins[it]?.let(PinVerdict::Matched) ?: PinVerdict.Wrong },
        lastVolume = { last },
        clock = { now },
    )

    /** Enter [count] wrong pins, waiting out every backoff. */
    private fun wrong(machine: LockMachine, count: Int) {
        repeat(count) {
            (machine.state as? UnlockState.Backoff)?.let {
                now = it.untilMillis
                machine.dispatch(UnlockEvent.BackoffElapsed(now))
            }
            machine.dispatch(UnlockEvent.PinEntered("0000", now))
        }
    }

    private fun unlockReal(machine: LockMachine) {
        machine.dispatch(UnlockEvent.RequestUnlock)
        machine.dispatch(UnlockEvent.PinEntered("1111", now))
    }

    @Test
    fun `screen off locks from every unlocked state`() {
        listOf("1111" to PinRole.Real, "2222" to PinRole.Decoy).forEach { (pin, _) ->
            val m = machine()
            m.dispatch(UnlockEvent.RequestUnlock)
            m.dispatch(UnlockEvent.PinEntered(pin, now))
            assertTrue(m.state.isUnlocked)
            val effects = m.dispatch(UnlockEvent.ScreenOff)
            assertEquals(UnlockState.Locked, m.state)
            assertTrue(effects.contains(LockEffect.ClearClipboard))
        }
    }

    @Test
    fun `background inside grace keeps the session, outside locks`() {
        val m = machine()
        unlockReal(m)
        m.dispatch(UnlockEvent.Backgrounded(now))
        now += 14_000
        m.dispatch(UnlockEvent.Foregrounded(now))
        assertTrue(m.state.isUnlocked)

        m.dispatch(UnlockEvent.Backgrounded(now))
        now += 15_001
        m.dispatch(UnlockEvent.Foregrounded(now))
        assertFalse(m.state.isUnlocked)
    }

    @Test
    fun `biometric opens the last volume and step-up demands pin`() {
        val m = machine()
        last = "decoy"
        m.dispatch(UnlockEvent.RequestUnlock)
        m.dispatch(UnlockEvent.BiometricSucceeded)
        assertEquals(UnlockState.Decoy("decoy"), m.state)

        val strict = machine(LockConfig.Default(requireBiometricAndPin = true))
        last = "real"
        strict.dispatch(UnlockEvent.RequestUnlock)
        strict.dispatch(UnlockEvent.BiometricSucceeded)
        assertEquals(UnlockState.StepUp, strict.state)
        strict.dispatch(UnlockEvent.PinEntered("1111", now))
        assertEquals(UnlockState.Real("real"), strict.state)
    }

    @Test
    fun `dismissing the prompt returns to locked`() {
        val m = machine()
        m.dispatch(UnlockEvent.RequestUnlock)
        m.dispatch(UnlockEvent.Dismiss)
        assertEquals(UnlockState.Locked, m.state)
    }

    @Test
    fun `biometric failure falls back to the pad`() {
        val m = machine()
        m.dispatch(UnlockEvent.RequestUnlock)
        m.dispatch(UnlockEvent.BiometricFailed(now))
        assertTrue(m.state is UnlockState.PinPad)
    }

    @Test
    fun `five wrong pins start a doubling backoff and ten offer burn`() {
        val m = machine()
        m.dispatch(UnlockEvent.RequestUnlock)
        wrong(m, 4)
        assertTrue(m.state is UnlockState.PinPad)
        m.dispatch(UnlockEvent.PinEntered("0000", now))
        val backoff = m.state as UnlockState.Backoff
        assertEquals(30_000, backoff.untilMillis - now)

        now += 30_000
        m.dispatch(UnlockEvent.BackoffElapsed(now))
        m.dispatch(UnlockEvent.PinEntered("0000", now))
        assertEquals(60_000, (m.state as UnlockState.Backoff).untilMillis - now)

        wrong(m, 5)
        assertEquals(UnlockState.Burn, m.state)
        assertFalse(m.state.isUnlocked)
    }

    @Test
    fun `pin during backoff does not extend it`() {
        val m = machine()
        m.dispatch(UnlockEvent.RequestUnlock)
        wrong(m, 5)
        now += 5_000
        val before = m.state
        m.dispatch(UnlockEvent.PinEntered("0000", now))
        assertEquals(before, m.state)
        assertEquals(5, m.attemptCount)
    }

    @Test
    fun `duress burns on entry`() {
        val m = machine()
        m.dispatch(UnlockEvent.RequestUnlock)
        val effects = m.dispatch(UnlockEvent.PinEntered("9999", now))
        assertTrue(effects.contains(LockEffect.BurnEverything))
        assertTrue(effects.contains(LockEffect.ClearClipboard))
        assertEquals(UnlockState.Locked, m.state)
        assertTrue(m.burnNotice)
    }

    @Test
    fun `burn offer can be declined`() {
        val m = machine()
        m.dispatch(UnlockEvent.RequestUnlock)
        wrong(m, 10)
        assertEquals(UnlockState.Burn, m.state)
        m.dispatch(UnlockEvent.DeclineBurn)
        assertTrue(m.state is UnlockState.PinPad)
        m.dispatch(UnlockEvent.PinEntered("1111", now))
        assertEquals(UnlockState.Real("real"), m.state)
    }

    @Test
    fun `without biometrics the pad is the only entry`() {
        val m = machine(LockConfig.Default(allowBiometric = false))
        val effects = m.dispatch(UnlockEvent.RequestUnlock)
        assertTrue(effects.isEmpty())
        assertTrue(m.state is UnlockState.PinPad)
    }

    @Test
    fun `screen off during backoff preserves attempts`() {
        val m = machine()
        m.dispatch(UnlockEvent.RequestUnlock)
        wrong(m, 5)
        m.dispatch(UnlockEvent.ScreenOff)
        assertEquals(UnlockState.Locked, m.state)
        assertEquals(5, m.attemptCount)
    }
}
