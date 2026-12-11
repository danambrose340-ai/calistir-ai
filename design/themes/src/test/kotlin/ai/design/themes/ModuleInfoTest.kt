package ai.design.themes

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("design-themes", MODULE_ID)
    }
}
