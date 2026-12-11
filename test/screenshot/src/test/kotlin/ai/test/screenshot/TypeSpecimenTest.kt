package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.components.TypeSpecimenSheet
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The type sheet is a signed artifact: one per theme, pinned. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class TypeSpecimenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun specimen() {
        var theme by mutableStateOf<Theme>(Theme.Wire)
        compose.setContent { TypeSpecimenSheet(theme) }
        listOf(
            "wire" to Theme.Wire, "atlas" to Theme.Atlas, "high_contrast" to Theme.HighContrast,
            "dim" to Theme.Dim, "miami" to Theme.Miami, "mono" to Theme.Mono,
        ).forEach { (name, chosen) ->
            compose.runOnUiThread { theme = chosen }
            compose.waitForIdle()
            val file = File("src/test/screenshots/specimen/$name.png")
            file.parentFile?.mkdirs()
            compose.onRoot().captureRoboImage(file.path)
        }
    }
}
