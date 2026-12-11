package ai.feature.corridor

import ai.calistir.design.components.ActionBar
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.FieldText
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.KeyValueRow
import ai.calistir.design.components.MapField
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.SliderRow
import ai.calistir.design.components.SurfaceTone
import ai.calistir.design.components.ToggleRow
import ai.calistir.design.components.controlFrame
import ai.calistir.design.components.cornerBrackets
import ai.calistir.design.components.dp
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Immutable
private data class CorridorSetupState(
    val destination: String = "MODA SAHİL",
    val aListCap: Float = 0.4f,
    val unknownCap: Float = 0.2f,
    val tier: Tier = Tier.A_LIST,
    val scanInterest: Boolean = true,
    val avoidBacktrack: Boolean = true,
)

private enum class Tier(val label: String) {
    A_LIST("A LIST"),
    B_LIST("B LIST"),
    UNKNOWN("UNKNOWN"),
}

/**
 * Corridor setup: destination, per-tier detour caps and the scan envelope.
 * The two caps move independently so an unknown contact never inherits an
 * A-list allowance.
 */
@Composable
fun CorridorSetupScreen(onBack: () -> Unit = {}, onScan: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var state by remember { mutableStateOf(CorridorSetupState()) }
    BaseScreen(
        title = "CORRIDOR",
        status = "SETUP",
        onBack = onBack,
        action = { PrimaryAction("SCAN CORRIDOR", onClick = onScan) },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            item {
                FieldText(
                    value = state.destination,
                    placeholder = "DESTINATION",
                    onValueChange = { state = state.copy(destination = it) },
                )
            }
            item { SectionRule("DETOUR CAP") }
            item {
                SliderRow(
                    label = "DETOUR CAP",
                    fraction = state.aListCap,
                    valueText = "15 MIN / A LIST",
                    onFraction = { state = state.copy(aListCap = it) },
                )
            }
            item {
                SliderRow(
                    label = "DETOUR CAP / UNKNOWN",
                    fraction = state.unknownCap,
                    valueText = "5 MIN",
                    onFraction = { state = state.copy(unknownCap = it) },
                )
            }
            item { SectionRule("TIER") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                    Tier.entries.forEach { tier ->
                        Chip(
                            label = tier.label,
                            selected = state.tier == tier,
                            onClick = { state = state.copy(tier = tier) },
                        )
                    }
                }
            }
            item { SectionRule("SCAN") }
            item {
                ToggleRow(
                    label = "SCAN INTEREST",
                    checked = state.scanInterest,
                    onCheckedChange = { state = state.copy(scanInterest = it) },
                )
            }
            item {
                ToggleRow(
                    label = "AVOID BACKTRACK",
                    checked = state.avoidBacktrack,
                    onCheckedChange = { state = state.copy(avoidBacktrack = it) },
                )
            }
            item { MetaText("BUFFER 1.5 KM / SOFT HOLDS DO NOT RESERVE") }
        }
    }
}

@Immutable
private data class BriefStop(
    val index: String,
    val place: String,
    val detour: String,
    val tier: String,
    val overCap: Boolean = false,
)

private val BRIEF_STOPS = listOf(
    BriefStop("01", "MODA SAHİL", "+2 MIN", "A LIST"),
    BriefStop("02", "KADIKÖY ÇARŞI", "+4 MIN", "B LIST"),
    BriefStop("03", "HASANPAŞA", "+22 MIN", "B LIST", overCap = true),
    BriefStop("04", "BAHARİYE", "+2 MIN", "A LIST"),
)

/**
 * The ordered brief. One over-cap stop carries action ink and the banner above
 * names the cost before the trip starts.
 */
@Composable
fun CorridorBriefScreen(onBack: () -> Unit = {}, onStart: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "CORRIDOR BRIEF",
        status = "4 STOPS",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = { PrimaryAction("START TRIP", onClick = onStart) },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            item { BriefSummary() }
            item {
                MapField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tokens.metrics.space48 * BRIEF_MAP_UNITS),
                )
            }
            item { SectionRule("ROUTE ORDER") }
            items(BRIEF_STOPS) { stop -> StopRow(stop) }
            item { MetaText("SOFT HOLD RELEASES AT T-10") }
        }
    }
}

