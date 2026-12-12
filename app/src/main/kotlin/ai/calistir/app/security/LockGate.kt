package ai.calistir.app.security

import ai.calistir.feature.lock.state.LockEffect
import ai.calistir.feature.lock.state.LockMachine
import ai.calistir.feature.lock.state.UnlockEvent
import ai.calistir.feature.lock.state.UnlockState
import ai.calistir.feature.lock.ui.PinPadOverlay
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.dp
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay

/**
 * The lock interstitial over the whole app. Phase 4 keeps credentials in
 * memory; phase 5 moves them behind the vault. The app underneath is composed
 * but covered, so returning is instant without ever showing plaintext.
 */
@Composable
fun LockGate(content: @Composable () -> Unit) {
    val ready = SecurityCore.ready.value
    if (!ready) {
        content()
        Securing()
        return
    }
    val machine = remember { SecurityCore.machine() }
    var state by remember { mutableStateOf<UnlockState>(UnlockState.Locked) }
    var entry by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    fun dispatch(event: UnlockEvent) {
        machine.dispatch(event).forEach { effect ->
            when (effect) {
                LockEffect.OpenRealVolume -> { entry = ""; message = null }
                LockEffect.OpenDecoyVolume -> { entry = ""; message = "DECOY" }
                LockEffect.BurnEverything -> { entry = ""; message = "BURNED" }
                else -> Unit
            }
        }
        state = machine.state
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { dispatch(UnlockEvent.ScreenOff) }

    LaunchedEffect(state) {
        val backoff = state as? UnlockState.Backoff ?: return@LaunchedEffect
        val wait = backoff.untilMillis - System.currentTimeMillis()
        if (wait > 0) delay(wait)
        dispatch(UnlockEvent.BackoffElapsed(System.currentTimeMillis()))
        message = "WAIT OVER"
    }

    content()
    if (!state.isUnlocked) {
        PinPadOverlay(
            state = state,
            entry = entry,
            message = message,
            onDigit = { digit ->
                if (state !is UnlockState.Backoff && entry.length < MAX_PIN) entry += digit
            },
            onBackspace = { entry = entry.dropLast(1) },
            onSubmit = {
                if (entry.isNotEmpty()) dispatch(UnlockEvent.PinEntered(entry, System.currentTimeMillis()))
                entry = ""
            },
            onBurn = { dispatch(UnlockEvent.AcceptBurn) },
        )
    }
}

private const val MAX_PIN = 12


@Composable
private fun Securing() {
    val tokens = LocalCalistirTokens.current
    Column(
        Modifier.fillMaxSize().background(tokens.colors.bg).padding(tokens.metrics.gutter),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
    ) {
        NumeralText("CALISTIR", display = true)
        MicroLabel("SECURING VAULT")
    }
}
