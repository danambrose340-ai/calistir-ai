package ai.engine.arrival

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("engine-arrival", MODULE_ID)
    }
}
