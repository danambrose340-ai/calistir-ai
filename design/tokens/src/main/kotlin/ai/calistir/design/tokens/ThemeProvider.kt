package ai.calistir.design.tokens

import ai.calistir.core.model.Theme
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Quiet-zone crosshatch density. Geometry lives in the surface renderer. */
enum class HatchStyle { PLAIN, RAILS, DENSE }

/**
 * Theme metadata that is not colour: renderer flags live here, so no screen
 * branches on a theme id.
 */
@Suppress("LongParameterList")
data class ThemeSpec(
    val theme: Theme,
    val glow: Boolean,
    val brackets: Boolean,
    val scanlines: Boolean,
    val chromeRail: Boolean,
    val bloomIntensity: Float,
    val hatch: HatchStyle,
    val borderless: Boolean,
    val fillInk: Boolean,
) {
    /**
     * Border ink for a control. Null means draw no border at all. Borderless
     * themes carry focus with text, never chrome, and fill surfaces with ink.
     */
    fun borderColour(tokens: CalistirTokens, focused: Boolean, disabled: Boolean): Color? = when {
        focused -> if (borderless) tokens.colors.text else tokens.colors.action
        borderless && disabled -> tokens.colors.bracket.copy(alpha = BORDER_DISABLED_ALPHA)
        borderless -> null
        disabled -> tokens.colors.bracket.copy(alpha = BORDER_DISABLED_ALPHA)
        else -> tokens.colors.bracket
    }
}

/** Disabled border fades to the same weight the control shell uses. */
const val BORDER_DISABLED_ALPHA = 0.45f

/**
 * Swapping a theme swaps tokens and renderer, never layout or element order.
 */
interface ThemeProvider {
    val current: StateFlow<Theme>
    fun select(theme: Theme)
    fun spec(theme: Theme): ThemeSpec
}

/** Canonical order. A local list: `Theme.all` reads null cross-module. */
object TokenThemes {
    val all: List<Theme> = listOf(
        Theme.Wire, Theme.Atlas, Theme.HighContrast, Theme.Dim, Theme.Miami, Theme.Mono,
    )
}

object ThemeCatalog {
    private val flags = mapOf(
        Theme.Wire to ThemeSpec(Theme.Wire, glow = true, brackets = true, scanlines = true,
            chromeRail = true, bloomIntensity = 0.12f, hatch = HatchStyle.RAILS,
            borderless = false, fillInk = false),
        Theme.Atlas to ThemeSpec(Theme.Atlas, glow = false, brackets = true, scanlines = false,
            chromeRail = true, bloomIntensity = 0f, hatch = HatchStyle.RAILS,
            borderless = false, fillInk = false),
        Theme.HighContrast to ThemeSpec(Theme.HighContrast, glow = false, brackets = true,
            scanlines = false, chromeRail = true, bloomIntensity = 0f, hatch = HatchStyle.PLAIN,
            borderless = true, fillInk = true),
        Theme.Dim to ThemeSpec(Theme.Dim, glow = false, brackets = false, scanlines = false,
            chromeRail = false, bloomIntensity = 0.06f, hatch = HatchStyle.PLAIN,
            borderless = false, fillInk = false),
        Theme.Miami to ThemeSpec(Theme.Miami, glow = true, brackets = false, scanlines = true,
            chromeRail = false, bloomIntensity = 0.12f, hatch = HatchStyle.DENSE,
            borderless = false, fillInk = false),
        Theme.Mono to ThemeSpec(Theme.Mono, glow = false, brackets = false, scanlines = false,
            chromeRail = false, bloomIntensity = 0f, hatch = HatchStyle.PLAIN,
            borderless = false, fillInk = false),
    )

    fun spec(theme: Theme): ThemeSpec = flags.getValue(theme)

    fun all(): List<ThemeSpec> = TokenThemes.all.map { theme -> spec(theme) }

    /**
     * Rail inks for chrome. Atlas pairs bracket with dim text so its rails read
     * two-tone; every other theme runs a single bracket ink.
     */
    fun railColours(spec: ThemeSpec, tokens: CalistirTokens): List<Color> =
        if (spec.theme == Theme.Atlas) {
            listOf(tokens.colors.bracket, tokens.colors.textDim)
        } else {
            listOf(tokens.colors.bracket)
        }
}

class InMemoryThemeProvider(initial: Theme = Theme.default) : ThemeProvider {
    private val state = MutableStateFlow(initial)
    override val current: StateFlow<Theme> = state.asStateFlow()

    override fun select(theme: Theme) {
        state.value = theme
    }

    override fun spec(theme: Theme): ThemeSpec = ThemeCatalog.spec(theme)
}
