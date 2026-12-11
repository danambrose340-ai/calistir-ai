package ai.feature.ledger

import ai.calistir.core.common.UiState
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.EmptyState
import ai.calistir.design.components.ErrorState
import ai.calistir.design.components.FieldText
import ai.calistir.design.components.KeyValueRow
import ai.calistir.design.components.LoadingState
import ai.calistir.design.components.MeterBar
import ai.calistir.design.components.MeterSegment
import ai.calistir.design.components.MeterTone
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.bloom
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** One stock movement line in a product sheet. */
@Immutable
data class LedgerMovement(
    val label: String,
    val units: String,
    val time: String,
    val positive: Boolean,
)

/** One product line and its sample ledger. */
@Immutable
data class LedgerProduct(
    val name: String,
    val title: String,
    val unit: String,
    val onHand: Int,
    val reserved: Int,
    val free: Int,
    val movements: List<LedgerMovement>,
)

/** Whole ledger sheet content. */
@Immutable
data class LedgerSheetData(val products: List<LedgerProduct>)

/** One day-start count per product line. */
@Immutable
data class DayStartEntry(val product: String, val unit: String, val value: String)

/** Day-start opening counts. */
@Immutable
data class DayStartData(val entries: List<DayStartEntry>)

/** End-of-trip money summary. */
@Immutable
data class PnlData(
    val revenue: String,
    val sales: Int,
    val cost: String,
    val margin: String,
    val stops: Int,
    val distance: String,
    val released: String,
    val cleared: Int,
    val counted: String,
)

private val LEDGER_SAMPLE = LedgerSheetData(
    products = listOf(
        LedgerProduct(
            name = "FETTY",
            title = "FETTY",
            unit = "GRAM",
            onHand = 12,
            reserved = 3,
            free = 5,
            movements = listOf(
                LedgerMovement("DAY START", "+ 6.0", "06:40", positive = true),
                LedgerMovement("SALE / AYŞE", "− 2.0", "09:12", positive = false),
                LedgerMovement("RESTOCK MERT", "+ 1.0", "10:05", positive = true),
            ),
        ),
        LedgerProduct(
            name = "PILLS",
            title = "PILLS",
            unit = "TAB",
            onHand = 8,
            reserved = 2,
            free = 6,
            movements = listOf(
                LedgerMovement("DAY START", "+ 9.0", "06:42", positive = true),
                LedgerMovement("SALE / ROB", "− 2.0", "09:30", positive = false),
                LedgerMovement("RESTOCK SELİN", "+ 1.0", "10:18", positive = true),
            ),
        ),
        LedgerProduct(
            name = "XANS",
            title = "XANS",
            unit = "BAR",
            onHand = 4,
            reserved = 1,
            free = 3,
            movements = listOf(
                LedgerMovement("DAY START", "+ 4.0", "06:45", positive = true),
                LedgerMovement("SALE / EMRE", "− 1.0", "09:48", positive = false),
                LedgerMovement("RESTOCK SELİN", "+ 1.0", "10:26", positive = true),
            ),
        ),
        LedgerProduct(
            name = "COKE",
            title = "COKE",
            unit = "GRAM",
            onHand = 3,
            reserved = 1,
            free = 2,
            movements = listOf(
                LedgerMovement("DAY START", "+ 2.0", "06:50", positive = true),
                LedgerMovement("SALE / AYŞE", "− 1.0", "09:55", positive = false),
                LedgerMovement("RESTOCK MERT", "+ 2.0", "10:33", positive = true),
            ),
        ),
        LedgerProduct(
            name = "METH",
            title = "METH",
            unit = "GRAM",
            onHand = 2,
            reserved = 0,
            free = 2,
            movements = listOf(
                LedgerMovement("DAY START", "+ 1.0", "06:52", positive = true),
                LedgerMovement("SALE / MERT", "− 1.0", "10:04", positive = false),
                LedgerMovement("RESTOCK SELİN", "+ 2.0", "10:40", positive = true),
            ),
        ),
    ),
)

