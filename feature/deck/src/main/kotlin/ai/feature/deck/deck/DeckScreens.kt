package ai.feature.deck.deck

import ai.calistir.design.components.ActionBar
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.KeyValueRow
import ai.calistir.design.components.ListRow
import ai.calistir.design.components.MapField
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SecondaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.bloom
import ai.calistir.design.components.controlFrame
import ai.calistir.design.components.cornerBrackets
import ai.calistir.design.components.dp
import ai.calistir.design.components.IconAction
import ai.calistir.design.components.ScanlineLayer
import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.design.themes.LocalReduceMotion
import ai.calistir.design.themes.LocalThemeSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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

/**
 * The deck home: what is live, what the day has done, the priority card and
 * everything the operator should not look at yet.
 */
@Composable
fun HomeDeckScreen(
    onOpenCard: () -> Unit = {},
    onOpenThread: () -> Unit = {},
    onMode: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    var mode by remember { mutableStateOf(HOME_MODES[1]) }
    BaseScreen(
        title = "HOME DECK",
        status = "LIVE",
        statusSeverity = Severity.INFO,
        action = {
            PrimaryAction(
                "OPEN DECK",
                modifier = Modifier.semantics { contentDescription = "open deck" },
                onClick = onOpenCard,
            )
        },
    ) {
        DeckBody {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    ) {
                        SeverityTag(Severity.WARN, "QUEUED")
                        MicroLabel("RELAY QUEUED / 2 MIN")
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    HOME_MODES.forEach { label ->
                        Chip(
                            label = label,
                            selected = mode == label,
                            modifier = Modifier.semantics {
                                contentDescription = "mode ${label.lowercase()}"
                            },
                            onClick = {
                                mode = label
                                onMode()
                            },
                        )
                    }
                }
            }
            item { SummaryPanel() }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    SectionRule("DECK / PRIORITY", Modifier.weight(1f))
                    GhostAction(
                        "THREAD",
                        modifier = Modifier.semantics { contentDescription = "open thread" },
                        onClick = onOpenThread,
                    )
                }
            }
            item { OfferCard(onOpen = onOpenCard) }
            item {
                ListRow(
                    title = "MERT",
                    subtitle = "€ 80 / 1 TAB",
                    modifier = Modifier.semantics {
                        contentDescription = "card, Mert, one tab, 80 euro"
                    },
                    onClick = onOpenCard,
                    trailing = { NumeralText("01:12", color = tokens.colors.action) },
                )
            }
            item {
                ListRow(
                    title = "SELİN",
                    subtitle = "€ 60 / 3 TENTHS",
                    modifier = Modifier.semantics {
                        contentDescription = "card, Selin, three tenths, 60 euro"
                    },
                    onClick = onOpenCard,
                    trailing = { NumeralText("00:48", color = tokens.colors.action) },
                )
            }
            item { SectionRule("QUIET") }
            item {
                ListRow(
                    title = "BURAK",
                    subtitle = "€ 40 / 1 POINT",
                    state = ControlState.Disabled,
                    trailing = {
                        SeverityTag(Severity.INFO, "B LIST", state = ControlState.Disabled)
                    },
                )
            }
        }
    }
}

/**
 * One offer, face up. The bloom marks the card the corridor is currently
 * tracking; everything else stays on the surface.
 */
@Composable
private fun OfferCard(onOpen: () -> Unit) {
    val tokens = LocalCalistirTokens.current
    Panel(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription =
                    "offer card, Ayşe, A list, two tenths fetty powder, 120 euro, Kadıköy, 400 metres, white Fiesta"
            }
            .controlFrame(tokens, ControlState.Idle, onOpen),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().bloom(tokens.colors.motion),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    BodyName("AYŞE")
                    SeverityTag(Severity.INFO, "A LIST")
                }
                NumeralText("02:41", color = tokens.colors.alarm)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    MicroLabel("PRODUCT")
                    MicroLabel("FETTY / POWDER")
                    MicroLabel("2 TENTHS", state = ControlState.Disabled)
                }
                Column(horizontalAlignment = Alignment.End) {
                    MicroLabel("PRICE")
                    NumeralText("€ 120", display = true)
                }
            }
            MicroLabel("KADIKÖY / 400 M / WHITE FIESTA 34 ABC 123")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            ) {
                GhostAction(
                    "HOLD",
                    modifier = Modifier.semantics { contentDescription = "hold offer" },
                    onClick = onOpen,
                )
                SecondaryAction(
                    "COUNTER",
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "counter offer" },
                    onClick = onOpen,
                )
            }
        }
    }
}

