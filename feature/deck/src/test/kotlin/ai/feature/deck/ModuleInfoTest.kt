package ai.feature.deck

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("feature-deck", MODULE_ID)
    }
}
