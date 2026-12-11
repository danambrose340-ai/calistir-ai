package ai.test.fixtures

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("test-fixtures", MODULE_ID)
    }
}
