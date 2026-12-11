package ai.test.screenshot

import ai.calistir.app.nav.allRoutes
import ai.calistir.app.scaffold.StubScreen
import ai.calistir.core.model.Theme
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

/** Every route stub at the 320 dp floor and 480 dp ceiling, WIRE theme. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenMatrixTest {
    @get:Rule
    val compose = createComposeRule()

    private fun shoot(path: String) {
        compose.setContent {
            CalistirTheme(Theme.Wire) {
                Box(Modifier.fillMaxSize().background(ai.calistir.design.tokens.tokensFor(Theme.Wire).colors.bg)) {
                    StubScreen(title = path)
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage()
    }

    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_0_320() = shoot(allRoutes[0].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_0_480() = shoot(allRoutes[0].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_1_320() = shoot(allRoutes[1].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_1_480() = shoot(allRoutes[1].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_2_320() = shoot(allRoutes[2].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_2_480() = shoot(allRoutes[2].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_3_320() = shoot(allRoutes[3].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_3_480() = shoot(allRoutes[3].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_4_320() = shoot(allRoutes[4].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_4_480() = shoot(allRoutes[4].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_5_320() = shoot(allRoutes[5].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_5_480() = shoot(allRoutes[5].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_6_320() = shoot(allRoutes[6].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_6_480() = shoot(allRoutes[6].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_7_320() = shoot(allRoutes[7].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_7_480() = shoot(allRoutes[7].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_8_320() = shoot(allRoutes[8].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_8_480() = shoot(allRoutes[8].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_9_320() = shoot(allRoutes[9].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_9_480() = shoot(allRoutes[9].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_10_320() = shoot(allRoutes[10].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_10_480() = shoot(allRoutes[10].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_11_320() = shoot(allRoutes[11].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_11_480() = shoot(allRoutes[11].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_12_320() = shoot(allRoutes[12].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_12_480() = shoot(allRoutes[12].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_13_320() = shoot(allRoutes[13].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_13_480() = shoot(allRoutes[13].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_14_320() = shoot(allRoutes[14].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_14_480() = shoot(allRoutes[14].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_15_320() = shoot(allRoutes[15].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_15_480() = shoot(allRoutes[15].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_16_320() = shoot(allRoutes[16].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_16_480() = shoot(allRoutes[16].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_17_320() = shoot(allRoutes[17].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_17_480() = shoot(allRoutes[17].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_18_320() = shoot(allRoutes[18].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_18_480() = shoot(allRoutes[18].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_19_320() = shoot(allRoutes[19].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_19_480() = shoot(allRoutes[19].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_20_320() = shoot(allRoutes[20].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_20_480() = shoot(allRoutes[20].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_21_320() = shoot(allRoutes[21].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_21_480() = shoot(allRoutes[21].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_22_320() = shoot(allRoutes[22].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_22_480() = shoot(allRoutes[22].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_23_320() = shoot(allRoutes[23].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_23_480() = shoot(allRoutes[23].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_24_320() = shoot(allRoutes[24].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_24_480() = shoot(allRoutes[24].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_25_320() = shoot(allRoutes[25].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_25_480() = shoot(allRoutes[25].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_26_320() = shoot(allRoutes[26].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_26_480() = shoot(allRoutes[26].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_27_320() = shoot(allRoutes[27].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_27_480() = shoot(allRoutes[27].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_28_320() = shoot(allRoutes[28].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_28_480() = shoot(allRoutes[28].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_29_320() = shoot(allRoutes[29].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_29_480() = shoot(allRoutes[29].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_30_320() = shoot(allRoutes[30].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_30_480() = shoot(allRoutes[30].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_31_320() = shoot(allRoutes[31].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_31_480() = shoot(allRoutes[31].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_32_320() = shoot(allRoutes[32].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_32_480() = shoot(allRoutes[32].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_33_320() = shoot(allRoutes[33].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_33_480() = shoot(allRoutes[33].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_34_320() = shoot(allRoutes[34].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_34_480() = shoot(allRoutes[34].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_35_320() = shoot(allRoutes[35].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_35_480() = shoot(allRoutes[35].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_36_320() = shoot(allRoutes[36].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_36_480() = shoot(allRoutes[36].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_37_320() = shoot(allRoutes[37].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_37_480() = shoot(allRoutes[37].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_38_320() = shoot(allRoutes[38].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_38_480() = shoot(allRoutes[38].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_39_320() = shoot(allRoutes[39].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_39_480() = shoot(allRoutes[39].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_40_320() = shoot(allRoutes[40].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_40_480() = shoot(allRoutes[40].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_41_320() = shoot(allRoutes[41].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_41_480() = shoot(allRoutes[41].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_42_320() = shoot(allRoutes[42].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_42_480() = shoot(allRoutes[42].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_43_320() = shoot(allRoutes[43].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_43_480() = shoot(allRoutes[43].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_44_320() = shoot(allRoutes[44].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_44_480() = shoot(allRoutes[44].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_45_320() = shoot(allRoutes[45].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_45_480() = shoot(allRoutes[45].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_46_320() = shoot(allRoutes[46].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_46_480() = shoot(allRoutes[46].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_47_320() = shoot(allRoutes[47].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_47_480() = shoot(allRoutes[47].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_48_320() = shoot(allRoutes[48].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_48_480() = shoot(allRoutes[48].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_49_320() = shoot(allRoutes[49].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_49_480() = shoot(allRoutes[49].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_50_320() = shoot(allRoutes[50].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_50_480() = shoot(allRoutes[50].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_51_320() = shoot(allRoutes[51].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_51_480() = shoot(allRoutes[51].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_52_320() = shoot(allRoutes[52].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_52_480() = shoot(allRoutes[52].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_53_320() = shoot(allRoutes[53].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_53_480() = shoot(allRoutes[53].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_54_320() = shoot(allRoutes[54].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_54_480() = shoot(allRoutes[54].path)
    @Test @Config(qualifiers = "w320dp-h640dp-xhdpi") fun route_55_320() = shoot(allRoutes[55].path)
    @Test @Config(qualifiers = "w480dp-h800dp-xhdpi") fun route_55_480() = shoot(allRoutes[55].path)
}
