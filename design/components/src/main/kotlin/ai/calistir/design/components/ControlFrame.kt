package ai.calistir.design.components

import ai.calistir.design.tokens.CalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/**
 * The shared control shell: minimum target, 2 px radius, state ground and
 * border, click semantics. Target size is enforced here, not per call site.
 */
@Composable
fun Modifier.controlFrame(
    tokens: CalistirTokens,
    state: ControlState,
    onClick: (() -> Unit)? = null,
    role: Role = Role.Button,
): Modifier {
    val radius = RoundedCornerShape(tokens.metrics.radius)
    val background = when (state) {
        ControlState.Idle, ControlState.Focus -> tokens.colors.surface
        ControlState.Press -> tokens.colors.action.copy(alpha = PRESS_TINT)
        ControlState.Disabled -> tokens.colors.surface.copy(alpha = DISABLED_ALPHA)
    }
    val border = when (state) {
        ControlState.Focus -> tokens.colors.action
        ControlState.Press -> tokens.colors.action.copy(alpha = PRESS_BORDER)
        ControlState.Idle -> tokens.colors.bracket
        ControlState.Disabled -> tokens.colors.bracket.copy(alpha = DISABLED_ALPHA)
    }
    val interaction = remember { MutableInteractionSource() }
    return this
        .sizeIn(minWidth = tokens.metrics.touchMin, minHeight = tokens.metrics.touchMin)
        .clip(radius)
        .background(background)
        .border(tokens.metrics.bracketWidth, border, radius)
        .semantics { this.role = role }
        .clickable(
            enabled = state.isEnabled(),
            indication = null,
            interactionSource = interaction,
            role = role,
            onClick = { onClick?.invoke() },
        )
}

internal const val PRESS_TINT = 0.16f
internal const val PRESS_BORDER = 0.7f
internal const val DISABLED_ALPHA = 0.45f
