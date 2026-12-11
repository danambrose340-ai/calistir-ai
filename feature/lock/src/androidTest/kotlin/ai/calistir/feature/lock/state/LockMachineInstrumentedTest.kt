package ai.calistir.feature.lock.state

import ai.calistir.feature.lock.credential.PinVerifier
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.runner.RunWith

/** Backoff and burn escalation on a real runtime clock. */
@RunWith(AndroidJUnit4::class)
class LockMachineInstrumentedTest {

    private val pins = mapOf("1111" to PinRole.Real, "9999" to PinRole.Duress)
    private var now = 0L

    private fun machine() = LockMachine(
        verifier = PinVerifier { pins[it]?.let(PinVerdict::Matched) ?: PinVerdict.Wrong },
        lastVolume = { "real" },
        clock = { now },
    )

    @Test
    fun escalation_to_burn_and_duress() {
        val m = machine()
        m.dispatch(UnlockEvent.RequestUnlock)
        repeat(4) { m.dispatch(UnlockEvent.PinEntered("0000", now)) }
        m.dispatch(UnlockEvent.PinEntered("0000", now))
        val backoff = m.state as UnlockState.Backoff
        assertEquals(30_000, backoff.untilMillis - now)

        while (m.state is UnlockState.Backoff) {
            now = (m.state as UnlockState.Backoff).untilMillis
            m.dispatch(UnlockEvent.BackoffElapsed(now))
            m.dispatch(UnlockEvent.PinEntered("0000", now))
        }
        assertTrue(m.state.isUnlocked.not())
        assertEquals(UnlockState.Burn, m.state)

        m.dispatch(UnlockEvent.DeclineBurn)
        m.dispatch(UnlockEvent.PinEntered("1111", now))
        assertTrue(m.state is UnlockState.Real)

        m.dispatch(UnlockEvent.ScreenOff)
        m.dispatch(UnlockEvent.RequestUnlock)
        m.dispatch(UnlockEvent.PinEntered("9999", now))
        assertEquals(UnlockState.Locked, m.state)
        assertTrue(m.burnNotice)
    }
}
