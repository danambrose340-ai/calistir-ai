package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import ai.feature.lock.decoy.DecoyScreen
import ai.feature.lock.decoy.DecoyState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The reference screen must put its first frame on screen inside 400 ms on
 * every theme. One composition absorbs the JVM and Robolectric cold start,
 * then every theme is timed through a state swap plus idle. Results land in
 * build/first-frame.txt.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w480dp-h800dp-xhdpi")
class FirstFrameTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun firstFrameUnder400ms() {
        var theme by mutableStateOf<Theme>(Theme.Mono)

        // Warm-up: cold Compose/Robolectric boot is JVM-wide, not a frame cost.
        compose.setContent {
            CalistirTheme(theme) {
                DecoyScreen(state = DecoyState(), modifier = Modifier.fillMaxSize())
            }
        }
        compose.waitForIdle()

        val results = mutableListOf<Pair<String, Long>>()
        Theme.all.forEach { chosen ->
            val start = System.nanoTime()
            compose.runOnUiThread { theme = chosen }
            compose.waitForIdle()
            results += chosen.id to (System.nanoTime() - start) / 1_000_000
        }

        val report = buildString {
            results.forEach { (id, millis) -> appendLine("$id ${millis}ms") }
            appendLine("max ${results.maxOf { it.second }}ms")
        }
        val file = File("build/first-frame.txt")
        file.parentFile?.mkdirs()
        file.writeText(report)
        // Unit tests run from the module directory; also drop it in the root build.
        val rootFile = File("../../build/first-frame.txt")
        rootFile.parentFile?.mkdirs()
        rootFile.writeText(report)

        val over = results.filter { it.second >= 400 }
        assertTrue(
            "first frame over 400 ms: ${over.joinToString { "${it.first} ${it.second}ms" }}",
            over.isEmpty(),
        )
    }
}
