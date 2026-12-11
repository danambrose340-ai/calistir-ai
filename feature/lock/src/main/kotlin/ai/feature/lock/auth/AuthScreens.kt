package ai.feature.lock.auth

import ai.calistir.design.components.ActionBar
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.BracketFrame
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DangerAction
import ai.calistir.design.components.FieldText
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.KeySpec
import ai.calistir.design.components.KeypadGrid
import ai.calistir.design.components.KeyValueRow
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.SegmentedCountdown
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.bloom
import ai.calistir.design.themes.LocalCalistirTokens
import ai.feature.lock.BaseScreen
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import kotlinx.coroutines.delay

private const val PIN_LENGTH = 4
private const val PIN_START = 3
private const val STEP_UP_START = 2
private const val BACKSPACE = "DEL"
private const val UNLOCK_DELAY_MS = 5_000L
private const val MAX_WIDTH_UNITS = 9
private const val WORDS_PER_ROW = 3
private const val HOLD_PROGRESS = 0.6f

// ---------------------------------------------------------------- pin pad

/** Wrong-attempt copy for the pad. Digits stay local: the shell owns the PIN. */
@Immutable
private data class PinPadState(
    val filled: Int = PIN_START,
    val attemptsUsed: Int = 2,
    val attemptsMax: Int = 5,
)

