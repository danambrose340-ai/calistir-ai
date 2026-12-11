package ai.calistir.design.tokens

import ai.calistir.core.model.Theme
import androidx.compose.ui.graphics.toArgb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

@Suppress("MagicNumber")
class ThemeSpecMatrixTest {

    private fun spec(theme: Theme): ThemeSpec = ThemeCatalog.spec(theme)

    @Test
    fun `hatch matrix is pinned`() {
        val expected = mapOf(
            Theme.Wire to HatchStyle.RAILS,
            Theme.Atlas to HatchStyle.RAILS,
            Theme.HighContrast to HatchStyle.PLAIN,
            Theme.Dim to HatchStyle.PLAIN,
            Theme.Miami to HatchStyle.DENSE,
            Theme.Mono to HatchStyle.PLAIN,
        )
        assertEquals(expected, TokenThemes.all.associateWith { spec(it).hatch })
    }

    @Test
    fun `borderless and fill ink are high contrast only`() {
        assertEquals(
            listOf(Theme.HighContrast),
            TokenThemes.all.filter { spec(it).borderless },
        )
        assertEquals(
            listOf(Theme.HighContrast),
            TokenThemes.all.filter { spec(it).fillInk },
        )
    }

    @Test
    fun `dim is the quiet bloom`() {
        assertEquals(0.06f, spec(Theme.Dim).bloomIntensity)
        assertEquals(0.12f, spec(Theme.Wire).bloomIntensity)
    }

    @Test
    fun `every theme except dim differs from wire in a flag`() {
        fun flags(spec: ThemeSpec) = listOf(
            spec.glow, spec.brackets, spec.scanlines, spec.chromeRail,
            spec.bloomIntensity, spec.hatch, spec.borderless, spec.fillInk,
        )
        val wire = flags(spec(Theme.Wire))
        TokenThemes.all.filter { it != Theme.Wire && it != Theme.Dim }.forEach { theme ->
            assertNotEquals(wire, flags(spec(theme)), "$theme matches WIRE on every flag")
        }
    }

    @Test
    fun `border colour drops idle on borderless and keeps focus text`() {
        val contrast = tokensFor(Theme.HighContrast)
        val contrastSpec = spec(Theme.HighContrast)
        assertNull(contrastSpec.borderColour(contrast, focused = false, disabled = false))
        assertEquals(contrast.colors.text, contrastSpec.borderColour(contrast, focused = true, disabled = false))
        assertEquals(
            contrast.colors.bracket.copy(alpha = BORDER_DISABLED_ALPHA),
            contrastSpec.borderColour(contrast, focused = false, disabled = true),
        )

        val wire = tokensFor(Theme.Wire)
        val wireSpec = spec(Theme.Wire)
        assertEquals(wire.colors.bracket, wireSpec.borderColour(wire, focused = false, disabled = false))
        assertEquals(wire.colors.action, wireSpec.borderColour(wire, focused = true, disabled = false))
        assertEquals(
            wire.colors.bracket.copy(alpha = BORDER_DISABLED_ALPHA),
            wireSpec.borderColour(wire, focused = false, disabled = true),
        )
    }

    @Test
    fun `atlas rails are two tone and every other theme is single bracket`() {
        TokenThemes.all.forEach { theme ->
            val tokens = tokensFor(theme)
            val rails = ThemeCatalog.railColours(spec(theme), tokens)
            if (theme == Theme.Atlas) {
                assertEquals(listOf(tokens.colors.bracket, tokens.colors.textDim), rails)
            } else {
                assertEquals(listOf(tokens.colors.bracket), rails)
            }
        }
    }

    @Test
    fun `mono is greyscale in every slot`() {
        val colours = tokensFor(Theme.Mono).colors
        val slots = listOf(
            colours.bg, colours.surface, colours.text, colours.textDim, colours.textMuted,
            colours.action, colours.alarm, colours.motion, colours.bracket, colours.scanline,
            colours.bloom, colours.hud, colours.sunken, colours.raised, colours.overlay,
        )
        slots.forEach { colour ->
            val argb = colour.toArgb()
            val red = argb shr 16 and 0xFF
            val green = argb shr 8 and 0xFF
            val blue = argb and 0xFF
            assertEquals(red, green, "not grey: $colour")
            assertEquals(green, blue, "not grey: $colour")
        }
    }
}
