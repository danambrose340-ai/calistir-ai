package ai.calistir.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class AdapterSupportTest {
    private var now = 0L
    private val adapter = WatchdogAdapter(Channel.Telegram, clock = { now }) { _, _ -> SendOutcome.Sent("x") }

    @Test
    fun `heartbeat gap degrades and alerts once`() = runTest {
        adapter.start {}
        assertEquals(SourceStatus.RUNNING, adapter.status)
        now += 61_000
        assertTrue(adapter.check())
        assertEquals(SourceStatus.FAILED, adapter.status)
        assertTrue(adapter.lastAlert.contains("telegram"))
        assertFalse(adapter.check())
    }

    @Test
    fun `heartbeat restores running`() = runTest {
        adapter.start {}
        now += 61_000
        adapter.check()
        adapter.beat()
        assertEquals(SourceStatus.RUNNING, adapter.status)
    }

    @Test
    fun `a throwing consumer degrades instead of crashing`() = runTest {
        adapter.start { error("boom") }
        val message = InboundMessage(
            "m", Channel.Telegram, "t", "e", 0,
            ContactRef(BlindIndex("a".repeat(32))), "hi",
        )
        adapter.guardedDeliver(message)
        assertEquals(SourceStatus.DEGRADED, adapter.status)
        assertTrue(adapter.lastAlert.isNotEmpty())
    }

    @Test
    fun `send failure becomes a retryable outcome`() = runTest {
        val failing = WatchdogAdapter(Channel.Signal, clock = { now }) { _, _ -> error("bridge gone") }
        assertIs<SendOutcome.Failed>(failing.send("t", "b"))
    }

    @Test
    fun `foreign channel messages are ignored`() = runTest {
        var received = 0
        adapter.start { received++ }
        adapter.deliver(
            InboundMessage("m", Channel.Sms, "t", "e", 0, ContactRef(BlindIndex("a".repeat(32))), "hi"),
        )
        assertEquals(0, received)
    }
}
