package ai.feature.arrival

import ai.calistir.core.common.UiState
import ai.calistir.design.components.ActionBar
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.EmptyState
import ai.calistir.design.components.ErrorState
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.KeyValueRow
import ai.calistir.design.components.LoadingState
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.SegmentedCountdown
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.controlFrame
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** One arrival moving toward a slot. */
@Immutable
data class ArrivalEntry(
    val name: String,
    val distance: String,
    val slot: String,
    val ack: String,
    val ackSeverity: Severity,
    val countdown: String,
)

/** The arrival board: conflict, live queue, cleared tail. */
@Immutable
data class ArrivalBoardData(
    val conflict: String,
    val queue: List<ArrivalEntry>,
    val cleared: List<ArrivalEntry>,
)

/** The arrival actually being confirmed. */
@Immutable
data class ArrivalCardData(
    val confirmBy: String,
    val contact: String,
    val distance: String,
    val slot: String,
    val live: String,
    val stated: String,
    val ring400: String,
    val ring120: String,
    val impatience: Int,
    val interval: String,
)

/** One side of a slot conflict. */
@Immutable
data class ConflictSide(
    val name: String,
    val possessive: String,
    val slot: String,
    val distance: String,
)

/** One resolution choice. */
@Immutable
data class ConflictOption(val title: String, val detail: String, val delta: String)

/** Two overlapping slots and the ways out. */
@Immutable
data class SlotConflictData(
    val left: ConflictSide,
    val right: ConflictSide,
    val options: List<ConflictOption>,
    val bufferNote: String,
)

private val BOARD_SAMPLE = ArrivalBoardData(
    conflict = "AYŞE 14:20 overlaps MERT 14:25",
    queue = listOf(
        ArrivalEntry("AYŞE", "400 M", "14:20", "STRONG", Severity.INFO, "02:41"),
        ArrivalEntry("MERT", "800 M", "14:25", "SOFT", Severity.WARN, "04:12"),
        ArrivalEntry("DENİZ", "1.2 KM", "14:40", "NOT ACK", Severity.ALARM, "07:03"),
    ),
    cleared = listOf(
        ArrivalEntry("EMRE", "600 M", "13:55", "STRONG", Severity.INFO, "00:00"),
        ArrivalEntry("SELİN", "200 M", "13:40", "STRONG", Severity.INFO, "00:00"),
    ),
)

private val CARD_SAMPLE = ArrivalCardData(
    confirmBy = "02:41",
    contact = "AYŞE",
    distance = "400 M",
    slot = "14:20",
    live = "2 MIN",
    stated = "4 MIN",
    ring400 = "REACHED",
    ring120 = "PENDING",
    impatience = 2,
    interval = "90 S",
)

private val CONFLICT_SAMPLE = SlotConflictData(
    left = ConflictSide("AYŞE", "HER", "14:20", "400 M"),
    right = ConflictSide("MERT", "HIS", "14:25", "800 M"),
    options = listOf(
        ConflictOption("SHIFT MERT", "MERT moves to 14:35", "+10"),
        ConflictOption("SHIFT AYŞE", "AYŞE moves to 14:10", "−10"),
        ConflictOption("KEEP BOTH", "Both stay, the buffer thins", "0"),
    ),
    bufferNote = "Buffer is ten minutes. Moving one slot keeps both arrivals inside the 400 m ring.",
)

/** The arrival queue with the alive conflict banner on top. */
@Composable
fun ArrivalBoardScreen(
    onBack: () -> Unit = {},
    onCard: () -> Unit = {},
    state: UiState<ArrivalBoardData> = UiState.Content(BOARD_SAMPLE),
) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "ARRIVAL BOARD",
        status = "3",
        statusSeverity = Severity.WARN,
        onBack = onBack,
        action = { PrimaryAction("OPEN NEXT", onClick = onCard) },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            ScreenState(
                state = state,
                emptyTitle = "NO ARRIVALS",
                emptyBody = "Slots appear here once a customer moves.",
                onRetry = {},
            ) { data ->
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    item {
                        Panel {
                            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                                SeverityTag(Severity.ALARM, "SLOT CONFLICT")
                                MetaText(data.conflict)
                            }
                        }
                    }
                    item { SectionRule("QUEUE") }
                    items(data.queue) { entry -> QueueRow(entry = entry, onClick = onCard) }
                    item { SectionRule("CLEARED") }
                    items(data.cleared) { entry -> ClearedRow(entry) }
                }
            }
        }
    }
}

@Composable
private fun QueueRow(entry: ArrivalEntry, onClick: () -> Unit) {
    val tokens = LocalCalistirTokens.current
    val alarm = entry.ackSeverity == Severity.ALARM
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .controlFrame(tokens, ControlState.Idle, onClick)
            .semantics {
                contentDescription =
                    "${entry.name}, ${entry.distance}, slot ${entry.slot}, ${entry.ack}, confirming in ${entry.countdown}"
            }
            .padding(horizontal = tokens.metrics.space12),
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BodyText(entry.name)
                NumeralText(entry.slot)
            }
            MetaText(entry.distance)
        }
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        ) {
            SeverityTag(entry.ackSeverity, entry.ack)
            NumeralText(entry.countdown, color = if (alarm) tokens.colors.alarm else tokens.colors.motion)
        }
    }
}

