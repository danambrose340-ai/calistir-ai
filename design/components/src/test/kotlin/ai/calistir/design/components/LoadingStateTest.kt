package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Skeleton shape, stepped shimmer and the reduce-motion freeze. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class LoadingStateTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun mount(reduceMotion: Boolean = false, content: @Composable () -> Unit) {
        compose.setContent {
            CalistirTheme(Theme.Wire, reduceMotion = reduceMotion) {
                Box(Modifier.fillMaxSize()) { content() }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `skeleton draws three stepped rows`() {
        mount { LoadingState(skeleton = true) }
        val rows = compose.onAllNodesWithTag(SKELETON_ROW_TAG).fetchSemanticsNodes()
        assertEquals(3, rows.size)
        rows.indices.forEach {
            compose.onAllNodesWithTag(SKELETON_ROW_TAG)[it].assertHeightIsAtLeast(48.dp)
        }
        val widths = rows.map { it.boundsInRoot.width }
        assertEquals(0.72f, widths[1] / widths[0], 0.02f)
        assertEquals(0.48f, widths[2] / widths[0], 0.02f)
    }

    @Test
    fun `travel path keeps the working label`() {
        mount { LoadingState() }
        compose.onNodeWithText("WORKING").assertExists()
    }

    @Test
    fun `reduce motion holds the shimmer at half`() {
        compose.mainClock.autoAdvance = false
        mount(reduceMotion = true) { LoadingState(skeleton = true) }
        val first = capture()
        compose.mainClock.advanceTimeBy(1200)
        compose.waitForIdle()
        val second = capture()
        assertTrue(first.contentEquals(second), "reduced shimmer moved")
    }

    @Test
    fun `motion steps the shimmer`() {
        compose.mainClock.autoAdvance = false
        mount { LoadingState(skeleton = true) }
        val first = capture()
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        val second = capture()
        assertTrue(!first.contentEquals(second), "shimmer did not move")
    }

    private fun capture(): IntArray {
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        bitmap.recycle()
        return pixels
    }
}
