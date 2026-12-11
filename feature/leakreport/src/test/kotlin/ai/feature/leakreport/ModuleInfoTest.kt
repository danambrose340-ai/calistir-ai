package ai.feature.leakreport

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("feature-leakreport", MODULE_ID)
    }
}
