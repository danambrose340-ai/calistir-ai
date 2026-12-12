package ai.test.screenshot

import ai.calistir.core.model.Theme
import ai.calistir.design.components.*
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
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
 * Canonical component gallery. WIRE renders all four states; the other five
 * themes render idle. A component missing from this list is not shipped.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h720dp-xhdpi")
class ComponentGalleryTest {

    @get:Rule
    val compose = createComposeRule()

    private data class Entry(val name: String, val content: @Composable (ControlState) -> Unit)

    private val entries = listOf(
        Entry("chrome-rail") { state -> ChromeRail(variant = RailVariant.TOP, state = state) },
        Entry("bracket-frame") { state -> BracketFrame(state = state) { NumeralText("12:04") } },
        Entry("scanline-layer") { state -> ScanlineLayer { Panel(state = state) { BodyText("GROUND") } } },
        Entry("panel") { state -> Panel(state = state) { BodyText("PANEL") } },
        Entry("section-rule") { state -> SectionRule("SECTION", state = state) },
        Entry("meter-bar") { state ->
            MeterBar(
                segments = listOf(MeterSegment(MeterTone.ON_HAND, 12), MeterSegment(MeterTone.RESERVED, 3), MeterSegment(MeterTone.FREE, 5)),
                state = state,
            )
        },
        Entry("map-field") { state -> MapField(Modifier.fillMaxWidth().height(220.dp), state = state) },
        Entry("display-value") { state -> DisplayValue("42.00", "DEG", state = state) },
        Entry("numeral") { state -> NumeralText("1 204.50", state = state) },
        Entry("micro-label") { state -> MicroLabel("STOCK / UNIT", state = state) },
        Entry("body-text") { state -> BodyText("Two tenths at the floor.", state = state) },
        Entry("meta-text") { state -> MetaText("STATIONARY HOLD / 3 min", state = state) },
        Entry("primary-action") { state -> PrimaryAction("ACKNOWLEDGE", state = state) },
        Entry("secondary-action") { state -> SecondaryAction("COUNTER", state = state) },
        Entry("ghost-action") { state -> GhostAction("SKIP", state = state) },
        Entry("danger-action") { state -> DangerAction("BURN", state = state) },
        Entry("icon-action") { state -> IconAction("×", "Clear", state = state) },
        Entry("action-bar") { state -> ActionBar { GhostAction("SKIP", state = state); SecondaryAction("HOLD", state = state) } },
        Entry("key-cell") { state -> KeyCell("7", hint = "seven", state = state) },
        Entry("keypad-grid") { state -> KeypadGrid(demoRows, state = state) },
        Entry("toggle-row") { state -> ToggleRow("Overlay alerts", checked = true, state = state) },
        Entry("slider-row") { state -> SliderRow("Detour cap", fraction = 0.6f, state = state) },
        Entry("segmented-control") { state -> SegmentedControl(listOf("Tenth", "Half"), selectedIndex = 1, state = state) },
        Entry("field-text") { state -> FieldText("", "Floor price", state = state) },
        Entry("list-row") { state -> ListRow("Rob", "Tenth, two streets over", state = state) },
        Entry("key-value") { state -> KeyValueRow("UNITS", "18", state = state) },
        Entry("chip") { state -> Chip("SOFT", selected = true, state = state) },
        Entry("badge") { state -> Badge(3, "New cards", state = state) },
        Entry("severity-tag") { state -> SeverityTag(Severity.WARN, "drift", state = state) },
        Entry("empty-state") { state -> EmptyState("NO CARDS", "The deck is quiet.", state = state) },
        Entry("loading-state") { state -> LoadingState(state = state) },
        Entry("error-state") { state -> ErrorState("Ledger write refused.", state = state) },
        Entry("offline-state") { state -> OfflineState("Last sync 14 min ago.", state = state) },
        Entry("permission-state") { state -> PermissionState("NOTIFICATIONS", "Arrival reminders need them.", state = state) },
        Entry("dialog-frame") { state ->
            DialogFrame("BURN VOLUME", state = state, actions = { PrimaryAction("BURN", state = state) }) {
                BodyText("The real volume is destroyed.")
            }
        },
        Entry("sheet-frame") { state -> SheetFrame("LOG OUT", state = state) { MetaText("Unsaved replies stay queued.") } },
    )

    private val others = listOf(
        "atlas" to Theme.Atlas,
        "high_contrast" to Theme.HighContrast,
        "dim" to Theme.Dim,
        "miami" to Theme.Miami,
        "mono" to Theme.Mono,
    )

    @Test
    fun galleryRenders() {
        var theme by mutableStateOf<Theme>(Theme.Wire)
        var entry by mutableStateOf(entries.first())
        var state by mutableStateOf(ControlState.Idle)
        compose.setContent {
            CalistirTheme(theme, freezeMotion = true) {
                val tokens = LocalCalistirTokens.current
                Box(Modifier.fillMaxSize().background(tokens.colors.bg)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { entry.content(state) }
                    Box(Modifier.align(Alignment.TopStart).padding(tokens.metrics.space8)) { MicroLabel(entry.name) }
                }
            }
        }
        entries.forEach { candidate ->
            compose.runOnUiThread { entry = candidate; state = ControlState.Idle; theme = Theme.Wire }
            compose.waitForIdle()
            capture("${candidate.name}-idle-wire")
            ControlState.entries.filter { it != ControlState.Idle }.forEach { s ->
                compose.runOnUiThread { state = s }
                compose.waitForIdle()
                capture("${candidate.name}-${s.name.lowercase()}-wire")
            }
            others.forEach { (label, other) ->
                compose.runOnUiThread { theme = other; state = ControlState.Idle }
                compose.waitForIdle()
                capture("${candidate.name}-idle-$label")
            }
        }
    }

    @Test
    fun textFitsItsParent() {
        var entry by mutableStateOf(entries.first())
        var state by mutableStateOf(ControlState.Idle)
        compose.setContent {
            CalistirTheme(Theme.Wire, freezeMotion = true) {
                val tokens = LocalCalistirTokens.current
                Box(Modifier.fillMaxSize().background(tokens.colors.bg)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { entry.content(state) }
                }
            }
        }
        val failures = mutableListOf<String>()
        var inspected = 0
        entries.forEach { candidate ->
            ControlState.entries.forEach { s ->
                compose.runOnUiThread { entry = candidate; state = s }
                compose.waitForIdle()
                val nodes = compose.onAllNodes(hasText(text = "", substring = true)).fetchSemanticsNodes()
                inspected += nodes.size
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
                        failures += "${candidate.name}/${s.name}: \"$text\" $inner outside parent $outer"
                    }
                }
            }
        }
        assertTrue("no text nodes were inspected", inspected > 0)
        assertTrue(
            "${failures.size} text node(s) overflow their parent:\n" + failures.joinToString("\n"),
            failures.isEmpty(),
        )
    }

    private fun capture(name: String) {
        val file = File("src/test/screenshots/gallery/$name.png")
        file.parentFile?.mkdirs()
        compose.onRoot().captureRoboImage(file.path)
    }

    private companion object {
        const val BOUNDS_SLOP = 1f
    }
}

private val demoRows = listOf(
    listOf(KeySpec("7"), KeySpec("8"), KeySpec("9"), KeySpec("÷")),
    listOf(KeySpec("4"), KeySpec("5"), KeySpec("6"), KeySpec("×")),
)
