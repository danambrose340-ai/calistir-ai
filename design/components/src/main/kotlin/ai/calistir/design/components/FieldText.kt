package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview

/** Single-line field. Validation copy belongs to the caller. */
@Composable
fun FieldText(
    value: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    onValueChange: ((String) -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .controlFrame(tokens, state)
            .padding(horizontal = tokens.metrics.gutter),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = { onValueChange?.invoke(it) },
            enabled = state.isEnabled(),
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = tokens.fontBody,
                fontSize = tokens.metrics.type.body.sp,
                color = tokens.colors.text,
            ),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                if (value.isEmpty()) BodyText(placeholder, state = ControlState.Disabled)
                inner()
            },
        )
    }
}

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
    ComponentPreview(theme) { state -> FieldText("", "Floor price", state = state) }
}
