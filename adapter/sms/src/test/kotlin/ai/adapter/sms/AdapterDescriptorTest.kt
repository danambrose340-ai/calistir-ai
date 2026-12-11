package ai.adapter.sms

import ai.calistir.core.model.Channel
import kotlin.test.Test
import kotlin.test.assertEquals

class AdapterDescriptorTest {
    @Test
    fun `descriptor names its channel`() {
        assertEquals(Channel.Sms, descriptor.channel)
        assertEquals("sms", descriptor.channel.id)
    }
}
