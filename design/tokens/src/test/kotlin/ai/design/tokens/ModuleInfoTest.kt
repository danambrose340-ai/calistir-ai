package ai.design.tokens

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("design-tokens", MODULE_ID)
    }
}
