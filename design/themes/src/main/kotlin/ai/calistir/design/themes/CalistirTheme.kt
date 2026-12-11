package ai.calistir.design.themes

import ai.calistir.core.model.Theme
import ai.calistir.design.tokens.CalistirTokens
import ai.calistir.design.tokens.ThemeCatalog
import ai.calistir.design.tokens.ThemeSpec
import ai.calistir.design.tokens.tokensFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

/** Active token set. Every design and feature composable reads colours here. */
val LocalCalistirTokens = staticCompositionLocalOf<CalistirTokens> {
    error("CALISTIRTheme missing: no tokens provided")
}

/** Active renderer flags. Screens read flags, never a Theme id. */
val LocalThemeSpec = staticCompositionLocalOf<ThemeSpec> {
    error("CALISTIRTheme missing: no theme spec provided")
}

/** Reduce-motion path: scanlines and boot animation stand down. */
val LocalReduceMotion = compositionLocalOf { false }

/** Screenshot mode: time-driven decoration stops advancing. */
val LocalFreezeMotion = staticCompositionLocalOf { false }

/**
 * The only theme provider. Swapping theme recomposes tokens; it never changes
 * layout or element order.
 */
@Composable
fun CalistirTheme(
    theme: Theme = Theme.default,
    reduceMotion: Boolean = false,
    freezeMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val tokens = remember(theme) { tokensFor(theme) }
    val spec = remember(theme) { ThemeCatalog.spec(theme) }
    CompositionLocalProvider(
        LocalCalistirTokens provides tokens,
        LocalThemeSpec provides spec,
        LocalReduceMotion provides reduceMotion,
        LocalFreezeMotion provides freezeMotion,
        content = content,
    )
}
