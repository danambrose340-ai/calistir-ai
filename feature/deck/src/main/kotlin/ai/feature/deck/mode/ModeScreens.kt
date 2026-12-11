package ai.feature.deck.mode

import ai.feature.deck.deck.BaseScreen
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.controlFrame
import ai.calistir.design.components.cornerBrackets
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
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

/** The manual dial. Six physical states, one envelope each. */
@Composable
fun ModeDialScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var selected by remember { mutableStateOf(MODES[3].name) }
    val current = MODES.first { it.name == selected }
    BaseScreen(
        title = "MODE",
        status = "MANUAL",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                "SET MODE",
                modifier = Modifier.semantics { contentDescription = "set mode $selected" },
            )
        },
    ) {
        ModeBody {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    ) {
                        SeverityTag(Severity.INFO, "MANUAL")
                        MicroLabel("INFERENCE PROPOSES / OPERATOR SETS")
                    }
                }
            }
            items(MODES.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    pair.forEach { entry ->
                        ModeCell(
                            entry = entry,
                            selected = entry.name == selected,
                            modifier = Modifier.weight(1f),
                            onSelect = { selected = entry.name },
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
            item { SectionRule("CURRENT ENVELOPE") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                    ) {
                        MicroLabel(current.name)
                        BodyText(current.envelope)
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeCell(
    entry: ModeEntry,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    Panel(
        state = if (selected) ControlState.Focus else ControlState.Idle,
        modifier = modifier
            .then(if (selected) Modifier.cornerBrackets(tokens.colors.action) else Modifier)
            .semantics {
                contentDescription =
                    "mode ${entry.name}, ${entry.envelope}" + if (selected) ", selected" else ""
            }
            .controlFrame(tokens, ControlState.Idle, onSelect),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
            MicroLabel(entry.name)
            MicroLabel(entry.envelope, state = ControlState.Disabled)
        }
    }
}

@Composable
private fun ModeBody(content: LazyListScope.() -> Unit) {
    val tokens = LocalCalistirTokens.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = tokens.metrics.space48 * COLUMN_UNITS),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            content = content,
        )
    }
}

@Immutable
private data class ModeEntry(val name: String, val envelope: String)

private val MODES = listOf(
    ModeEntry("DARK", "no promises"),
    ModeEntry("STATIONARY_HOLD", "quotes pin"),
    ModeEntry("STATIONARY_OPEN", "spot + hold window"),
    ModeEntry("MOBILE_EN_ROUTE", "corridor + window"),
    ModeEntry("PARKED_BRIEF", "tight window"),
    ModeEntry("WIND_DOWN", "last call"),
)

private const val COLUMN_UNITS = 9f
