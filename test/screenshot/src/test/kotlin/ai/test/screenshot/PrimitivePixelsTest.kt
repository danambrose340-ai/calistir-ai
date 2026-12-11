package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.components.SegmentedCountdown
import ai.calistir.design.components.bloom
import ai.calistir.design.components.cornerBrackets
import ai.calistir.design.components.hardShadow
import ai.calistir.design.components.scanlines
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.themes.LocalCalistirTokens
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every primitive must paint pixels. A flat capture means the modifier chain
 * compiled but drew nothing.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class PrimitivePixelsTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun shot(name: String, content: @Composable () -> Unit): Int {
        compose.setContent { CalistirTheme(Theme.Wire, freezeMotion = true) { content() } }
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(
            view.width.coerceAtLeast(1),
            view.height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888,
        )
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        check(pixels.isNotEmpty()) { "no bitmap for $name" }
        return pixels.toSet().size
    }

    @Composable
    private fun Boxed(chain: @Composable (ai.calistir.design.tokens.CalistirTokens) -> Modifier) {
        val tokens = LocalCalistirTokens.current
        Box(
            Modifier
                .size(tokens.metrics.touchMin * 4)
                .background(tokens.colors.surface)
                .then(chain(tokens)),
        )
    }

    @Test
    fun shadowPaints() {
        val colours = shot("shadow") { Boxed { tokens -> Modifier.hardShadow(color = tokens.colors.bracket) } }
        check(colours > 1) { "shadow flat ($colours)" }
    }

    @Test
    fun scanlinesPaint() {
        // 4% alpha is below one 8-bit step in Robolectric captures, so the chain
        // is proven at full alpha and the token value is pinned separately.
        val colours = shot("scanlines") { Boxed { Modifier.scanlines(alpha = 1f) } }
        check(colours > 1) { "scanlines flat ($colours)" }
    }

    @Test
    fun scanlineAlphaTokenIsSevenPercent() {
        val tokens = ai.calistir.design.tokens.TokenMetricsDefaults.Default
        check(tokens.scanlineAlpha == 0.07f) { "scanline alpha drifted: ${tokens.scanlineAlpha}" }
    }

    @Test
    fun bracketsPaint() {
        val colours = shot("brackets") { Boxed { tokens -> Modifier.cornerBrackets(tokens.colors.bracket) } }
        check(colours > 1) { "brackets flat ($colours)" }
    }

    @Test
    fun bloomGradients() {
        val colours = shot("bloom") { Boxed { tokens -> Modifier.bloom(tokens.colors.bloom) } }
        check(colours > 4) { "bloom flat ($colours)" }
    }

    @Test
    fun countdownRendersSegments() {
        val colours = shot("countdown") {
            val tokens = LocalCalistirTokens.current
            SegmentedCountdown("12:34", Modifier.size(tokens.metrics.touchMin * 4, tokens.metrics.touchMin))
        }
        check(colours > 2) { "countdown flat ($colours)" }
    }
}
