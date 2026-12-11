package ai.feature.lock.decoy

import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.KeySpec
import ai.calistir.design.components.KeypadGrid
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.ScanlineLayer
import ai.calistir.design.components.bloom
import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.design.themes.LocalReduceMotion
import ai.calistir.design.themes.LocalThemeSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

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
    val spec = LocalThemeSpec.current
    val reduce = LocalReduceMotion.current
    Box(
        modifier = modifier.fillMaxSize().background(tokens.colors.bg).windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = tokens.metrics.space48 * MAX_WIDTH_UNITS)
                .padding(horizontal = tokens.metrics.gutter, vertical = tokens.metrics.space8),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            Header(state)
            ScanlineLayer(enabled = spec.scanlines && !reduce) {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                    DisplayValue(
                        value = state.display,
                        caption = state.error ?: "DEG",
                        modifier = (if (state.error != null) {
                            Modifier.bloom(tokens.colors.alarm)
                        } else {
                            Modifier
                        }).semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MemoryRow(state, onKey)
            }
            History(state, Modifier.weight(1f))
            MicroLabel("HOLD % TO SWITCH", state = ControlState.Disabled)
            Keypad(Modifier.fillMaxWidth(), onKey, onUnlock)
            androidx.compose.foundation.layout.Spacer(Modifier.height(tokens.metrics.space12))
        }
    }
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
private fun History(state: DecoyState, modifier: Modifier) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4, Alignment.Bottom),
    ) {
        state.history.take(HISTORY_SHOWN).forEach { line -> NumeralText(line, color = tokens.colors.textDim) }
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

private fun keyRows(onKey: (DecoyKey) -> Unit, onUnlock: () -> Unit): List<List<KeySpec>> {
    fun key(label: String, key: DecoyKey, hint: String, accent: Boolean = false, wide: Boolean = false) =
        KeySpec(label = label, hint = hint, accent = accent, wide = wide, onClick = { onKey(key) })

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
            key("=", DecoyKey.EQUALS, "equals", accent = true),
        ),
    )
}
