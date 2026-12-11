package ai.feature.map.screens

import ai.calistir.design.components.ActionBar
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.FieldText
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.ListRow
import ai.calistir.design.components.MapField
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SecondaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.SheetFrame
import ai.calistir.design.components.SliderRow
import ai.calistir.design.components.SurfaceTone
import ai.calistir.design.components.controlFrame
import ai.calistir.design.components.cornerBrackets
import ai.calistir.design.components.dp
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Follow view on WIRE. The map owns the field; callout chips sit over the top
 * and the next stop sheet owns the only two actions.
 */
@Composable
fun MapWireScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "WIRE",
        status = "55 FPS",
        statusSeverity = Severity.INFO,
        onBack = onBack,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            WireMap(Modifier.weight(1f))
            NextStopSheet()
        }
    }
}

/**
 * ATLAS against the same HUD: the renderer notice, the swap row and the parity
 * caveat sit between the field and the stop sheet.
 */
@Composable
fun MapAtlasScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "ATLAS",
        status = "USES GOOGLE",
        statusSeverity = Severity.WARN,
        onBack = onBack,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            WireMap(Modifier.weight(1f))
            Panel(Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    SeverityTag(Severity.WARN, "NOTICE")
                    BodyText("USES GOOGLE / NO OFFLINE", Modifier.weight(1f))
                }
            }
            ListRow(
                title = "RENDERER",
                subtitle = "WIRE (MAPLIBRE)",
                trailing = {
                    Box(Modifier.widthIn(max = tokens.metrics.space48 * SWAP_UNITS)) {
                        SecondaryAction("SWAP")
                    }
                },
            )
            MetaText("HUD PARITY AT REDUCED FIDELITY")
            NextStopSheet()
        }
    }
}

@Composable
private fun WireMap(modifier: Modifier = Modifier) {
    val tokens = LocalCalistirTokens.current
    Box(
        modifier
            .fillMaxWidth()
            .cornerBrackets(tokens.colors.bracket),
    ) {
        MapField(Modifier.fillMaxSize())
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(tokens.metrics.space8),
            horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            EtaChip("AYŞE", "3 MIN")
            EtaChip("MERT", "6 MIN")
            EtaChip("SLOT", "14:20")
        }
    }
}

@Composable
private fun EtaChip(name: String, eta: String) {
    Panel {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MicroLabel(name)
            NumeralText(eta)
        }
    }
}

@Composable
private fun NextStopSheet() {
    val tokens = LocalCalistirTokens.current
    SheetFrame("NEXT STOP") {
        BodyText("MODA SAHİL / CEM SOKAK 12")
        NumeralText("34 ABC 123", color = tokens.colors.textDim)
        MicroLabel("ODbL / PMTILES 2026-11")
        ActionBar(Modifier.fillMaxWidth()) {
            GhostAction("CALL")
            PrimaryAction("ARRIVE", modifier = Modifier.weight(1f))
        }
    }
}

@Immutable
private data class Candidate(
    val name: String,
    val tags: List<String>,
    val score: String,
    val detour: String,
    val enabled: Boolean = true,
)

private val CANDIDATES = listOf(
    Candidate("BAHARİYE FIRIN", listOf("LIT", "OPEN"), "92", "+1 MIN"),
    Candidate("MODA KAHVE", listOf("LIT", "QUIET"), "84", "+2 MIN"),
    Candidate("ÇARŞI MANAV", listOf("QUIET", "OPEN"), "71", "+4 MIN"),
    Candidate("SAHİL BÜFE", listOf("QUIET", "CLOSED"), "58", "+3 MIN", enabled = false),
)

/**
 * Candidate picker. The map shows four hollow squares; the rows carry the tags
 * that justify each score and the closed one stays visibly gated.
 */
@Composable
fun PlacePickerScreen(onBack: () -> Unit = {}, onPick: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "CANDIDATES",
        status = CANDIDATES.size.toString(),
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = { PrimaryAction("ADD STOP", onClick = onPick) },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            MapField(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                rings = false,
                candidates = CANDIDATES.size,
            )
            SectionRule("SCORED / 400 M")
            CANDIDATES.forEach { candidate ->
                CandidateRow(candidate, onPick)
            }
        }
    }
}

@Composable
private fun CandidateRow(candidate: Candidate, onPick: () -> Unit) {
    val tokens = LocalCalistirTokens.current
    val state = if (candidate.enabled) ControlState.Idle else ControlState.Disabled
    val marker = if (candidate.enabled) tokens.colors.motion else tokens.colors.textMuted
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = buildString {
                    append("add ")
                    append(candidate.name)
                    append(", score ")
                    append(candidate.score)
                    append(", ")
                    append(candidate.detour)
                    if (!candidate.enabled) append(", closed")
                }
            }
            .controlFrame(tokens, state, onClick = onPick, tone = SurfaceTone.FLAT)
            .padding(horizontal = tokens.metrics.gutter, vertical = tokens.metrics.space8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
    ) {
        NumeralText("□", color = marker, state = state)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
            BodyText(candidate.name, state = state)
            Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                candidate.tags.forEach { tag -> Tag(tag, state) }
            }
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        ) {
            NumeralText(candidate.score, state = state)
            NumeralText(
                candidate.detour,
                state = state,
                color = if (candidate.enabled) tokens.colors.action else tokens.colors.textMuted,
            )
        }
    }
}

@Composable
private fun Tag(label: String, state: ControlState) {
    Panel(state = state) { MicroLabel(label, state = state) }
}

@Immutable
private data class RatingState(
    val place: String = "MODA KAHVE",
    val lighting: Float = 0.7f,
    val familiarity: Float = 0.4f,
    val note: String = "",
    val tags: Set<String> = setOf("LIT"),
)

private val RATING_TAGS = listOf("LIT", "QUIET", "FRIENDLY", "GATED")

/**
 * Place rating: what the stop is like to work, held as decaying tags rather
 * than a star count.
 */
@Composable
fun PlaceRatingScreen(onBack: () -> Unit = {}, onSave: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var state by remember { mutableStateOf(RatingState()) }
    BaseScreen(
        title = "PLACE RATING",
        status = "MODA",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = { PrimaryAction("SAVE RATING", onClick = onSave) },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            Panel(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    BodyText(state.place)
                    MetaText("RESIDENTIAL / OPEN NOW")
                }
            }
            SectionRule("TAGS")
            Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                RATING_TAGS.forEach { tag ->
                    Chip(
                        label = tag,
                        selected = tag in state.tags,
                        onClick = {
                            state = state.copy(
                                tags = if (tag in state.tags) state.tags - tag else state.tags + tag,
                            )
                        },
                    )
                }
            }
            SliderRow(
                label = "LIGHTING",
                fraction = state.lighting,
                onFraction = { state = state.copy(lighting = it) },
            )
            SliderRow(
                label = "FAMILIARITY",
                fraction = state.familiarity,
                onFraction = { state = state.copy(familiarity = it) },
            )
            FieldText(
                value = state.note,
                placeholder = "NOTE",
                onValueChange = { state = state.copy(note = it) },
            )
            MetaText("TAGS DECAY OVER 90 DAYS")
        }
    }
}

private const val SWAP_UNITS = 2
