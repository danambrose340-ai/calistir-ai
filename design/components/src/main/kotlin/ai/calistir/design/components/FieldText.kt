package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/**
 * Single-line field. Validation copy belongs to the caller: an [error] line
 * keeps its own alarm frame, so it outranks the shell border. [maxLength]
 * clamps every edit, and the clear affordance only exists while the field is
 * editable and non-empty.
 */
@Suppress("LongParameterList")
@Composable
fun FieldText(
    value: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    error: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    keyboard: KeyboardType = KeyboardType.Text,
    maxLength: Int? = null,
    onValueChange: ((String) -> Unit)? = null,
    onImeAction: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    val radius = RoundedCornerShape(tokens.metrics.radius)
    val alarm = error
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(FIELD_TEXT_TAG)
                .controlFrame(tokens, state)
                .then(
                    if (alarm == null) {
                        Modifier
                    } else {
                        Modifier
                            .border(tokens.metrics.rule, tokens.colors.alarm, radius)
                            .semantics { error(alarm) }
                    },
                )
                .padding(horizontal = tokens.metrics.gutter),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = value,
                    onValueChange = { raw ->
                        val next = if (maxLength == null) raw else raw.take(maxLength.coerceAtLeast(0))
                        onValueChange?.invoke(next)
                    },
                    enabled = state.isEnabled(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboard, imeAction = imeAction),
                    keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() }),
                    textStyle = TextStyle(
                        fontFamily = tokens.fontBody,
                        fontSize = tokens.metrics.type.body.sp,
                        color = tokens.colors.text,
                    ),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (value.isEmpty()) BodyText(placeholder, state = ControlState.Disabled)
                        inner()
                    },
                )
                if (value.isNotEmpty() && state.isEnabled()) {
                    IconAction("×", "Clear", onClick = { onValueChange?.invoke("") })
                }
            }
        }
        if (alarm != null) {
            Text(
                text = alarm,
                style = TextStyle(
                    fontFamily = tokens.fontBody,
                    fontSize = tokens.metrics.type.meta.sp,
                    lineHeight = (tokens.metrics.type.meta * tokens.metrics.leadingTight).sp,
                ),
                color = tokens.colors.alarm,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal const val FIELD_TEXT_TAG = "field-text"

@Preview(name = "field-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun FieldWire() = FieldPreview(Theme.Wire)

@Preview(name = "field-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun FieldAtlas() = FieldPreview(Theme.Atlas)

@Preview(name = "field-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun FieldContrast() = FieldPreview(Theme.HighContrast)

@Preview(name = "field-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun FieldDim() = FieldPreview(Theme.Dim)

@Preview(name = "field-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun FieldMiami() = FieldPreview(Theme.Miami)

@Preview(name = "field-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun FieldMono() = FieldPreview(Theme.Mono)

@Composable
private fun FieldPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        FieldText(
            value = "34 ABC 123",
            placeholder = "Floor price",
            state = state,
            error = if (state == ControlState.Press || state == ControlState.Focus) null else "Below the market floor.",
            onValueChange = {},
        )
    }
}