@Composable
private fun ClearedRow(entry: ArrivalEntry) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = tokens.metrics.space12),
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        ) {
            BodyText(entry.name, state = ControlState.Disabled)
            MetaText(entry.distance, state = ControlState.Disabled)
        }
        NumeralText(entry.slot, state = ControlState.Disabled)
        MicroLabel("CLEARED", state = ControlState.Disabled)
    }
}

/** One unacked arrival: confirm-by countdown, contact, ETA ladder. */
@Composable
fun ArrivalCardScreen(
    onBack: () -> Unit = {},
    onAck: () -> Unit = {},
    state: UiState<ArrivalCardData> = UiState.Content(CARD_SAMPLE),
) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "ARRIVAL",
        status = "UNACKED",
        statusSeverity = Severity.ALARM,
        onBack = onBack,
        action = {
            ActionBar(Modifier.fillMaxWidth()) {
                GhostAction("COUNTER", onClick = onAck)
                PrimaryAction("ACKNOWLEDGE", modifier = Modifier.weight(1f), onClick = onAck)
            }
        },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            ScreenState(
                state = state,
                emptyTitle = "NO LIVE ARRIVAL",
                emptyBody = "Open an arrival from the board.",
                onRetry = {},
            ) { data ->
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    item {
                        Panel(shadow = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                                MicroLabel("CONFIRM BY")
                                SegmentedCountdown(
                                    value = data.confirmBy,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = tokens.metrics.space8)
                                        .height(tokens.metrics.space48 * COUNTDOWN_HEIGHT),
                                    description = "confirm in ${data.confirmBy}",
                                )
                            }
                        }
                    }
                    item {
                        Panel {
                            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    BodyText(data.contact)
                                    NumeralText(data.slot)
                                }
                                MetaText("${data.distance} / RING 120")
                            }
                        }
                    }
                    item { SectionRule("ETA LADDER") }
                    item { KeyValueRow("LIVE", data.live) }
                    item { KeyValueRow("STATED", data.stated) }
                    item { KeyValueRow("400 M", data.ring400) }
                    item { KeyValueRow("120 M", data.ring120) }
                    item { MicroLabel("IMPATIENCE ${data.impatience} / INTERVAL ${data.interval}") }
                }
            }
        }
    }
}

/** Two overlapping slots and the resolution choices. */
@Composable
fun SlotConflictScreen(
    onBack: () -> Unit = {},
    onResolve: () -> Unit = {},
    state: UiState<SlotConflictData> = UiState.Content(CONFLICT_SAMPLE),
) {
    val tokens = LocalCalistirTokens.current
    var selected by rememberSaveable { mutableIntStateOf(0) }
    BaseScreen(
        title = "SLOT CONFLICT",
        status = "2",
        statusSeverity = Severity.ALARM,
        onBack = onBack,
        action = { PrimaryAction("RESOLVE", onClick = onResolve) },
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            ScreenState(
                state = state,
                emptyTitle = "NO CONFLICT",
                emptyBody = "Slots inside the buffer do not overlap.",
                onRetry = {},
            ) { data ->
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                        ) {
                            SidePanel(data.left, Modifier.weight(1f))
                            SidePanel(data.right, Modifier.weight(1f))
                        }
                    }
                    item { OverlapRule() }
                    item { SectionRule("RESOLUTION") }
                    itemsIndexed(data.options) { index, option ->
                        OptionRow(
                            option = option,
                            selected = index == selected,
                            onClick = { selected = index },
                        )
                    }
                    item {
                        Panel {
                            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                                MicroLabel("BUFFER")
                                BodyText(data.bufferNote)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidePanel(side: ConflictSide, modifier: Modifier) {
    val tokens = LocalCalistirTokens.current
    Panel(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
            MicroLabel("${side.possessive} ${side.distance}")
            NumeralText(side.slot, display = true)
            BodyText(side.name)
        }
    }
}

@Composable
private fun OverlapRule() {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OverlapLine(Modifier.weight(1f))
        MicroLabel("5 MIN OVERLAP")
        OverlapLine(Modifier.weight(1f))
    }
}

@Composable
private fun OverlapLine(modifier: Modifier) {
    val tokens = LocalCalistirTokens.current
    Canvas(modifier.height(tokens.metrics.heavy)) {
        drawLine(
            color = tokens.colors.alarm,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = size.height,
        )
    }
}

@Composable
private fun OptionRow(option: ConflictOption, selected: Boolean, onClick: () -> Unit) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .controlFrame(tokens, ControlState.Idle, onClick)
            .semantics { contentDescription = "${option.title}, ${option.detail}, delta ${option.delta}" }
            .padding(horizontal = tokens.metrics.space12),
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        ) {
            BodyText(option.title)
            MetaText(option.detail)
        }
        NumeralText(option.delta)
        Chip("SET", selected = selected, onClick = onClick)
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
private const val COUNTDOWN_HEIGHT = 2f
