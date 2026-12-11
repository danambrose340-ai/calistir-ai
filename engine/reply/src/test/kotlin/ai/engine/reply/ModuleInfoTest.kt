package ai.engine.reply

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("engine-reply", MODULE_ID)
    }
}
