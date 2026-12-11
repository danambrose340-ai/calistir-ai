package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.MapField
import ai.calistir.design.components.MeterBar
import ai.calistir.design.components.MeterSegment
import ai.calistir.design.components.MeterTone
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Every palette run through real components at the 320 dp floor and the
 * 480 dp ceiling. A theme is only shipped if this sheet is legible.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeMatrixTest {

    @get:Rule
    val compose = createComposeRule()

    private val themes = mapOf(
        "wire" to Theme.Wire,
        "atlas" to Theme.Atlas,
        "high_contrast" to Theme.HighContrast,
        "dim" to Theme.Dim,
        "miami" to Theme.Miami,
        "mono" to Theme.Mono,
    )

    private fun shoot(theme: String) {
        compose.setContent {
            CalistirTheme(themes.getValue(theme), freezeMotion = true) {
                val tokens = LocalCalistirTokens.current
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(tokens.colors.bg)
                        .padding(tokens.metrics.gutter),
                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                        ThemeSwatch(tokens.colors.bg)
                        ThemeSwatch(tokens.colors.surface)
                        ThemeSwatch(tokens.colors.text)
                        ThemeSwatch(tokens.colors.action)
                        ThemeSwatch(tokens.colors.alarm)
                        ThemeSwatch(tokens.colors.motion)
                    }
                    MicroLabel("$theme / TOKEN SHEET")
                    DisplayValue("€ 1 280", "TODAY / 14 SALES")
                    MeterBar(
                        segments = listOf(
                            MeterSegment(MeterTone.ON_HAND, 12),
                            MeterSegment(MeterTone.RESERVED, 3),
                            MeterSegment(MeterTone.FREE, 5),
                        ),
                    )
                    Panel {
                        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                            BodyText("Two tenths at the floor, counters at 120.")
                            NumeralText("02:41", color = tokens.colors.alarm)
                        }
                    }
                    MapField(
                        modifier = Modifier.fillMaxWidth().height(tokens.metrics.space48 * 4),
                    )
                    PrimaryAction("ACKNOWLEDGE")
                }
            }
        }
        compose.waitForIdle()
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

@androidx.compose.runtime.Composable
private fun RowScope.ThemeSwatch(colour: Color) {
    Box(Modifier.weight(1f).height(24.dp).background(colour))
}
