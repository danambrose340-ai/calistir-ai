package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import ai.feature.lock.decoy.DecoyScreen
import ai.feature.lock.decoy.DecoyState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The reference screen at both width rails, four states, six themes. This is
 * the canonical snapshot set later screens copy.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class DecoyScreen320Test : DecoyMatrix("320")

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w480dp-h800dp-xhdpi")
class DecoyScreen480Test : DecoyMatrix("480")

abstract class DecoyMatrix(private val width: String) {

    @get:Rule
    val compose = createComposeRule()

    private data class Shot(val name: String, val state: DecoyState)

    private val states = listOf(
        Shot("idle", DecoyState()),
        Shot("entry", DecoyState(entry = "18.5", tokens = listOf("4", "×"))),
        Shot("error", DecoyState(entry = "0", error = "Cannot divide by zero")),
        Shot("memory", DecoyState(entry = "240", memory = "120")),
    )

    private val themes = listOf(
        "wire" to Theme.Wire,
        "atlas" to Theme.Atlas,
        "high_contrast" to Theme.HighContrast,
        "dim" to Theme.Dim,
        "miami" to Theme.Miami,
        "mono" to Theme.Mono,
    )

    @Test
    fun decoyMatrix() {
        var theme by mutableStateOf<Theme>(Theme.Wire)
        var shot by mutableStateOf(states.first())
        compose.setContent {
            CalistirTheme(theme, freezeMotion = true) {
                Surface(shot)
            }
        }
        themes.forEach { (label, chosen) ->
            states.forEach { candidate ->
                compose.runOnUiThread { theme = chosen; shot = candidate }
                compose.waitForIdle()
                capture("$width/${candidate.name}-$label")
            }
        }
    }

    @Composable
    private fun Surface(current: Shot) {
        DecoyScreen(state = current.state, modifier = Modifier.fillMaxSize())
    }

    private fun capture(name: String) {
        val file = File("src/test/screenshots/decoy/$name.png")
        file.parentFile?.mkdirs()
        compose.onRoot().captureRoboImage(file.path)
    }
}
