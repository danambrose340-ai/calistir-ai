package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.tooling.preview.Preview

/**
 * One key definition for [KeypadGrid]. Hints are short by convention: past
 * roughly ten characters the cell ellipsizes rather than grows the row.
 */
data class KeySpec(
    val label: String,
    val hint: String? = null,
    val accent: Boolean = false,
    val wide: Boolean = false,
    val bracketed: Boolean = false,
    val onClick: (() -> Unit)? = null,
    val onLongClick: (() -> Unit)? = null,
)

/**
 * Key matrix. Rows own traversal order; the caller owns the key tree. Every
 * row is exactly one touch target tall, so uneven hints cannot stagger it.
 */
@Composable
fun KeypadGrid(
    rows: List<List<KeySpec>>,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onKey: (KeySpec) -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
        rows.forEachIndexed { r, row ->
            Row(
                modifier = Modifier.height(tokens.metrics.touchMin),
                horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            ) {
                row.forEachIndexed { c, key ->
                    KeyCell(
                        label = key.label,
                        hint = key.hint,
                        accent = key.accent,
                        bracketed = key.bracketed,
                        state = state,
                        modifier = Modifier
                            .weight(if (key.wide) WIDE else 1f)
                            .semanticsTraversal(r * row.size + c)
                            .fillMaxWidth(),
                        onClick = { onKey(key); key.onClick?.invoke() },
                        onLongClick = key.onLongClick,
                    )
                }
            }
        }
    }
}

private const val WIDE = 2f

private fun Modifier.semanticsTraversal(index: Int): Modifier =
    semantics { traversalIndex = index.toFloat() }

@Preview(name = "keypad-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeypadWire() = KeypadPreview(Theme.Wire)

@Preview(name = "keypad-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeypadAtlas() = KeypadPreview(Theme.Atlas)

@Preview(name = "keypad-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeypadContrast() = KeypadPreview(Theme.HighContrast)

@Preview(name = "keypad-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeypadDim() = KeypadPreview(Theme.Dim)

@Preview(name = "keypad-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeypadMiami() = KeypadPreview(Theme.Miami)

@Preview(name = "keypad-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeypadMono() = KeypadPreview(Theme.Mono)

private val demoRows = listOf(
    listOf(KeySpec("7", hint = "seven"), KeySpec("8"), KeySpec("9"), KeySpec("÷")),
    listOf(KeySpec("4", hint = "four"), KeySpec("5"), KeySpec("6"), KeySpec("×", hint = "hold", bracketed = true)),
)

@Composable
private fun KeypadPreview(theme: Theme) {
    ComponentPreview(theme) { state -> KeypadGrid(demoRows, state = state) }
}