/** Real/decoys/duress all arrive here; the pad is output, not a keypad toy. */
@Composable
fun PinPadScreen(onBack: () -> Unit = {}, onUnlocked: () -> Unit = {}) {
    var pad by remember { mutableStateOf(PinPadState()) }
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(UNLOCK_DELAY_MS)
        ready = true
    }
    BaseScreen(
        title = "PIN",
        status = "LOCKED",
        statusSeverity = Severity.WARN,
        onBack = onBack,
        action = { if (ready) PrimaryAction("UNLOCK", onClick = onUnlocked) },
    ) {
        ScreenColumn {
            item { PinProgress(filled = pad.filled) }
            item {
                NumeralText(
                    value = "•".repeat(pad.filled),
                    display = true,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
            item { PinError(used = pad.attemptsUsed, max = pad.attemptsMax) }
            item { MicroLabel("REAL / DECOY / DURESS — ANY THREE") }
            item {
                KeypadGrid(
                    rows = pinKeyRows(),
                    onKey = { spec -> pad = pad.after(spec.label) },
                )
            }
            item { GhostAction("USE BIOMETRIC", onClick = {}) }
        }
    }
}

private fun PinPadState.after(label: String): PinPadState = when (label) {
    BACKSPACE -> copy(filled = (filled - 1).coerceAtLeast(0))
    "" -> this
    else -> copy(filled = (filled + 1).coerceAtMost(PIN_LENGTH))
}

@Composable
private fun PinError(used: Int, max: Int) {
    val tokens = LocalCalistirTokens.current
    Box(
        modifier = Modifier
            .bloom(tokens.colors.alarm)
            .border(tokens.metrics.rule, tokens.colors.alarm, RoundedCornerShape(tokens.metrics.radius))
            .padding(horizontal = tokens.metrics.space12, vertical = tokens.metrics.space8),
    ) {
        MicroLabel("WRONG PIN / $used OF $max")
    }
}

/** Square entry slots. Filled slots take action ink, open slots stay hairline. */
@Composable
private fun PinProgress(filled: Int) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier.semantics { contentDescription = "$filled OF $PIN_LENGTH DIGITS" },
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space12),
    ) {
        repeat(PIN_LENGTH) { slot ->
            val open = slot >= filled
            Canvas(Modifier.size(tokens.metrics.space24)) {
                val weight = tokens.metrics.rule.toPx()
                if (open) {
                    drawRect(
                        color = tokens.colors.bracket,
                        topLeft = Offset(weight / HALF, weight / HALF),
                        size = Size(size.width - weight, size.height - weight),
                        style = Stroke(weight),
                    )
                } else {
                    drawRect(tokens.colors.action)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- step up

/** Biometric first, PIN second. The glyph is text, not an icon font. */
@Composable
fun StepUpScreen(onBack: () -> Unit = {}, onConfirm: () -> Unit = {}) {
    var filled by remember { mutableIntStateOf(STEP_UP_START) }
    BaseScreen(
        title = "STEP UP",
        status = "BIOMETRIC + PIN",
        onBack = onBack,
        action = { PrimaryAction("CONFIRM", onClick = onConfirm) },
    ) {
        ScreenColumn {
            item {
                val tokens = LocalCalistirTokens.current
                Panel(Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = tokens.metrics.space24)
                            .semantics { contentDescription = "BIOMETRIC SENSOR" },
                        contentAlignment = Alignment.Center,
                    ) {
                        NumeralText("◎", display = true, color = tokens.colors.action)
                    }
                }
            }
            item { MicroLabel("TOUCH SENSOR THEN ENTER PIN") }
            item {
                DotSlots(filled = filled, total = PIN_LENGTH)
            }
            item {
                KeypadGrid(
                    rows = pinKeyRows(),
                    onKey = { spec ->
                        filled = when (spec.label) {
                            BACKSPACE -> (filled - 1).coerceAtLeast(0)
                            "" -> filled
                            else -> (filled + 1).coerceAtMost(PIN_LENGTH)
                        }
                    },
                )
            }
            item { MicroLabel("CLASS 3 ONLY / CLASS 2 FALLS TO PIN") }
        }
    }
}

@Composable
private fun DotSlots(filled: Int, total: Int) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier.semantics { contentDescription = "$filled OF $total DIGITS" },
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space12),
    ) {
        repeat(total) { slot ->
            Canvas(Modifier.size(tokens.metrics.space12)) {
                val weight = tokens.metrics.rule.toPx()
                if (slot < filled) {
                    drawCircle(tokens.colors.action)
                } else {
                    drawCircle(
                        color = tokens.colors.bracket,
                        radius = (size.minDimension - weight) / HALF,
                        style = Stroke(weight),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------- backoff

private val LADDER_TIMES = listOf("0 S", "5 S", "10 S", "20 S", "30 S")

/** Lockout ladder. The current rung owns the only amber glow on the screen. */
@Composable
fun BackoffScreen(onBack: () -> Unit = {}, onBurn: () -> Unit = {}) {
    BaseScreen(
        title = "BACKOFF",
        status = "5 WRONG",
        statusSeverity = Severity.ALARM,
        onBack = onBack,
        action = {
            ActionBar(Modifier.fillMaxWidth()) {
                GhostAction("PIN AGAIN", modifier = Modifier.weight(1f), onClick = onBack)
                DangerAction("BURN", modifier = Modifier.weight(1f), onClick = onBurn)
            }
        },
    ) {
        ScreenColumn {
            item { BackoffWindow() }
            item { SectionRule("ATTEMPTS / DOUBLING") }
            itemsIndexed(LADDER_TIMES) { index, wait ->
                val tokens = LocalCalistirTokens.current
                val current = index == LADDER_TIMES.lastIndex
                KeyValueRow(
                    key = "ATTEMPT ${index + 1}",
                    value = wait,
                    state = if (current) ControlState.Focus else ControlState.Disabled,
                    modifier = if (current) Modifier.bloom(tokens.colors.action) else Modifier,
                )
            }
            item { MicroLabel("10 WRONG OFFERS BURN") }
        }
    }
}

@Composable
private fun BackoffWindow() {
    val tokens = LocalCalistirTokens.current
    BracketFrame(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = tokens.metrics.space8)
            .height(tokens.metrics.space48 * 2f),
        state = ControlState.Focus,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SegmentedCountdown(
                value = "00:30",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.metrics.space8)
                    .height(tokens.metrics.space48),
                description = "THIRTY SECONDS",
            )
            MicroLabel("DOUBLING / 30 S")
        }
    }
}

// ---------------------------------------------------------------- switch

/** Long-press illustration for `%`, then the two independent volumes. */
@Composable
fun DecoyUnlockScreen(onBack: () -> Unit = {}, onEnterReal: () -> Unit = {}) {
    BaseScreen(
        title = "SWITCH",
        status = "HOLD %",
        onBack = onBack,
        action = { PrimaryAction("ENTER REAL", onClick = onEnterReal) },
    ) {
        ScreenColumn {
            item { HoldHero() }
            item { SectionRule("VOLUMES") }
            item { VolumeRow("DECOY", "CALC / THIS SHELL", "ACTIVE", selected = true) }
            item { VolumeRow("REAL", "HIDDEN / 3 SEATS", "OPEN", selected = false) }
            item { MicroLabel("BIOMETRIC OPENS LAST VOLUME") }
        }
    }
}

@Composable
private fun HoldHero() {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "HOLD PERCENT FOR 1.2 S" },
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            NumeralText(
                value = "%",
                display = true,
                color = tokens.colors.action,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            HoldRule(fraction = HOLD_PROGRESS)
            MicroLabel("1.2 S HOLD")
        }
    }
}

