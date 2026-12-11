package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import ai.feature.lock.decoy.DecoyScreen
import ai.feature.lock.decoy.DecoyState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The decoy at three font scales plus an RTL pass, at the narrow rail. Proves
 * the calculator survives dynamic type without spilling text out of a cell or
 * chip, and that mirrored layout changes nothing but order.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w320dp-h640dp-xhdpi")
class DecoyScaleMatrixTest {

    @get:Rule
    val compose = createComposeRule()

    private data class Pass(val scale: Float, val direction: LayoutDirection, val label: String)

    private data class Case(val name: String, val state: DecoyState)

    private val cases = listOf(
        Case("idle", DecoyState()),
        Case("error", DecoyState(entry = "4 × 18.5", error = "Cannot divide by zero")),
    )

    private val passes = listOf(
        Pass(1.0f, LayoutDirection.Ltr, "ltr"),
        Pass(1.3f, LayoutDirection.Ltr, "ltr"),
        Pass(2.0f, LayoutDirection.Ltr, "ltr"),
        Pass(1.0f, LayoutDirection.Rtl, "rtl"),
    )

    @Test
    fun decoySurvivesScaleAndRtl() {
        var scale by mutableStateOf(1.0f)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        var state by mutableStateOf(cases.first().state)
        compose.setContent {
            val base = LocalDensity.current
            CalistirTheme(Theme.Wire) {
                CompositionLocalProvider(
                    LocalDensity provides Density(base.density, fontScale = scale),
                    LocalLayoutDirection provides direction,
                ) {
                    DecoyScreen(state = state, modifier = Modifier.fillMaxSize())
                }
            }
        }
        val failures = mutableListOf<String>()
        var inspected = 0
        passes.forEach { pass ->
            cases.forEach { case ->
                compose.runOnUiThread {
                    scale = pass.scale
                    direction = pass.direction
                    state = case.state
                }
                compose.waitForIdle()
                inspected += inspect(pass, case, failures)
                capture(pass, case)
            }
        }
        assertTrue("no text nodes were inspected", inspected > 0)
        assertTrue(
            "${failures.size} text node(s) overflow their parent:\n" + failures.joinToString("\n"),
            failures.isEmpty(),
        )
    }

    private fun inspect(pass: Pass, case: Case, failures: MutableList<String>): Int {
        val nodes = compose
            .onAllNodes(hasText(text = "", substring = true), useUnmergedTree = true)
            .fetchSemanticsNodes()
        nodes.forEach { node ->
            val parent = node.parent ?: return@forEach
            val inner = node.boundsInRoot
            val outer = parent.boundsInRoot
            val text = node.config.getOrNull(SemanticsProperties.Text)
                ?.joinToString(" ") { it.text }
                ?: "<text>"
            val fits = inner.left >= outer.left - BOUNDS_SLOP &&
                inner.top >= outer.top - BOUNDS_SLOP &&
                inner.right <= outer.right + BOUNDS_SLOP &&
                inner.bottom <= outer.bottom + BOUNDS_SLOP
            if (!fits) {
                failures += "scale ${pass.scale}/${pass.label}/${case.name}: \"$text\" $inner outside parent $outer"
            }
        }
        return nodes.size
    }

    private fun capture(pass: Pass, case: Case) {
        val file = File("src/test/screenshots/decoy-scale/${pass.scale}/${pass.label}-${case.name}.png")
        file.parentFile?.mkdirs()
        compose.onRoot().captureRoboImage(file.path)
    }

    private companion object {
        const val BOUNDS_SLOP = 1f
    }
}
