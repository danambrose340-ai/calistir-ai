package ai.feature.lock.decoy

import ai.calistir.design.components.BracketFrame
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ChromeRail
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.KeySpec
import ai.calistir.design.components.KeypadGrid
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.RailVariant
import ai.calistir.design.components.ScanlineLayer
import ai.calistir.design.components.bloom
import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.design.themes.LocalReduceMotion
import ai.calistir.design.themes.LocalThemeSpec
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import kotlinx.coroutines.delay

/**
 * The decoy: a calculator, nothing more. Unlock is a long-press on `%`; the
 * footnote names it once so the gesture is discoverable, not advertised.
 */
@Composable
fun DecoyScreen(
    state: DecoyState,
    modifier: Modifier = Modifier,
    onKey: (DecoyKey) -> Unit = {},
    onUnlock: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    val wide = LocalConfiguration.current.screenWidthDp >= WIDE_MIN_WIDTH
    Box(
        modifier = modifier.fillMaxSize().background(tokens.colors.bg).windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS)
                .padding(horizontal = tokens.metrics.gutter, vertical = tokens.metrics.space8),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4, Alignment.Bottom),
        ) {
            Header(state)
            if (wide) {
                Row(Modifier.fillMaxWidth()) {
                    MemoryColumn(
                        modifier = Modifier.width(tokens.metrics.space48).padding(top = tokens.metrics.space8),
                        state = state,
                        onKey = onKey,
                    )
                    DisplayPanel(
                        state = state,
                        modifier = Modifier.weight(1f).padding(end = tokens.metrics.space8),
                    )
                }
            } else {
                DisplayPanel(state = state)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MemoryRow(state, onKey)
                }
            }
            History(state, Modifier.weight(HISTORY_WEIGHT))
            ChromeRail(RailVariant.TOP, modifier = Modifier.fillMaxWidth())
            MicroLabel("HOLD % TO SWITCH", state = ControlState.Disabled)
            Keypad(Modifier.weight(KEYPAD_WEIGHT), onKey, onUnlock)
        }
    }
}

@Composable
private fun DisplayPanel(state: DecoyState, modifier: Modifier = Modifier) {
    val tokens = LocalCalistirTokens.current
    val reduce = LocalReduceMotion.current
    val shake = remember { Animatable(0f) }
    val step = with(LocalDensity.current) { tokens.metrics.space4.toPx() }
    LaunchedEffect(state.equalsPulse, reduce) {
        if (reduce || state.error == null || state.equalsPulse == 0) return@LaunchedEffect
        shake.animateTo(-step, tween(tokens.metrics.motion.transition / SHAKE_STEPS))
        shake.animateTo(step, tween(tokens.metrics.motion.transition / SHAKE_STEPS))
        shake.animateTo(0f, tween(tokens.metrics.motion.transition / SHAKE_STEPS))
    }
    var pulsing by remember { mutableStateOf(false) }
    LaunchedEffect(state.equalsPulse) {
        if (state.equalsPulse == 0) return@LaunchedEffect
        pulsing = true
        delay(tokens.metrics.motion.press.toLong())
        pulsing = false
    }
    val flash by animateColorAsState(
        targetValue = if (pulsing) tokens.colors.action.copy(alpha = PULSE_TINT) else Color.Transparent,
        animationSpec = tween(tokens.metrics.motion.press),
        label = "equals-pulse",
    )
    ScanlineLayer(enabled = LocalThemeSpec.current.scanlines && !reduce) {
        BracketFrame(modifier = modifier.graphicsLayer { translationX = shake.value }) {
            Box {
                DisplayValue(
                    value = state.display,
                    caption = state.error ?: "DEG",
                    modifier = (if (state.error != null) {
                        Modifier.bloom(tokens.colors.alarm)
                    } else {
                        Modifier
                    }).displaySemantics(state),
                )
                Box(Modifier.matchParentSize().background(flash))
            }
        }
    }
}

/** A live region only while there is an announcement; results read as results. */
private fun Modifier.displaySemantics(state: DecoyState): Modifier = semantics {
    if (state.announcement == null) return@semantics
    liveRegion = LiveRegionMode.Polite
    if (state.error == null) contentDescription = "Result ${state.display}"
}

