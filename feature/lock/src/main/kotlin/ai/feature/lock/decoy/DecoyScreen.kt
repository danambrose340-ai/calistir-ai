package ai.feature.lock.decoy

import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.dp
import ai.calistir.design.components.KeySpec
import ai.calistir.design.components.KeypadGrid
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics

/**
 * The decoy: a calculator, nothing more. The unlock affordance is a long-press
 * on `%`; it fires a callback and changes nothing on screen.
 */
@Composable
fun DecoyScreen(
    state: DecoyState,
    modifier: Modifier = Modifier,
    onKey: (DecoyKey) -> Unit = {},
    onUnlock: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.colors.bg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(tokens.metrics.gutter),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        MemoryRow(state, onKey)
        DisplayValue(state.display, caption = state.error ?: "CALCULATOR")
        HistoryBlock(state, Modifier.weight(0.22f))
        Keypad(state.entry.length, Modifier.weight(if (state.entry.length > LONG_ENTRY) 0.62f else 0.78f), onKey, onUnlock)
    }
}

@Composable
private fun MemoryRow(state: DecoyState, onKey: (DecoyKey) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(ai.calistir.design.tokens.TokenMetricsDefaults.Default.grid.dp)) {
        val memory = state.memory
        Chip("MC", selected = memory != null, onClick = { onKey(DecoyKey.MEMORY_CLEAR) })
        Chip("MR", selected = false, onClick = { onKey(DecoyKey.MEMORY_RECALL) })
        Chip("M+", selected = false, onClick = { onKey(DecoyKey.MEMORY_ADD) })
        Chip("M−", selected = false, onClick = { onKey(DecoyKey.MEMORY_SUB) })
        if (memory != null) MetaText("M $memory")
    }
}

@Composable
private fun HistoryBlock(state: DecoyState, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ai.calistir.design.tokens.TokenMetricsDefaults.Default.grid.dp / 2),
    ) {
        state.history.take(HISTORY_SHOWN).forEach { line -> MetaText(line) }
        if (state.error != null) {
            BodyText(state.error, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
    }
}

@Composable
private fun Keypad(entryLength: Int, modifier: Modifier, onKey: (DecoyKey) -> Unit, onUnlock: () -> Unit) {
    KeypadGrid(
        rows = keyRows(onKey, onUnlock),
        onKey = { spec -> spec.onClick?.invoke() },
        modifier = modifier,
    )
}

private const val HISTORY_SHOWN = 3
private const val LONG_ENTRY = 8

private fun keyRows(onKey: (DecoyKey) -> Unit, onUnlock: () -> Unit): List<List<KeySpec>> {
    fun key(label: String, key: DecoyKey, hint: String, accent: Boolean = false, wide: Boolean = false) =
        KeySpec(label = label, hint = hint, accent = accent, wide = wide, onClick = { onKey(key) })

    val percent = KeySpec(
        label = "%",
        hint = "percent, hold to unlock",
        onClick = { onKey(DecoyKey.PERCENT) },
        onLongClick = onUnlock,
    )
    return listOf(
        listOf(
            key("C", DecoyKey.CLEAR, "clear"),
            key("±", DecoyKey.SIGN, "sign"),
            percent,
            key("÷", DecoyKey.DIV, "divided by", accent = true),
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
            key(".", DecoyKey.DOT, "decimal point"),
            key("=", DecoyKey.EQUALS, "equals", accent = true),
        ),
    )
}

