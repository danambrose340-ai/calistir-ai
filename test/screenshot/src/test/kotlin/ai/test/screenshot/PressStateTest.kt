package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.KeyCell
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Interaction must paint. A key held down has to differ from the same key at
 * rest, without the caller faking ControlState.Press.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class PressStateTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun heldKeyDiffersFromIdle() {
        compose.setContent {
            CalistirTheme(Theme.Wire) {
                val tokens = LocalCalistirTokens.current
                Box(Modifier.fillMaxSize().background(tokens.colors.bg), contentAlignment = Alignment.Center) {
                    KeyCell("7", hint = "seven", onClick = {})
                }
            }
        }
        val idle = File("src/test/screenshots/interaction/key-idle.png")
        val pressed = File("src/test/screenshots/interaction/key-pressed.png")
        idle.parentFile?.mkdirs()
        compose.onRoot().captureRoboImage(idle.path)
        compose.onNodeWithContentDescription("seven").performTouchInput { down(Offset(center.x, center.y)) }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage(pressed.path)
        compose.onNodeWithContentDescription("seven").performTouchInput { up() }

        val idlePixels = idle.readBytes()
        val pressedPixels = pressed.readBytes()
        check(!idlePixels.contentEquals(pressedPixels)) { "press state painted nothing" }
        check(ControlState.Idle != ControlState.Press)
    }
}
