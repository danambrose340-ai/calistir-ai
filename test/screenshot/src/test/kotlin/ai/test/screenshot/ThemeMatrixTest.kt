package ai.test.screenshot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Six themes at the 320 dp floor and the 480 dp ceiling. Baselines live in
 * src/test/screenshots and are verified in CI.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeMatrixTest {

    @get:Rule
    val compose = createComposeRule()

    private data class Palette(val ground: Color, val text: Color, val dim: Color)

    private val palettes = mapOf(
        "wire" to Palette(Color(0xFF07090A), Color(0xFFEDF1F2), Color(0xFF9AA5A8)),
        "atlas" to Palette(Color(0xFF0C0E0F), Color(0xFFF2F3F3), Color(0xFFA3A9AC)),
        "high_contrast" to Palette(Color(0xFF000000), Color(0xFFFFFFFF), Color(0xFFC8C8C8)),
        "dim" to Palette(Color(0xFF101112), Color(0xFFD5D8D9), Color(0xFF939899)),
        "miami" to Palette(Color(0xFF0B0F1A), Color(0xFFF6F1FF), Color(0xFFA9A6BD)),
        "mono" to Palette(Color(0xFF0B0B0B), Color(0xFFE8E8E8), Color(0xFFA6A6A6)),
    )

    private fun shoot(theme: String) {
        val palette = palettes.getValue(theme)
        compose.setContent {
            Column(
                modifier = Modifier.fillMaxSize().background(palette.ground).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("CALISTIR AI", color = palette.text)
                Text("$theme placeholder", color = palette.dim)
            }
        }
        compose.onRoot().captureRoboImage()
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun wire_320() = shoot("wire")
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun wire_480() = shoot("wire")
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun atlas_320() = shoot("atlas")
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun atlas_480() = shoot("atlas")
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun high_contrast_320() = shoot("high_contrast")
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun high_contrast_480() = shoot("high_contrast")
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun dim_320() = shoot("dim")
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun dim_480() = shoot("dim")
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun miami_320() = shoot("miami")
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun miami_480() = shoot("miami")
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun mono_320() = shoot("mono")
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun mono_480() = shoot("mono")
}
