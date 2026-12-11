package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.tokens.WirePalette
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Editing, clamping, clearing, IME, error paint and disabled target of the field. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class FieldTextTest {

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun mount(content: @Composable () -> Unit) {
        compose.setContent { CalistirTheme(Theme.Wire) { content() } }
        compose.waitForIdle()
    }


    @Test
    fun `typing reports every edit`() {
        var value by mutableStateOf("")
        mount { FieldText(value, "Floor price", onValueChange = { value = it }) }
        compose.onNode(hasSetTextAction()).performTextInput("12")
        compose.waitForIdle()
        assertEquals("12", value)
    }

    @Test
    fun `maxLength clamps typed and replaced text`() {
        var value by mutableStateOf("")
        mount { FieldText(value, "PLATE", maxLength = 3, onValueChange = { value = it }) }
        val field = compose.onNode(hasSetTextAction())
        field.performTextInput("ABCDEF")
        compose.waitForIdle()
        assertEquals("ABC", value)
        field.performTextReplacement("WXYZ")
        compose.waitForIdle()
        assertEquals("WXY", value)
    }

    @Test
    fun `clear empties a non-empty editable field`() {
        var value by mutableStateOf("34 ABC 123")
        mount { FieldText(value, "PLATE", onValueChange = { value = it }) }
        compose.onNodeWithContentDescription("Clear", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        assertEquals("", value)
    }

    @Test
    fun `ime action fires the callback`() {
        var fired = 0
        mount { FieldText("12", "PLATE", onImeAction = { fired++ }) }
        compose.onNode(hasSetTextAction()).performImeAction()
        compose.waitForIdle()
        assertEquals(1, fired)
    }

    @Test
    fun `error paints the alarm frame over the shell border`() {
        var error by mutableStateOf<String?>(null)
        compose.setContent {
            CalistirTheme(Theme.Wire) {
                Box(Modifier.fillMaxSize().background(WirePalette.ink)) {
                    FieldText("12", "PLATE", state = ControlState.Focus, error = error)
                }
            }
        }
        compose.waitForIdle()
        val plain = CapturePixels()
        compose.runOnUiThread { error = "Below the market floor." }
        compose.waitForIdle()
        val alarmed = CapturePixels()

        assertEquals(plain.width, alarmed.width)
        val alarm = WirePalette.alarm.toArgb()
        val band = 1..3
        val left = plain.width / 10
        val right = plain.width * 9 / 10
        var inspected = 0
        var hits = 0
        for (y in band) {
            for (x in left until right) {
                val index = y * plain.width + x
                inspected++
                if (plain.buffer[index] != alarmed.buffer[index] && alarmed.buffer[index] == alarm) hits++
            }
        }
        assertTrue(inspected > 0, "no frame pixels sampled")
        assertEquals(inspected, hits, "alarm frame did not win the whole top border")
    }

    @Test
    fun `error exposes copy and error semantics`() {
        mount { FieldText("12", "PLATE", error = "Below the market floor.") }
        compose.onNodeWithTag(FIELD_TEXT_TAG)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Below the market floor."))
        compose.onNodeWithText("Below the market floor.").assertExists()
    }

    @Test
    fun `disabled keeps the target and hides clear`() {
        mount { FieldText("34 ABC 123", "PLATE", state = ControlState.Disabled, onValueChange = {}) }
        compose.onNodeWithTag(FIELD_TEXT_TAG).assertHeightIsAtLeast(48.dp)
        compose.onNodeWithText("34 ABC 123").assertIsNotEnabled()
        compose.onAllNodesWithContentDescription("Clear", useUnmergedTree = true).assertCountEquals(0)
    }

    private fun CapturePixels(): Shot {
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        bitmap.recycle()
        return Shot(bitmap.width, pixels)
    }

    private class Shot(val width: Int, val buffer: IntArray)
}
