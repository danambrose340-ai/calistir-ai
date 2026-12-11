package ai.engine.mode

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("engine-mode", MODULE_ID)
    }
}
