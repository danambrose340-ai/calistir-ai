package ai.calistir.app.scaffold

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Shell geometry: landscape rail, portrait rail, action placement, overflow. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = LANDSCAPE)
class LandscapeShellTest {
    @get:Rule
    val compose = createComposeRule()

    private fun mountShell(header: Boolean = false) {
        compose.setContent {
            CalistirTheme(Theme.Wire) {
                BaseScreen(
                    title = SHELL_TITLE,
                    header = if (header) {
                        { Box(Modifier.size(PROBE_HEADER_W, PROBE_HEADER_H).testTag(PROBE_HEADER)) }
                    } else {
                        null
                    },
                    action = {
                        Box(Modifier.size(PROBE_ACTION_W, PROBE_ACTION_H).testTag(PROBE_ACTION))
                    },
                ) {
                    Box(Modifier.fillMaxWidth().height(PROBE_CONTENT_H).testTag(PROBE_CONTENT))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun mountStub() {
        compose.setContent {
            CalistirTheme(Theme.Wire) { StubScreen(SHELL_TITLE) }
        }
        compose.waitForIdle()
    }

    private fun bounds(tag: String): DpRect = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun root(): DpRect = compose.onRoot().getUnclippedBoundsInRoot()

    private fun centerX(rect: DpRect): Dp = (rect.left + rect.right) * 0.5f

    @Test
    fun `landscape rail is a tall left column with the action in the bottom half`() {
        mountShell()
        val root = root()
        val rail = bounds(RAIL_TAG)
        compose.onNodeWithContentDescription(RAIL_LABEL).assertExists()
        assertTrue(rail.height > root.height * 0.8f, "rail too short: ${rail.height} of ${root.height}")
        assertTrue(rail.width <= RAIL_MAX, "rail too wide: ${rail.width}")
        assertTrue(centerX(rail) < root.width * 0.2f, "rail not left: ${centerX(rail)}")
        val content = bounds(CONTENT_TAG)
        assertTrue(content.left > rail.right, "content overlaps the rail")
        val action = bounds(ACTION_TAG)
        assertTrue(action.top > root.height * 0.5f, "action not in the bottom half: ${action.top}")
        assertTrue(action.bottom <= root.bottom + TOLERANCE, "action past the bottom: ${action.bottom}")
        assertTrue(action.height >= ACTION_MIN, "action slot under 48 dp: ${action.height}")
    }

    @Test
    @Config(qualifiers = PORTRAIT)
    fun `portrait rail is a wide top row`() {
        mountShell()
        val root = root()
        val rail = bounds(RAIL_TAG)
        compose.onNodeWithContentDescription(RAIL_LABEL).assertExists()
        assertTrue(rail.width > rail.height * 4, "rail not wide: ${rail.width}x${rail.height}")
        assertTrue(rail.width > root.width * 0.8f, "rail too narrow: ${rail.width} of ${root.width}")
        assertTrue(rail.top < root.height * 0.15f, "rail not at the top: ${rail.top}")
        val content = bounds(CONTENT_TAG)
        assertTrue(content.top >= rail.bottom, "content above the rail bottom")
    }

    @Test
    fun `landscape regions stay inside the root`() {
        mountShell(header = true)
        assertRegionsInsideRoot()
    }

    @Test
    @Config(qualifiers = PORTRAIT)
    fun `portrait regions stay inside the root`() {
        mountShell(header = true)
        assertRegionsInsideRoot()
    }

    @Test
    fun `stub switcher sits in the header row and swaps the body`() {
        mountStub()
        val header = bounds(HEADER_TAG)
        val switcher = compose.onNodeWithText("EMPTY").getUnclippedBoundsInRoot()
        assertTrue(switcher.top >= header.top - TOLERANCE, "switcher above the header")
        assertTrue(switcher.bottom <= header.bottom + TOLERANCE, "switcher below the header")
        compose.onNodeWithText("ERROR").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("stub error on shell test").assertExists()
    }

    @Test
    @Config(qualifiers = PORTRAIT)
    fun `stub header fits the narrow portrait screen`() {
        mountStub()
        val root = root()
        listOf("EMPTY", "LOADING", "ERROR", "CONTENT").forEach { label ->
            val cell = compose.onNodeWithText(label).getUnclippedBoundsInRoot()
            assertTrue(cell.left >= root.left + TOLERANCE, "$label past the left edge: ${cell.left}")
            assertTrue(cell.right <= root.right - TOLERANCE, "$label past the right edge: ${cell.right}")
        }
    }

    @Test
    @Config(qualifiers = WIDE)
    fun `stub content is capped and centred on a wide screen`() {
        mountStub()
        val column = bounds(CONTENT_TAG)
        val content = compose.onNodeWithTag(STUB_CONTENT_TAG).getUnclippedBoundsInRoot()
        assertTrue(content.width <= CAPPED_WIDTH + TOLERANCE, "content not capped: ${content.width}")
        assertTrue(abs(centerX(content).value - centerX(column).value) <= TOLERANCE.value, "content not centred")
    }

    private fun assertRegionsInsideRoot() {
        val root = root()
        listOf(RAIL_TAG, HEADER_TAG, CONTENT_TAG, ACTION_TAG).forEach { tag ->
            val region = bounds(tag)
            assertTrue(region.left >= root.left - TOLERANCE, "$tag left past the root: ${region.left}")
            assertTrue(region.right <= root.right + TOLERANCE, "$tag right past the root: ${region.right}")
            assertTrue(region.top >= root.top - TOLERANCE, "$tag top past the root: ${region.top}")
            assertTrue(region.bottom <= root.bottom + TOLERANCE, "$tag bottom past the root: ${region.bottom}")
        }
    }
}

private const val SHELL_TITLE = "shell test"
private const val LANDSCAPE = "w640dp-h320dp-xhdpi"
private const val PORTRAIT = "w320dp-h640dp-xhdpi"
private const val WIDE = "w900dp-h400dp-xhdpi"
private const val PROBE_HEADER = "probe-header"
private const val PROBE_ACTION = "probe-action"
private const val PROBE_CONTENT = "probe-content"

private val PROBE_HEADER_W = 100.dp
private val PROBE_HEADER_H = 40.dp
private val PROBE_ACTION_W = 120.dp
private val PROBE_ACTION_H = 48.dp
private val PROBE_CONTENT_H = 24.dp
private val CAPPED_WIDTH = 576.dp
private val TOLERANCE = 1.dp
private val RAIL_MAX = 49.dp
private val ACTION_MIN = 47.dp
