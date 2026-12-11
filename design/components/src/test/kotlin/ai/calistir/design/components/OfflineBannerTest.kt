package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.tokens.WireTokens
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders, truncates, announces and fires the offline strip. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class OfflineBannerTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun mount(content: @Composable () -> Unit) {
        compose.setContent { CalistirTheme(Theme.Wire) { content() } }
        compose.waitForIdle()
    }

    @Test
    fun `renders the offline severity and detail`() {
        mount { OfflineBanner(detail = "Cached tiles only.") }
        compose.onNodeWithText("OFFLINE", substring = true).assertExists()
        compose.onNodeWithText("Cached tiles only.").assertExists()
        compose.onNodeWithTag(OFFLINE_BANNER_TAG)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun `long detail truncates before the retry`() {
        val long = "Local data only until the relay returns; cached tiles stay readable meanwhile."
        mount { Box(Modifier.width(220.dp)) { OfflineBanner(detail = long, retry = {}) } }
        val banner = compose.onNodeWithTag(OFFLINE_BANNER_TAG).fetchSemanticsNode().boundsInRoot
        val retry = compose.onNodeWithText("RETRY").fetchSemanticsNode().boundsInRoot
        val detail = compose.onNodeWithText(long, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(detail.right <= retry.left + 1f, "detail underlaps RETRY")
        assertTrue(detail.right <= banner.right + 1f, "detail escapes the banner")
        assertTrue(detail.height < banner.height, "detail wrapped to a second line")
    }

    @Test
    fun `retry fires`() {
        var fired = 0
        mount { OfflineBanner(retry = { fired++ }) }
        compose.onNodeWithText("RETRY").performClick()
        compose.waitForIdle()
        assertEquals(1, fired)
    }

    @Test
    fun `retry keeps the 48 dp target while disabled`() {
        mount { OfflineBanner(state = ControlState.Disabled, retry = {}) }
        compose.onNodeWithTag(OFFLINE_BANNER_TAG).assertHeightIsAtLeast(48.dp)
        compose.onNodeWithText("RETRY").assertHeightIsAtLeast(48.dp).assertIsNotEnabled()
    }

    @Test
    fun `banner sits on sunken ground with a bottom hairline`() {
        mount { OfflineBanner(retry = {}) }
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        val banner = compose.onNodeWithTag(OFFLINE_BANNER_TAG).fetchSemanticsNode().boundsInRoot
        val fill = pixels[(banner.top.toInt() + banner.height.toInt() / 2) * bitmap.width + 2]
        assertEquals(WireTokens.colors.sunken.toArgb(), fill, "banner is not sunken")
        val bottomPad = with(compose.density) { 8.dp.toPx() }.toInt()
        val hair = pixels[(banner.bottom.toInt() + bottomPad - 1) * bitmap.width + bitmap.width / 2]
        assertEquals(WireTokens.colors.bracket.toArgb(), hair, "bottom hairline missing")
        bitmap.recycle()
    }
}
