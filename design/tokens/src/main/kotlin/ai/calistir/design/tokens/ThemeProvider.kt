package ai.calistir.design.tokens

import ai.calistir.core.model.Theme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Theme metadata that is not colour: glow and brackets are theme flags, not
 * constants. The renderer comes from the theme itself.
 */
data class ThemeSpec(
    val theme: Theme,
    val glow: Boolean,
    val brackets: Boolean,
)

/**
 * Swapping a theme swaps tokens and renderer, never layout or element order.
 * Colour values land in phase 3 behind the same provider.
 */
interface ThemeProvider {
    val current: StateFlow<Theme>
    fun select(theme: Theme)
    fun spec(theme: Theme): ThemeSpec
}

object ThemeCatalog {
    private val flags = mapOf(
        Theme.Wire to (true to true),
        Theme.Atlas to (false to true),
        Theme.HighContrast to (false to true),
        Theme.Dim to (false to false),
        Theme.Miami to (true to false),
        Theme.Mono to (false to false),
    )

    fun spec(theme: Theme): ThemeSpec {
        val (glow, brackets) = flags.getValue(theme)
        return ThemeSpec(theme, glow, brackets)
    }

    fun all(): List<ThemeSpec> = Theme.all.map(::spec)
}

class InMemoryThemeProvider(initial: Theme = Theme.default) : ThemeProvider {
    private val state = MutableStateFlow(initial)
    override val current: StateFlow<Theme> = state.asStateFlow()

    override fun select(theme: Theme) {
        state.value = theme
    }

    override fun spec(theme: Theme): ThemeSpec = ThemeCatalog.spec(theme)
}
