package ai.calistir.app

import ai.calistir.app.boot.BOOT_MS
import ai.calistir.app.boot.BootGate
import ai.calistir.design.themes.CalistirTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class BootGateTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `boot hides content until the hard cut`() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CalistirTheme {
                BootGate(reduceMotion = false) { androidx.compose.material3.Text("APP") }
            }
        }
        compose.onNodeWithText("APP").assertDoesNotExist()
        compose.mainClock.advanceTimeBy(BOOT_MS + 50)
        compose.onNodeWithText("APP").assertExists()
    }

    @Test
    fun `reduce motion skips the splash`() {
        compose.setContent {
            CalistirTheme(reduceMotion = true) {
                BootGate(reduceMotion = true) { androidx.compose.material3.Text("APP") }
            }
        }
        compose.onNodeWithText("APP").assertExists()
    }
}
