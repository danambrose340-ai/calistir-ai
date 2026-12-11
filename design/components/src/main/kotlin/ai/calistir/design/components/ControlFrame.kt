package ai.calistir.design.components

import ai.calistir.design.tokens.CalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/** Surface role of a control. Tone is structure; state only modulates it. */
enum class SurfaceTone { FLAT, SURFACE, RAISED, SUNKEN, ACTION }

/**
 * The shared control shell: minimum target, 2 px radius, tone ground, state
 * border, click semantics. Interaction paints itself; a caller-supplied
 * [ControlState] wins so captures stay deterministic. Target size is enforced
 * here, not per call site.
 */
@Composable
fun Modifier.controlFrame(
    tokens: CalistirTokens,
    state: ControlState,
    onClick: (() -> Unit)? = null,
    tone: SurfaceTone = SurfaceTone.SURFACE,
    role: Role = Role.Button,
    source: MutableInteractionSource? = null,
): Modifier {
    val interaction = source ?: remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val effective = when {
        state == ControlState.Disabled -> ControlState.Disabled
        state == ControlState.Press || state == ControlState.Focus -> state
        pressed -> ControlState.Press
        focused -> ControlState.Focus
        else -> ControlState.Idle
    }
    val radius = RoundedCornerShape(tokens.metrics.radius)
    val background = when (tone) {
        SurfaceTone.FLAT -> when (effective) {
            ControlState.Press -> tokens.colors.action.copy(alpha = PRESS_TINT)
            ControlState.Disabled -> tokens.colors.surface.copy(alpha = DISABLED_ALPHA)
            else -> androidx.compose.ui.graphics.Color.Transparent
        }
        SurfaceTone.SUNKEN -> tokens.colors.sunken
        SurfaceTone.SURFACE -> when (effective) {
            ControlState.Press -> tokens.colors.action.copy(alpha = PRESS_TINT)
            ControlState.Disabled -> tokens.colors.surface.copy(alpha = DISABLED_ALPHA)
            else -> tokens.colors.surface
        }
        SurfaceTone.RAISED -> tokens.colors.raised
        SurfaceTone.ACTION -> when (effective) {
            ControlState.Press -> tokens.colors.action.copy(alpha = PRESS_ACTION)
            ControlState.Disabled -> tokens.colors.action.copy(alpha = DISABLED_ACTION)
            else -> tokens.colors.action
        }
    }
    val border = when {
        tone == SurfaceTone.ACTION -> tokens.colors.action
        effective == ControlState.Focus -> tokens.colors.action
        effective == ControlState.Press -> tokens.colors.action.copy(alpha = PRESS_BORDER)
        effective == ControlState.Disabled -> tokens.colors.bracket.copy(alpha = DISABLED_ALPHA)
        else -> tokens.colors.bracket
    }
    val shadowed = if (tone == SurfaceTone.RAISED) {
        Modifier.hardShadow(color = tokens.colors.bracket)
    } else {
        Modifier
    }
    return this
        .sizeIn(minWidth = tokens.metrics.touchMin, minHeight = tokens.metrics.touchMin)
        .then(shadowed)
        .clip(radius)
        .background(background)
        .border(tokens.metrics.rule, border, radius)
        .semantics { this.role = role }
        .focusable(enabled = effective != ControlState.Disabled, interactionSource = interaction)
        .clickable(
            enabled = effective != ControlState.Disabled,
            indication = null,
            interactionSource = interaction,
            role = role,
            onClick = { onClick?.invoke() },
        )
}

internal const val PRESS_TINT = 0.16f
internal const val PRESS_BORDER = 0.7f
internal const val DISABLED_ALPHA = 0.45f
internal const val PRESS_ACTION = 0.82f
internal const val DISABLED_ACTION = 0.5f
