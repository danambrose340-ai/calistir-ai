package ai.core.crypto

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("core-crypto", MODULE_ID)
    }
}
