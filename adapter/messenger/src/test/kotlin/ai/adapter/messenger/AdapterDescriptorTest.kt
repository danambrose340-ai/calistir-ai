package ai.adapter.messenger

import ai.calistir.core.model.Channel
import kotlin.test.Test
import kotlin.test.assertEquals

class AdapterDescriptorTest {
    @Test
    fun `descriptor names its channel`() {
        assertEquals(Channel.Messenger, descriptor.channel)
        assertEquals("messenger", descriptor.channel.id)
    }
}
