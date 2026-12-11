package ai.core.storage

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("core-storage", MODULE_ID)
    }
}
