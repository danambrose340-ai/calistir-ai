package ai.feature.deck.vehicle

import ai.feature.deck.deck.BaseScreen
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.FieldText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.Severity
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** Vehicle capture: the plate the driver will look for, never in a notification. */
@Composable
fun VehicleCaptureScreen(
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    var plate by remember { mutableStateOf("34 ABC 123") }
    var make by remember { mutableStateOf(MAKES[0]) }
    var colour by remember { mutableStateOf(COLOURS[0]) }
    BaseScreen(
        title = "VEHICLE",
        status = "CAPTURE",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                "SAVE VEHICLE",
                modifier = Modifier.semantics { contentDescription = "save vehicle" },
                onClick = onSave,
            )
        },
    ) {
        VehicleBody {
            item {
                FieldText(
                    value = plate,
                    placeholder = "PLATE",
                    modifier = Modifier.semantics { contentDescription = "plate" },
                    onValueChange = { plate = it },
                )
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                        MicroLabel("PLATE PREVIEW")
                        NumeralText(plate.ifBlank { "—" }, display = true)
                    }
                }
            }
            item { SectionRule("MAKE") }
            item { ChipRow(options = MAKES, selected = make, onSelect = { make = it }) }
            item { SectionRule("COLOUR") }
            item { ChipRow(options = COLOURS, selected = colour, onSelect = { colour = it }) }
            item {
                MicroLabel(
                    "PLATE IS REDACTED IN NOTIFICATIONS",
                    state = ControlState.Disabled,
                )
            }
        }
    }
}

@Composable
private fun ChipRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
        options.forEach { option ->
            Chip(
                label = option,
                selected = selected == option,
                modifier = Modifier.semantics {
                    contentDescription = option.lowercase()
                },
                onClick = { onSelect(option) },
            )
        }
    }
}

@Composable
private fun VehicleBody(content: LazyListScope.() -> Unit) {
    val tokens = LocalCalistirTokens.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = tokens.metrics.space48 * COLUMN_UNITS),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            content = content,
        )
    }
}

private val MAKES = listOf("FIAT", "VW", "RENAULT")
private val COLOURS = listOf("WHITE", "GREY", "BLACK")
private const val COLUMN_UNITS = 9f
