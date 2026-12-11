package ai.adapter.signal

import ai.calistir.core.model.Channel
import kotlin.test.Test
import kotlin.test.assertEquals

class AdapterDescriptorTest {
    @Test
    fun `descriptor names its channel`() {
        assertEquals(Channel.Signal, descriptor.channel)
        assertEquals("signal", descriptor.channel.id)
    }
}
