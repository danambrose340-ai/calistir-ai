package ai.calistir.feature.lock.ui

import ai.calistir.design.components.BodyText
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.KeySpec
import ai.calistir.design.components.KeypadGrid
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.dp
import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.feature.lock.security.PinPadSemantics
import ai.calistir.feature.lock.state.UnlockState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * The redacted interstitial. Shown over the app whenever the session is not
 * unlocked; it never reveals what is behind it.
 */
@Composable
fun PinPadOverlay(
    state: UnlockState,
    entry: String,
    message: String?,
    modifier: Modifier = Modifier,
    onSubmit: () -> Unit = {},
    onDigit: (Int) -> Unit = {},
    onBackspace: () -> Unit = {},
    onBurn: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    val backoff = state as? UnlockState.Backoff
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.colors.bg)
            .padding(tokens.metrics.gutter)
            .semantics { contentDescription = "locked" },
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        MicroLabel(if (state is UnlockState.StepUp) "STEP UP" else "CALISTIR AI")
        NumeralText(entry.padEnd(4, '·'), display = true)
        if (backoff != null) {
            MetaText("LOCKED ${backoff.attempt} ATTEMPTS")
        } else {
            MetaText("PIN")
        }
        message?.let { BodyText(it) }
        KeypadGrid(
            rows = DIGITS,
            modifier = Modifier.weight(1f),
            onKey = { key ->
                when (key.label) {
                    "DEL" -> onBackspace()
                    else -> onDigit(key.label.toInt())
                }
            },
        )
        PrimaryAction("UNLOCK", state = if (backoff != null) ControlState.Disabled else ControlState.Idle, onClick = onSubmit)
        if (state is UnlockState.Burn) {
            Panel { BodyText("Too many attempts. Burn the vault?") }
            PrimaryAction("BURN NOW", onClick = onBurn)
        }
    }
}

private val DIGITS: List<List<KeySpec>> = listOf(
    listOf(KeySpec("1"), KeySpec("2"), KeySpec("3")),
    listOf(KeySpec("4"), KeySpec("5"), KeySpec("6")),
    listOf(KeySpec("7"), KeySpec("8"), KeySpec("9")),
    listOf(KeySpec("DEL", hint = PinPadSemantics.BACKSPACE), KeySpec("0"), KeySpec("", hint = null)),
)