/**
 * Expanded offer: the price decision with the floor, the delta and the cost of
 * the detour in one frame.
 */
@Composable
fun DeckCardExpandedScreen(
    onBack: () -> Unit = {},
    onAccept: () -> Unit = {},
    onCounter: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    var codebook by remember { mutableStateOf(CODEBOOKS[0]) }
    BaseScreen(
        title = "DECK CARD",
        status = "OFFER",
        statusSeverity = Severity.WARN,
        onBack = onBack,
        action = {
            ActionBar {
                SecondaryAction(
                    "COUNTER",
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "counter offer" },
                    onClick = onCounter,
                )
                PrimaryAction(
                    "ACCEPT",
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "accept offer" },
                    onClick = onAccept,
                )
            }
        },
    ) {
        DeckBody {
            item {
                DisplayValue(
                    "€ 120",
                    "2 TENTHS / FETTY POWDER",
                    modifier = Modifier.bloom(tokens.colors.action),
                )
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MicroLabel("CONTACT")
                            SeverityTag(Severity.INFO, "A LIST")
                        }
                        BodyName("AYŞE")
                        Column(
                            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                        ) {
                            MicroLabel("ALIAS HISTORY")
                            MicroLabel("POW → 120, POWDER → 110")
                        }
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth()) {
                        KeyValueRow("FLOOR", "€ 110")
                        KeyValueRow("DELTA", "+€ 10")
                        KeyValueRow("DETOUR", "4 MIN")
                        KeyValueRow("ETA", "6 MIN")
                    }
                }
            }
            item {
                MapField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(tokens.metrics.space48 * MAP_HEIGHT_UNITS),
                )
            }
            item { SectionRule("CODEBOOK") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    CODEBOOKS.forEach { label ->
                        Chip(
                            label = label,
                            selected = codebook == label,
                            modifier = Modifier.semantics {
                                contentDescription = "${label.lowercase()} codebook"
                            },
                            onClick = { codebook = label },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryPanel() {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            DisplayValue("€ 1 280", "TODAY / 14 SALES")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Metric("CARDS", "7")
                Metric("FREE", "18")
                Metric("ACK", "2")
            }
        }
    }
}

@Composable
private fun RowScope.Metric(label: String, value: String) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
    ) {
        MicroLabel(label)
        NumeralText(value)
    }
}

@Composable
private fun BodyName(name: String) {
    BodyText(name)
}

@Composable
private fun DeckBody(content: LazyListScope.() -> Unit) {
    val tokens = LocalCalistirTokens.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = tokens.metrics.space48 * COLUMN_UNITS),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            content = content,
        )
    }
}

private val HOME_MODES = listOf("DARK", "HOLD", "OPEN", "EN ROUTE")
private val CODEBOOKS = listOf("CLEAR", "STREET", "PARANOID")
private const val COLUMN_UNITS = 9f
private const val MAP_HEIGHT_UNITS = 3f
private const val CONTENT_WEIGHT = 1f

/**
 * Local copy of the app scaffold: insets, gutter, header chrome, brackets and
 * scanlines, one action slot in the bottom third. Feature modules cannot depend
 * on :app without a project cycle, so the scaffold travels with the screens.
 */
@Composable
internal fun BaseScreen(
    title: String,
    modifier: Modifier = Modifier,
    status: String? = null,
    statusSeverity: Severity = Severity.INFO,
    onBack: (() -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    val spec = LocalThemeSpec.current
    val reduce = LocalReduceMotion.current
    val framed = if (spec.brackets) {
        Modifier.cornerBrackets(tokens.colors.bracket)
    } else {
        Modifier
    }
    ScanlineLayer(enabled = spec.scanlines && !reduce) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(tokens.colors.bg)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(tokens.metrics.gutter),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
        ) {
            DeckHeader(title = title, status = status, severity = statusSeverity, onBack = onBack)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(CONTENT_WEIGHT)
                    .then(framed),
            ) {
                Column(content = content)
            }
            if (action != null) {
                Box(modifier = Modifier.fillMaxWidth()) { action() }
            }
        }
    }
}

@Composable
private fun DeckHeader(title: String, status: String?, severity: Severity, onBack: (() -> Unit)?) {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            if (onBack != null) {
                IconAction("←", "back", onClick = onBack)
            }
            MicroLabel(title, Modifier.weight(1f))
            if (status != null) {
                SeverityTag(severity, status)
            }
        }
    }
}
