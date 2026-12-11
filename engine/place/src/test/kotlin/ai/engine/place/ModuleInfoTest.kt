package ai.engine.place

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("engine-place", MODULE_ID)
    }
}