@Composable
private fun BriefSummary() {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
            Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                SummaryStat("TIME", "18 MIN", Modifier.weight(1f))
                SummaryStat("DISTANCE", "5.2 KM", Modifier.weight(1f))
                SummaryStat("STOPS", "4 STOPS", Modifier.weight(1f))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            ) {
                SeverityTag(Severity.WARN, "OVER CAP")
                MetaText("ONE STOP ADDS 22 MIN", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        MicroLabel(label)
        NumeralText(value)
    }
}

@Composable
private fun StopRow(stop: BriefStop) {
    val tokens = LocalCalistirTokens.current
    val tint = if (stop.overCap) {
        Modifier.background(tokens.colors.action.copy(alpha = OVER_CAP_TINT))
    } else {
        Modifier
    }
    val detourInk = if (stop.overCap) tokens.colors.action else tokens.colors.textDim
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(tint)
            .controlFrame(tokens, ControlState.Idle, tone = SurfaceTone.FLAT)
            .padding(horizontal = tokens.metrics.gutter, vertical = tokens.metrics.space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
    ) {
        NumeralText(stop.index, color = if (stop.overCap) tokens.colors.action else tokens.colors.textDim)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
            BodyText(stop.place)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            ) {
                NumeralText(stop.detour, color = detourInk)
                TierTag(stop.tier)
            }
        }
    }
}

@Composable
private fun TierTag(label: String) {
    Panel { MicroLabel(label) }
}

private val LADDER = listOf("LIVE" to true, "STATED" to true, "400" to false, "120" to false)

/**
 * Follow HUD. The map keeps the top share; the target panel and the ETA ladder
 * own the bottom, with the two actions handed to the action bar.
 */
@Composable
fun TripHudScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "TRIP HUD",
        status = "EN ROUTE",
        onBack = onBack,
        action = {
            ActionBar(Modifier.fillMaxWidth()) {
                GhostAction("INSERT")
                PrimaryAction("ARRIVED", modifier = Modifier.weight(1f))
            }
        },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            MapField(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(MAP_SHARE),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(HUD_SHARE),
                verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            ) {
                TargetPanel()
                Ladder()
                MicroLabel("FOLLOW / HEADING UP")
            }
        }
    }
}

@Composable
private fun TargetPanel() {
    val tokens = LocalCalistirTokens.current
    Panel(
        Modifier
            .fillMaxWidth()
            .cornerBrackets(tokens.colors.action),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MicroLabel("NEXT STOP")
                MicroLabel("RIGHT 400 M")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    MicroLabel("STOP")
                    NumeralText("2 / HASANPAŞA")
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                ) {
                    MicroLabel("ETA")
                    NumeralText("3 MIN", display = true, color = tokens.colors.action)
                }
            }
        }
    }
}

@Composable
private fun Ladder() {
    val tokens = LocalCalistirTokens.current
    Panel(
        Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "eta ladder, live and stated reached" },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
            LADDER.forEach { (label, reached) ->
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                ) {
                    Canvas(Modifier.fillMaxWidth().height(tokens.metrics.heavy)) {
                        drawLine(
                            color = if (reached) tokens.colors.action else tokens.colors.bracket,
                            start = Offset(0f, size.height / 2f),
                            end = Offset(size.width, size.height / 2f),
                            strokeWidth = size.height,
                        )
                    }
                    MicroLabel(label, state = if (reached) ControlState.Idle else ControlState.Disabled)
                }
            }
        }
    }
}

/**
 * Trip close-out. The completed count is the hero; the ledger handoff is the
 * only outbound path.
 */
@Composable
fun TripSummaryScreen(onBack: () -> Unit = {}, onDone: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "TRIP SUMMARY",
        status = "DONE",
        onBack = onBack,
        action = { PrimaryAction("CLOSE TRIP", onClick = onDone) },
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            item { DisplayValue("4 / 4", "STOPS COMPLETED") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        KeyValueRow("STOPS", "4")
                        KeyValueRow("ON TIME", "3")
                        KeyValueRow("DETOURS", "2")
                        KeyValueRow("REVENUE", "€ 340")
                    }
                }
            }
            item { SectionRule("RECONCILE") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        KeyValueRow("STOCK RELEASED", "3.0")
                        KeyValueRow("SOFT HOLDS", "0")
                        KeyValueRow("P&L", "WAITING")
                    }
                }
            }
            item { MetaText("HANDOFF TO P&L IN ONE TAP") }
        }
    }
}

private const val BRIEF_MAP_UNITS = 3
private const val OVER_CAP_TINT = 0.1f
private const val MAP_SHARE = 11f
private const val HUD_SHARE = 9f
