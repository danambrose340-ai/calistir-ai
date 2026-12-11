package ai.adapter.whatsapp

import ai.calistir.core.model.Channel
import kotlin.test.Test
import kotlin.test.assertEquals

class AdapterDescriptorTest {
    @Test
    fun `descriptor names its channel`() {
        assertEquals(Channel.WhatsApp, descriptor.channel)
        assertEquals("whatsapp", descriptor.channel.id)
    }
}
