package ai.adapter.telegram

import ai.calistir.core.model.Channel
import kotlin.test.Test
import kotlin.test.assertEquals

class AdapterDescriptorTest {
    @Test
    fun `descriptor names its channel`() {
        assertEquals(Channel.Telegram, descriptor.channel)
        assertEquals("telegram", descriptor.channel.id)
    }
}
