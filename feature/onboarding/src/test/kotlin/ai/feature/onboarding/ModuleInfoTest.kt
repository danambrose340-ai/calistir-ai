package ai.feature.onboarding

import kotlin.test.Test
import kotlin.test.assertEquals

class ModuleInfoTest {
    @Test
    fun `module identity is pinned`() {
        assertEquals("feature-onboarding", MODULE_ID)
    }
}
