package ai.calistir.design.tokens

import ai.calistir.core.model.Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Theme metadata that is not colour: renderer flags live here, so no screen
 * branches on a theme id.
 */
data class ThemeSpec(
    val theme: Theme,
    val glow: Boolean,
    val brackets: Boolean,
    val scanlines: Boolean,
    val chromeRail: Boolean,
    val bloomIntensity: Float,
)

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
            chromeRail = true, bloomIntensity = 0.12f),
        Theme.Atlas to ThemeSpec(Theme.Atlas, glow = false, brackets = true, scanlines = false,
            chromeRail = true, bloomIntensity = 0f),
        Theme.HighContrast to ThemeSpec(Theme.HighContrast, glow = false, brackets = true,
            scanlines = false, chromeRail = true, bloomIntensity = 0f),
        Theme.Dim to ThemeSpec(Theme.Dim, glow = false, brackets = false, scanlines = false,
            chromeRail = false, bloomIntensity = 0.06f),
        Theme.Miami to ThemeSpec(Theme.Miami, glow = true, brackets = false, scanlines = true,
            chromeRail = false, bloomIntensity = 0.12f),
        Theme.Mono to ThemeSpec(Theme.Mono, glow = false, brackets = false, scanlines = false,
            chromeRail = false, bloomIntensity = 0f),
    )

    fun spec(theme: Theme): ThemeSpec = flags.getValue(theme)

    fun all(): List<ThemeSpec> = TokenThemes.all.map { theme -> spec(theme) }
}

class InMemoryThemeProvider(initial: Theme = Theme.default) : ThemeProvider {
    private val state = MutableStateFlow(initial)
    override val current: StateFlow<Theme> = state.asStateFlow()

    override fun select(theme: Theme) {
        state.value = theme
    }

    override fun spec(theme: Theme): ThemeSpec = ThemeCatalog.spec(theme)
}