/** A rule that fills from the left, 60% here: the gesture caught mid-hold. */
@Composable
private fun HoldRule(fraction: Float) {
    val tokens = LocalCalistirTokens.current
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(tokens.metrics.space4),
    ) {
        val mid = size.height / HALF
        drawLine(tokens.colors.bracket, Offset(0f, mid), Offset(size.width, mid), strokeWidth = size.height)
        drawLine(tokens.colors.action, Offset(0f, mid), Offset(size.width * fraction, mid), strokeWidth = size.height)
    }
}

@Composable
private fun VolumeRow(name: String, detail: String, chip: String, selected: Boolean) {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
            ) {
                MicroLabel(name)
                BodyText(detail)
            }
            Chip(chip, selected = selected, onClick = {})
        }
    }
}

// ---------------------------------------------------------------- recovery

private val RECOVERY_WORDS = listOf(
    "anchor", "twelve", "moda", "ledger", "ferry", "amber",
    "quiet", "stone", "window", "cobalt", "ninth", "drift",
)

/** Twelve words, numbered, written by hand in order. */
@Composable
fun RecoveryPhraseScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "RECOVERY",
        status = "12 WORDS",
        statusSeverity = Severity.WARN,
        onBack = onBack,
        action = {
            ActionBar(Modifier.fillMaxWidth()) {
                GhostAction("VERIFY", modifier = Modifier.weight(1f), onClick = {})
                PrimaryAction("DONE", modifier = Modifier.weight(1f), onClick = onBack)
            }
        },
    ) {
        ScreenColumn {
            item { MicroLabel("WRITE IN ORDER / NEVER PHOTO") }
            RECOVERY_WORDS.chunked(WORDS_PER_ROW).forEachIndexed { rowIndex, words ->
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    ) {
                        words.forEachIndexed { column, word ->
                            WordCell(
                                index = rowIndex * WORDS_PER_ROW + column + 1,
                                word = word,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    MicroLabel("HOLD TO REVEAL / BLUR UNDER REDUCE")
                }
            }
        }
    }
}

@Composable
private fun WordCell(index: Int, word: String, modifier: Modifier = Modifier) {
    val tokens = LocalCalistirTokens.current
    Panel(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
            NumeralText(index.toString().padStart(2, '0'))
            BodyText(word)
        }
    }
}

// ---------------------------------------------------------------- burn

private val BURN_CHECKS = listOf("KEYS FIRST", "FRESH DB", "PURGE 23 SURFACES")

/** Two phrases inside one ten-second window, then the ordered checks. */
@Composable
fun BurnConfirmScreen(onBack: () -> Unit = {}, onBurn: () -> Unit = {}) {
    BaseScreen(
        title = "BURN",
        status = "ARMED",
        statusSeverity = Severity.ALARM,
        onBack = onBack,
        action = { DangerAction("BURN REAL VOLUME", modifier = Modifier.fillMaxWidth(), onClick = onBurn) },
    ) {
        ScreenColumn {
            item { BurnWindow() }
            item { FactorPanel(label = "PHRASE A / ARMS BURN", placeholder = "SPEAK PHRASE A") }
            item { FactorPanel(label = "PHRASE B / 8 S LEFT", placeholder = "SPEAK PHRASE B") }
            item { SectionRule("CHECKS / BURN ORDER") }
            item { BurnChecks() }
            item { MicroLabel("DECOY SURVIVES / REAL DIES") }
        }
    }
}

