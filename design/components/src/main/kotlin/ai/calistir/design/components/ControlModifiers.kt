package ai.calistir.design.components

import ai.calistir.design.tokens.CalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/** Minimum target only, for components that draw their own shell. */
internal fun Modifier.sizeTarget(tokens: CalistirTokens): Modifier =
    sizeIn(minWidth = tokens.metrics.touchMin, minHeight = tokens.metrics.touchMin)

/** Disabled-safe click semantics, no ripple. */
@Composable
internal fun Modifier.clickableControl(state: ControlState, onClick: (() -> Unit)?): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return semantics { role = Role.Button }
        .clickable(
            enabled = state.isEnabled(),
            indication = null,
            interactionSource = interaction,
            role = Role.Button,
            onClick = { onClick?.invoke() },
        )
}

/** Disabled dim for components that do not go through controlFrame. */
internal fun Modifier.disabledDim(state: ControlState): Modifier =
    if (state.isEnabled()) this else alpha(DISABLED_ALPHA)

/** Opaque fill, appended in place. */
internal fun Modifier.painted(colour: androidx.compose.ui.graphics.Color): Modifier =
    this.background(colour)

/**
 * Route every axis through the geometric focus search. A D-pad then walks the
 * grid by position instead of the linear next/previous chain.
 */
internal fun Modifier.focusAxes(): Modifier = focusProperties {
    up = FocusRequester.Default
    down = FocusRequester.Default
    left = FocusRequester.Default
    right = FocusRequester.Default
}

/** Marks a set of controls as one focus group; each child fires its own ring. */
fun Modifier.controlGroup(): Modifier = focusGroup()