@Composable
private fun Header(state: DecoyState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MicroLabel("CALISTIR / CALC")
        MicroLabel(if (state.memory == null) "MEM —" else "MEM ${state.memory}")
    }
}

@Composable
private fun MemoryRow(state: DecoyState, onKey: (DecoyKey) -> Unit) {
    val tokens = LocalCalistirTokens.current
    Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
        Chip("MC", selected = state.memory != null, onClick = { onKey(DecoyKey.MEMORY_CLEAR) })
        Chip("MR", selected = false, onClick = { onKey(DecoyKey.MEMORY_RECALL) })
        Chip("M+", selected = false, onClick = { onKey(DecoyKey.MEMORY_ADD) })
        Chip("M−", selected = false, onClick = { onKey(DecoyKey.MEMORY_SUB) })
    }
}

@Composable
private fun MemoryColumn(modifier: Modifier, state: DecoyState, onKey: (DecoyKey) -> Unit) {
    val tokens = LocalCalistirTokens.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
        Chip("MC", selected = state.memory != null, onClick = { onKey(DecoyKey.MEMORY_CLEAR) })
        Chip("MR", selected = false, onClick = { onKey(DecoyKey.MEMORY_RECALL) })
        Chip("M+", selected = false, onClick = { onKey(DecoyKey.MEMORY_ADD) })
        Chip("M−", selected = false, onClick = { onKey(DecoyKey.MEMORY_SUB) })
    }
}

@Composable
private fun History(state: DecoyState, modifier: Modifier) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4, Alignment.Bottom),
    ) {
        state.history.take(HISTORY_SHOWN).forEach { line -> MetaText(line) }
    }
}

@Composable
private fun Keypad(modifier: Modifier, onKey: (DecoyKey) -> Unit, onUnlock: () -> Unit) {
    KeypadGrid(
        rows = keyRows(onKey, onUnlock),
        modifier = modifier,
        onKey = { spec -> spec.onClick?.invoke() },
    )
}

private const val HISTORY_SHOWN = 3
private const val MAX_WIDTH_UNITS = 9
private const val HISTORY_WEIGHT = 0.18f
private const val KEYPAD_WEIGHT = 0.72f
private const val WIDE_MIN_WIDTH = 400
private const val SHAKE_STEPS = 3

/** Mirrors PRESS_TINT in ControlFrame, which is module-internal. */
private const val PULSE_TINT = 0.16f

private fun keyRows(onKey: (DecoyKey) -> Unit, onUnlock: () -> Unit): List<List<KeySpec>> {
    fun key(
        label: String,
        key: DecoyKey,
        hint: String,
        accent: Boolean = false,
        wide: Boolean = false,
        bracketed: Boolean = false,
    ) = KeySpec(
        label = label,
        hint = hint,
        accent = accent,
        wide = wide,
        bracketed = bracketed,
        onClick = { onKey(key) },
    )

    return listOf(
        listOf(
            key("C", DecoyKey.CLEAR, "clear"),
            key("±", DecoyKey.SIGN, "sign"),
            KeySpec(label = "%", hint = "hold", onClick = { onKey(DecoyKey.PERCENT) }, onLongClick = onUnlock),
            key("÷", DecoyKey.DIV, "div", accent = true),
        ),
        listOf(
            key("7", DecoyKey.SEVEN, "seven"), key("8", DecoyKey.EIGHT, "eight"),
            key("9", DecoyKey.NINE, "nine"), key("×", DecoyKey.MUL, "times", accent = true),
        ),
        listOf(
            key("4", DecoyKey.FOUR, "four"), key("5", DecoyKey.FIVE, "five"),
            key("6", DecoyKey.SIX, "six"), key("−", DecoyKey.SUB, "minus", accent = true),
        ),
        listOf(
            key("1", DecoyKey.ONE, "one"), key("2", DecoyKey.TWO, "two"),
            key("3", DecoyKey.THREE, "three"), key("+", DecoyKey.ADD, "plus", accent = true),
        ),
        listOf(
            key("0", DecoyKey.ZERO, "zero", wide = true),
            key(".", DecoyKey.DOT, "point"),
            key("=", DecoyKey.EQUALS, "equals", accent = true, bracketed = true),
        ),
    )
}
