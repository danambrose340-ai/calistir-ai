package ai.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("core-common", MODULE_ID)
    }
}
