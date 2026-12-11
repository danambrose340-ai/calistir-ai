package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.flow.collect

/**
 * Calculator key. Shape is the component's; action and label belong to the
 * caller. Minimum target is enforced in controlFrame.
 *
 * Digit and hint are single-line by contract: the hint ellipsizes instead of
 * wrapping, so every row keeps the 48 dp touch height. Keep hints to roughly
 * ten characters; longer ones stay legible but truncate.
 */
@Composable
fun KeyCell(
    label: String,
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    hint: String? = null,
    accent: Boolean = false,
    bracketed: Boolean = false,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val showHint = hint != null && androidx.compose.ui.platform.LocalDensity.current.fontScale < HINT_SCALE_LIMIT
    var heldDown by remember { mutableStateOf(false) }
    val effective = if (heldDown) ControlState.Press else state
    LaunchedEffect(interaction, haptics) {
        interaction.interactions.collect { event ->
            if (event is PressInteraction.Press) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
    val gesture = if (onLongClick == null) {
        Modifier.controlFrame(tokens, effective, onClick, source = interaction)
    } else {
        Modifier
            .controlFrame(tokens, effective, source = interaction)
            .longPressGesture(tokens.metrics.motion.unlockHold, state, onClick, onLongClick, haptics) {
                heldDown = it
            }
    }
    val ink = when {
        accent -> tokens.colors.action
        state.isEnabled() -> tokens.colors.text
        else -> tokens.colors.textMuted
    }
    Column(
        modifier = modifier
            .then(gesture)
            .then(if (bracketed) Modifier.cornerBrackets(tokens.colors.action) else Modifier)
            .semantics { contentDescription = hint ?: label }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = tokens.fontDisplay,
                fontSize = tokens.metrics.type.key.sp,
                lineHeight = tokens.metrics.type.key.sp,
                fontFeatureSettings = "tnum",
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.02f.em(),
            ),
            color = ink,
        )
        if (showHint) {
            Text(
                text = hint.orEmpty().uppercase(),
                modifier = Modifier.padding(horizontal = tokens.metrics.space4),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.micro.sp,
                    lineHeight = tokens.metrics.type.micro.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.06f.em(),
                ),
                color = tokens.colors.textMuted,
            )
        }
    }
}

@Preview(name = "key-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyWire() = KeyPreview(Theme.Wire)

@Preview(name = "key-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyAtlas() = KeyPreview(Theme.Atlas)

@Preview(name = "key-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyContrast() = KeyPreview(Theme.HighContrast)

@Preview(name = "key-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyDim() = KeyPreview(Theme.Dim)

@Preview(name = "key-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyMiami() = KeyPreview(Theme.Miami)

@Preview(name = "key-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun KeyMono() = KeyPreview(Theme.Mono)

@Composable
private fun KeyPreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        KeyCell("=", hint = "equals", accent = true, bracketed = true, state = state)
    }
}

/** Above this font scale the hint yields its cell to the digit. */
private const val HINT_SCALE_LIMIT = 1.3f

/** Press-or-hold gesture. Hold threshold comes from tokens, not the platform. */
private fun Modifier.longPressGesture(
    holdMillis: Long,
    state: ControlState,
    onClick: (() -> Unit)?,
    onLongClick: () -> Unit,
    haptics: HapticFeedback,
    onPressed: (Boolean) -> Unit,
): Modifier = pointerInput(state, holdMillis, onPressed) {
    if (!state.isEnabled()) return@pointerInput
    awaitEachGesture {
        val down = awaitFirstDown()
        onPressed(true)
        val up = waitForUpOrCancellation()
        onPressed(false)
        val held = up != null && up.uptimeMillis - down.uptimeMillis >= holdMillis
        if (held) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongClick()
        } else {
            onClick?.invoke()
        }
    }
}
