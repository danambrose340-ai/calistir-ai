package ai.calistir.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class SourceRegistryTest {
    private fun source(channel: Channel, works: Boolean) = object : MessageSource {
        override val channel = channel
        override var status = SourceStatus.RUNNING
        override suspend fun start(onMessage: suspend (InboundMessage) -> Unit) = Unit
        override suspend fun stop() = Unit
        override suspend fun send(threadId: String, body: String): SendOutcome =
            if (works) SendOutcome.Sent("ok") else SendOutcome.Failed("down", true)
    }

    @Test
    fun `primary failure falls back to sms`() = runTest {
        val registry = SourceRegistry(listOf(source(Channel.Sms, true), source(Channel.WhatsApp, false)))
        assertIs<SendOutcome.Sent>(registry.send("t", "b", Channel.WhatsApp))
    }

    @Test
    fun `sms failure does not recurse`() = runTest {
        val registry = SourceRegistry(listOf(source(Channel.Sms, false)))
        assertIs<SendOutcome.Failed>(registry.send("t", "b", Channel.Sms))
    }

    @Test
    fun `no source is a clean failure`() = runTest {
        assertIs<SendOutcome.Failed>(SourceRegistry(emptyList()).send("t", "b", Channel.Telegram))
    }

    @Test
    fun `usable lists running channels`() {
        val registry = SourceRegistry(listOf(source(Channel.Sms, true), source(Channel.Signal, true)))
        assertEquals(listOf(Channel.Sms, Channel.Signal), registry.usable())
        assertTrue(registry.alive(Channel.Sms))
    }
}
