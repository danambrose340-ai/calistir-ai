package ai.feature.ledger

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("feature-ledger", MODULE_ID)
    }
}
