package ai.feature.map

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("feature-map", MODULE_ID)
    }
}