@Composable
private fun BurnWindow() {
    val tokens = LocalCalistirTokens.current
    BracketFrame(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = tokens.metrics.space8)
            .height(tokens.metrics.space48 * 1.5f),
        state = ControlState.Focus,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SegmentedCountdown(
                value = "00:10",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = tokens.metrics.space8)
                    .height(tokens.metrics.space48),
                description = "TEN SECONDS",
            )
            MicroLabel("TWO-FACTOR WINDOW")
        }
    }
}

@Composable
private fun FactorPanel(label: String, placeholder: String) {
    var value by rememberSaveable { mutableStateOf("") }
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        ) {
            MicroLabel(label)
            FieldText(
                value = value,
                placeholder = placeholder,
                onValueChange = { value = it },
            )
        }
    }
}

@Composable
private fun BurnChecks() {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
            BURN_CHECKS.forEach { check ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MicroLabel(check, Modifier.weight(1f))
                    SeverityTag(Severity.INFO, "PASS")
                }
            }
        }
    }
}

// ---------------------------------------------------------------- drill

private enum class DrillStatus(val label: String, val severity: Severity) {
    PASS("PASS", Severity.INFO),
    DONE("DONE", Severity.INFO),
    RUNNING("RUNNING", Severity.WARN),
    QUEUED("QUEUED", Severity.INFO),
}

@Immutable
private data class DrillStep(val label: String, val timing: String, val status: DrillStatus)

private val DRILL_STEPS = listOf(
    DrillStep("SHRED KEYS", "0.8 S", DrillStatus.PASS),
    DrillStep("CLOSE DB", "0.2 S", DrillStatus.DONE),
    DrillStep("DELETE PAGES", "1.1 S", DrillStatus.RUNNING),
    DrillStep("ROTATE DEK", "0.4 S", DrillStatus.QUEUED),
    DrillStep("PURGE SURFACES", "0.9 S", DrillStatus.QUEUED),
    DrillStep("VERIFY EMPTY", "0.5 S", DrillStatus.QUEUED),
)

/** Rehearsed burn with real timings; the total is the verdict. */
@Composable
fun BurnDrillScreen(onBack: () -> Unit = {}) {
    BaseScreen(
        title = "BURN DRILL",
        status = "REHEARSAL",
        onBack = onBack,
        action = { PrimaryAction("START DRILL", onClick = {}) },
    ) {
        ScreenColumn {
            item { MicroLabel("TARGET UNDER 4 S / WALL CLOCK") }
            items(DRILL_STEPS) { step ->
                val tokens = LocalCalistirTokens.current
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MicroLabel(step.label, Modifier.weight(1f))
                    NumeralText(step.timing)
                    SeverityTag(step.status.severity, step.status.label)
                }
            }
            item { SectionRule("TOTAL / WALL CLOCK") }
            item {
                val tokens = LocalCalistirTokens.current
                KeyValueRow(
                    key = "TOTAL",
                    value = "3.9 S / BUDGET 4 S",
                    state = ControlState.Focus,
                    modifier = Modifier.bloom(tokens.colors.action),
                )
            }
        }
    }
}

// ---------------------------------------------------------------- shell

@Composable
private fun ScreenColumn(content: LazyListScope.() -> Unit) {
    val tokens = LocalCalistirTokens.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = tokens.metrics.space8),
            content = content,
        )
    }
}

private const val HALF = 2f

private fun key(label: String, hint: String) = KeySpec(label = label, hint = hint)

private fun pinKeyRows(): List<List<KeySpec>> = listOf(
    listOf(key("1", "one"), key("2", "two"), key("3", "three")),
    listOf(key("4", "four"), key("5", "five"), key("6", "six")),
    listOf(key("7", "seven"), key("8", "eight"), key("9", "nine")),
    listOf(KeySpec(label = "", hint = null), key("0", "zero"), key(BACKSPACE, "delete")),
)