private val DAY_START_SAMPLE = DayStartData(
    entries = listOf(
        DayStartEntry("FETTY", "GRAM", "6"),
        DayStartEntry("PILLS", "TAB", "4"),
        DayStartEntry("XANS", "BAR", "3"),
        DayStartEntry("COKE", "GRAM", "3"),
        DayStartEntry("METH", "GRAM", "2"),
    ),
)

private val PNL_SAMPLE = PnlData(
    revenue = "€ 1 280",
    sales = 14,
    cost = "€ 640",
    margin = "€ 640",
    stops = 9,
    distance = "31 KM",
    released = "4.0",
    cleared = 0,
    counted = "€ 1 280",
)

/**
 * Stock sheet for one selected product line: on-hand, reserved and free as one
 * strip, then the movements that moved it. Free is the sellable figure.
 */
@Composable
fun LedgerSheetScreen(
    onBack: () -> Unit = {},
    onAdd: () -> Unit = {},
    state: UiState<LedgerSheetData> = UiState.Content(LEDGER_SAMPLE),
) {
    var selectedName by rememberSaveable { mutableStateOf("FETTY") }
    BaseScreen(
        title = "LEDGER",
        status = "LIVE",
        onBack = onBack,
        action = { PrimaryAction("ADD STOCK", onClick = onAdd) },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            ScreenState(
                state = state,
                emptyTitle = "NO STOCK YET",
                emptyBody = "Run day start to seed the ledger.",
                onRetry = {},
            ) { data ->
                val selected = data.products.firstOrNull { it.name == selectedName }
                    ?: data.products.firstOrNull()
                    ?: LEDGER_SAMPLE.products.first()
                LedgerContent(data = data, selected = selected, onSelect = { selectedName = it })
            }
        }
    }
}

@Composable
private fun LedgerContent(data: LedgerSheetData, selected: LedgerProduct, onSelect: (String) -> Unit) {
    val tokens = LocalCalistirTokens.current
    LazyColumn(
        modifier = Modifier
            .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            ) {
                data.products.forEach { product ->
                    Chip(
                        label = product.name,
                        selected = product.name == selected.name,
                        modifier = Modifier.semantics {
                            contentDescription = "show ${product.name.lowercase()} ledger"
                        },
                        onClick = { onSelect(product.name) },
                    )
                }
            }
        }
        item {
            Panel(shadow = true) {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BodyText(selected.title)
                        MicroLabel(selected.unit)
                    }
                    MeterBar(
                        segments = listOf(
                            MeterSegment(MeterTone.ON_HAND, selected.onHand),
                            MeterSegment(MeterTone.RESERVED, selected.reserved),
                            MeterSegment(MeterTone.FREE, selected.free),
                        ),
                        description = "${selected.onHand} on hand, ${selected.reserved} reserved, ${selected.free} free",
                    )
                    KeyValueRow("ON HAND", "${selected.onHand}.0")
                    KeyValueRow("RESERVED", "${selected.reserved}.0")
                    KeyValueRow("FREE", "${selected.free}.0")
                    Legend()
                }
            }
        }
        item { SectionRule("MOVEMENTS") }
        items(selected.movements) { movement -> MovementRow(movement) }
    }
}

@Composable
private fun Legend() {
    val tokens = LocalCalistirTokens.current
    Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space12)) {
        LegendItem(tokens.colors.textDim, "ON HAND")
        LegendItem(tokens.colors.action, "RESERVED")
        LegendItem(tokens.colors.motion, "FREE")
    }
}

@Composable
private fun LegendItem(ink: Color, label: String) {
    val tokens = LocalCalistirTokens.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(tokens.metrics.space8).background(ink))
        MicroLabel(label)
    }
}

@Composable
private fun MovementRow(movement: LedgerMovement) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = tokens.metrics.space4),
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NumeralText(
            value = movement.units,
            color = if (movement.positive) tokens.colors.motion else tokens.colors.alarm,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        ) {
            BodyText(movement.label)
            MicroLabel(movement.time)
        }
    }
}

