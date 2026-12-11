package ai.feature.settings

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("feature-settings", MODULE_ID)
    }
}
