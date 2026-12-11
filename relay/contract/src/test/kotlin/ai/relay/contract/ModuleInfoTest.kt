package ai.relay.contract

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("relay-contract", MODULE_ID)
    }
}
