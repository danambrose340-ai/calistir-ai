package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.components.ComponentGallery
import ai.calistir.design.themes.CalistirTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** All 35 components, all four states, six themes, 320 and 480 dp. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GalleryScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private fun shoot(theme: Theme) {
        compose.setContent {
            CalistirTheme(theme, freezeMotion = true) {
                Box(Modifier.fillMaxSize().background(ai.calistir.design.tokens.tokensFor(theme).colors.bg)) {
                    ComponentGallery(Modifier.fillMaxSize())
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage()
    }

    @Test @Config(qualifiers = "w320dp-h12000dp-xhdpi") fun gallery_wire_320() = shoot(Theme.Wire)
    @Test @Config(qualifiers = "w480dp-h12000dp-xhdpi") fun gallery_wire_480() = shoot(Theme.Wire)
    @Test @Config(qualifiers = "w320dp-h12000dp-xhdpi") fun gallery_atlas_320() = shoot(Theme.Atlas)
    @Test @Config(qualifiers = "w480dp-h12000dp-xhdpi") fun gallery_atlas_480() = shoot(Theme.Atlas)
    @Test @Config(qualifiers = "w320dp-h12000dp-xhdpi") fun gallery_high_contrast_320() = shoot(Theme.HighContrast)
    @Test @Config(qualifiers = "w480dp-h12000dp-xhdpi") fun gallery_high_contrast_480() = shoot(Theme.HighContrast)
    @Test @Config(qualifiers = "w320dp-h12000dp-xhdpi") fun gallery_dim_320() = shoot(Theme.Dim)
    @Test @Config(qualifiers = "w480dp-h12000dp-xhdpi") fun gallery_dim_480() = shoot(Theme.Dim)
    @Test @Config(qualifiers = "w320dp-h12000dp-xhdpi") fun gallery_miami_320() = shoot(Theme.Miami)
    @Test @Config(qualifiers = "w480dp-h12000dp-xhdpi") fun gallery_miami_480() = shoot(Theme.Miami)
    @Test @Config(qualifiers = "w320dp-h12000dp-xhdpi") fun gallery_mono_320() = shoot(Theme.Mono)
    @Test @Config(qualifiers = "w480dp-h12000dp-xhdpi") fun gallery_mono_480() = shoot(Theme.Mono)
}
