package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.themes.LocalCalistirTokens
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Focus has to paint, from real focus rather than a caller-supplied state.
 * ACTION gets the inset hairline notch; every other tone gets the double ring.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class FocusRingTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val requester = FocusRequester()

    private fun mount(content: @Composable () -> Unit) {
        compose.setContent {
            CalistirTheme(Theme.Wire) {
                val tokens = LocalCalistirTokens.current
                Box(
                    Modifier.fillMaxSize().background(tokens.colors.bg),
                    contentAlignment = Alignment.Center,
                ) { content() }
            }
        }
        compose.onNodeWithTag(TAG).assertExists()
        compose.waitForIdle()
    }

    private fun focus() {
        compose.runOnIdle { requester.requestFocus() }
        compose.onNodeWithTag(TAG).assertIsFocused()
        compose.waitForIdle()
    }

    @Test
    fun `focusing an action changes its pixels`() {
        mount { PrimaryAction("HOLD", Modifier.testTag(TAG).focusRequester(requester)) }
        val idle = capture()
        focus()
        val focused = capture()

        assertTrue(changed(idle, focused) >= MIN_RING_PIXELS, "action focus painted nothing")
        assertTrue(idle.centre(TAG) == focused.centre(TAG), "focus moved the label")
    }

    @Test
    fun `focusing a normal control paints the ring`() {
        mount { SecondaryAction("COUNTER", Modifier.testTag(TAG).focusRequester(requester)) }
        val idle = capture()
        focus()
        val focused = capture()

        assertTrue(changed(idle, focused) >= MIN_RING_PIXELS, "normal focus painted no ring")
        assertTrue(idle.centre(TAG) == focused.centre(TAG), "focus moved the label")
    }

    private fun capture(): Shot {
        compose.waitForIdle()
        var shot: Shot? = null
        compose.runOnUiThread {
            val view = compose.activity.window.decorView
            val width = view.width.coerceAtLeast(1)
            val height = view.height.coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            val pixels = IntArray(width * height)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            bitmap.recycle()
            shot = Shot(width, height, pixels)
        }
        compose.waitForIdle()
        return checkNotNull(shot) { "decor view was not captured" }
    }

    private fun changed(a: Shot, b: Shot): Int {
        check(a.width == b.width && a.height == b.height) { "capture size moved" }
        return a.pixels.indices.count { a.pixels[it] != b.pixels[it] }
    }

    /** Pixel under the control's centre, which no ring may move. */
    private fun Shot.centre(tag: String): Int {
        val bounds = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInWindow
        val x = bounds.center.x.toInt().coerceIn(0, width - 1)
        val y = bounds.center.y.toInt().coerceIn(0, height - 1)
        return pixels[y * width + x]
    }

    private class Shot(val width: Int, val height: Int, val pixels: IntArray)

    private companion object {
        const val TAG = "focus-target"
        const val MIN_RING_PIXELS = 100
    }
}
