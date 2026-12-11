package ai.calistir.design.components

import ai.calistir.design.themes.LocalThemeSpec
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/** Surface role of a control. Tone is structure; state only modulates it. */
enum class SurfaceTone { FLAT, SURFACE, RAISED, SUNKEN, ACTION }

/**
 * The shared control shell: minimum target, 2 px radius, tone ground, state
 * border, click semantics, focus ring and press audition. Interaction paints
 * itself; a caller-supplied [ControlState] wins so captures stay
 * deterministic. The active [LocalThemeSpec] decides whether idle chrome is
 * drawn at all. Target size is enforced here, not per call site.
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
    val spec = LocalThemeSpec.current
    val sound = rememberSoundFx()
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
    val actionFill = if (spec.fillInk) tokens.colors.text else tokens.colors.action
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
            ControlState.Press -> actionFill.copy(alpha = PRESS_ACTION)
            ControlState.Disabled -> actionFill.copy(alpha = DISABLED_ACTION)
            else -> actionFill
        }
    }
    val border = when (effective) {
        ControlState.Focus -> null
        ControlState.Press -> tokens.colors.action.copy(alpha = PRESS_BORDER)
        else -> spec.borderColour(tokens, focused = false, disabled = effective == ControlState.Disabled)
    }
    val borderModifier = if (border == null) {
        Modifier
    } else {
        Modifier.border(tokens.metrics.rule, border, radius)
    }
    val ringInk = spec.borderColour(tokens, focused = true, disabled = false) ?: tokens.colors.action
    val shadowed = if (tone == SurfaceTone.RAISED) {
        Modifier.hardShadow(color = tokens.colors.bracket)
    } else {
        Modifier
    }
    LaunchedEffect(pressed) {
        if (pressed) sound.play(SoundFx.PRESS)
    }
    return this
        .sizeIn(minWidth = tokens.metrics.touchMin, minHeight = tokens.metrics.touchMin)
        .then(shadowed)
        .clip(radius)
        .background(background)
        .then(borderModifier)
        .focusRing(tokens, tone, effective == ControlState.Focus, ringInk)
        .semantics { this.role = role }
        .focusAxes()
        .focusable(enabled = effective != ControlState.Disabled, interactionSource = interaction)
        .clickable(
            enabled = effective != ControlState.Disabled,
            indication = null,
            interactionSource = interaction,
            role = role,
            onClick = { onClick?.invoke() },
        )
}

/**
 * Inset focus ring: a background hairline one rule in, then the action rule at
 * the edge for every non-ACTION tone. ACTION already carries a filled ground,
 * so it keeps only the hairline notch.
 */
private fun Modifier.focusRing(
    tokens: CalistirTokens,
    tone: SurfaceTone,
    active: Boolean,
    ink: androidx.compose.ui.graphics.Color,
): Modifier = if (!active) {
    this
} else {
    drawBehind {
        val corner = CornerRadius(tokens.metrics.radius.toPx())
        val hair = tokens.metrics.hairline.toPx()
        val inset = tokens.metrics.rule.toPx()
        drawRoundRect(
            color = tokens.colors.bg,
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2f, size.height - inset * 2f),
            cornerRadius = corner,
            style = Stroke(hair),
        )
        if (tone != SurfaceTone.ACTION) {
            drawRoundRect(
                color = ink,
                topLeft = Offset(inset / 2f, inset / 2f),
                size = Size(size.width - inset, size.height - inset),
                cornerRadius = corner,
                style = Stroke(inset),
            )
        }
    }
}

internal const val PRESS_TINT = 0.16f
internal const val PRESS_BORDER = 0.7f
internal const val DISABLED_ALPHA = 0.45f
internal const val PRESS_ACTION = 0.82f
internal const val DISABLED_ACTION = 0.5f
