package ai.calistir.design.tokens

import ai.calistir.core.model.MapRendererId
import ai.calistir.core.model.Theme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeProviderContractTest {
    @Test
    fun `all six themes have exactly one spec and default to wire`() {
        assertEquals(6, Theme.all.size)
        assertEquals(Theme.Wire, Theme.default)
        assertEquals(6, ThemeCatalog.all().size)
        assertTrue(Theme.default.isDefault)
    }

    @Test
    fun `only atlas mounts the atlas renderer`() {
        val atlas = Theme.all.filter { it.mapRenderer == MapRendererId.ATLAS }
        assertEquals(listOf(Theme.Atlas), atlas)
    }

    @Test
    fun `selection is observable and never mutates other themes`() {
        val provider = InMemoryThemeProvider()
        val before = ThemeCatalog.spec(Theme.Wire)
        provider.select(Theme.Miami)
        assertEquals(Theme.Miami, provider.current.value)
        assertTrue(provider.spec(Theme.Miami).glow)
        assertFalse(provider.spec(Theme.Mono).glow)
        assertEquals(before, ThemeCatalog.spec(Theme.Wire))
    }
}
