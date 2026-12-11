package ai.calistir.design.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ai.calistir.design.themes.LocalCalistirTokens

/**
 * All 35 components, every state, one scrollable page. Screenshot sources live
 * in :test:screenshot; this composable is the single gallery definition.
 */
@Composable
fun ComponentGallery(modifier: Modifier = Modifier, live: (() -> Unit)? = {}) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier.padding(tokens.metrics.gutter),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
    ) {
        ControlState.entries.forEach { state ->
            SectionRule("STATE ${state.name.uppercase()}")
            BodyText("Two tenths at the floor, counters at 120.", state = state)
            MetaText("STATIONARY HOLD / 3 min", state = state)
            MicroLabel("MICRO LABEL", state = state)
            NumeralText("42.5", state = state)
            DisplayValue("€ 240", "DAY TOTAL", state = state)
            PrimaryAction("HOLD SLOT", state = state, onClick = live)
            SecondaryAction("COUNTER", state = state, onClick = live)
            GhostAction("SKIP", state = state, onClick = live)
            DangerAction("BURN", state = state, onClick = live)
            Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                IconAction("←", "back", state = state, onClick = live)
                Chip("BLUES", selected = true, state = state, onClick = live)
                Chip("BARS", selected = false, state = state, onClick = live)
                Badge(3, "UNREAD", state = state)
                SeverityTag(Severity.WARN, "LOW", state = state)
            }
            SegmentedControl(listOf("CHILL", "STD", "PUSH"), 0, state = state, onSelect = {})
            ToggleRow("REDACT OVERLAY", checked = true, state = state, onCheckedChange = {})
            SliderRow("DETOUR CAP", 0.4f, state = state, onFraction = {})
            FieldText("34 ABC 123", "PLATE", state = state, onValueChange = {})
            Panel(shadow = true, state = state) { KeyValueRow("ON HAND", "12.0") }
            MeterBar(
                segments = listOf(MeterSegment(MeterTone.ON_HAND, 12), MeterSegment(MeterTone.RESERVED, 3), MeterSegment(MeterTone.FREE, 5)),
                state = state,
                description = "12 on hand, 3 reserved, 5 free",
            )
            MapField(
                modifier = Modifier.fillMaxWidth().height(tokens.metrics.space48 * 4),
                state = state,
            )
            BracketFrame(state = state) { BodyText("TARGET LOCK") }
            SheetFrame("SHEET", state = state) { BodyText("SHEET BODY") }
            DialogFrame("CONFIRM BURN", state = state) { BodyText("All keys are shredded first.") }
            ListRow("AYSE", "2 BLUES / 400 m", state = state, onClick = live)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                ChromeRail(RailVariant.TOP)
                ChromeRail(RailVariant.BOTTOM)
            }
            ActionBar { BodyText("ACTION BAR") }
            SegmentedCountdown("02:41")
            ScanlineLayer { Panel { BodyText("SCANLINE") } }
            KeypadGrid(listOf(listOf(KeySpec("1"), KeySpec("2"), KeySpec("3"))), onKey = {})
            val stateCell = Modifier.height(tokens.metrics.space48 * 6)
            EmptyState("NO THREADS", "Nothing waiting.", stateCell)
            LoadingState(stateCell, skeleton = true)
            ErrorState("DECRYPT FAILED", stateCell, retry = live)
            OfflineState("NO TILES", stateCell, retry = live)
            OfflineBanner(retry = live)
            PermissionState("OVERLAY", "Needed to float the pill.", stateCell, request = live)
        }
    }
}
