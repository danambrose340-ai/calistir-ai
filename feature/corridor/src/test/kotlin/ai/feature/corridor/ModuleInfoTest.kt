package ai.feature.corridor

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("feature-corridor", MODULE_ID)
    }
}