/** Opening count per product line; free is derived from this, never typed. */
@Composable
fun DayStartScreen(
    onBack: () -> Unit = {},
    onConfirm: () -> Unit = {},
    state: UiState<DayStartData> = UiState.Content(DAY_START_SAMPLE),
) {
    val tokens = LocalCalistirTokens.current
    var draft by remember { mutableStateOf(DAY_START_SAMPLE) }
    BaseScreen(
        title = "DAY START",
        status = "OPEN",
        onBack = onBack,
        action = { PrimaryAction("START DAY", onClick = onConfirm) },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            ScreenState(
                state = state,
                emptyTitle = "NOTHING TO COUNT",
                emptyBody = "No product lines are attached to this tenant.",
                onRetry = {},
            ) {
                val total = draft.entries.sumOf { it.value.toIntOrNull() ?: 0 }
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    item { MicroLabel("COUNT WHAT IS PHYSICALLY HERE") }
                    itemsIndexed(draft.entries) { index, entry ->
                        Panel {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                                ) {
                                    BodyText(entry.product)
                                    MicroLabel(entry.unit)
                                }
                                FieldText(
                                    value = entry.value,
                                    placeholder = "0",
                                    modifier = Modifier
                                        .width(tokens.metrics.space48 * FIELD_UNITS)
                                        .semantics {
                                            contentDescription = "${entry.product.lowercase()} on hand in ${entry.unit.lowercase()}"
                                        },
                                    onValueChange = { typed -> draft = draft.update(index, typed) },
                                )
                            }
                        }
                    }
                    item {
                        Panel {
                            DisplayValue(value = "$total.0", caption = "UNITS ON HAND")
                        }
                    }
                    item { MetaText("FREE IS RECOMPUTED FROM THIS", state = ControlState.Disabled) }
                }
            }
        }
    }
}

private fun DayStartData.update(index: Int, value: String): DayStartData {
    val next = entries.toMutableList()
    next[index] = next[index].copy(value = value)
    return copy(entries = next)
}

/** Closed-trip money summary: revenue, cost, margin, reconcile lines. */
@Composable
fun PnlSummaryScreen(
    onBack: () -> Unit = {},
    onDone: () -> Unit = {},
    state: UiState<PnlData> = UiState.Content(PNL_SAMPLE),
) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "P&L",
        status = "CLOSED",
        onBack = onBack,
        action = { PrimaryAction("DONE", onClick = onDone) },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            ScreenState(
                state = state,
                emptyTitle = "NO TRIP CLOSED",
                emptyBody = "A closed trip writes its P&L here.",
                onRetry = {},
            ) { data ->
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    item {
                        DisplayValue(
                            value = data.revenue,
                            caption = "REVENUE / ${data.sales} SALES",
                            modifier = Modifier.bloom(tokens.colors.motion),
                        )
                    }
                    item {
                        Panel {
                            Column {
                                KeyValueRow("COST", data.cost)
                                KeyValueRow("MARGIN", data.margin)
                                KeyValueRow("STOPS", data.stops.toString())
                                KeyValueRow("DISTANCE", data.distance)
                            }
                        }
                    }
                    item { SectionRule("RECONCILE") }
                    item { KeyValueRow("STOCK RELEASED", data.released) }
                    item { KeyValueRow("RESERVATIONS CLEARED", data.cleared.toString()) }
                    item { KeyValueRow("CASH COUNTED", data.counted) }
                    item {
                        Panel {
                            BodyText("Trip is closed. The ledger is reconciled.")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> ScreenState(
    state: UiState<T>,
    emptyTitle: String,
    emptyBody: String,
    onRetry: () -> Unit,
    content: @Composable (T) -> Unit,
) {
    when (state) {
        UiState.Empty -> EmptyState(emptyTitle, emptyBody)
        UiState.Loading -> LoadingState()
        is UiState.Error -> ErrorState(state.message, retry = onRetry)
        is UiState.Content -> content(state.value)
    }
}

private const val MAX_WIDTH_UNITS = 9
private const val FIELD_UNITS = 1.75f
