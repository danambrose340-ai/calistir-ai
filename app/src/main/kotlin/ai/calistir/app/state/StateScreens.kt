package ai.calistir.app.state

import ai.calistir.app.scaffold.BaseScreen
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.EmptyState
import ai.calistir.design.components.ErrorState
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.LoadingState
import ai.calistir.design.components.OfflineState
import ai.calistir.design.components.PermissionState
import ai.calistir.design.components.PrimaryAction
import androidx.compose.runtime.Composable

/** The five inventory state routes are real screens, not stubs. */
@Composable
fun StateEmptyScreen(onBack: () -> Unit = {}) {
    BaseScreen(title = "EMPTY STATE", status = "EMPTY", onBack = onBack) {
        EmptyState("NO CARDS", "The deck is quiet. Nothing is promised.", action = { GhostAction("REFRESH") })
    }
}

@Composable
fun StateLoadingScreen(onBack: () -> Unit = {}) {
    BaseScreen(title = "LOADING STATE", status = "WORKING", onBack = onBack) {
        LoadingState()
    }
}

@Composable
fun StateErrorScreen(onBack: () -> Unit = {}) {
    BaseScreen(title = "ERROR STATE", status = "FAILED", statusSeverity = ai.calistir.design.components.Severity.ALARM, onBack = onBack) {
        ErrorState("DECRYPT FAILED", retry = {})
    }
}

@Composable
fun StateOfflineScreen(onBack: () -> Unit = {}) {
    BaseScreen(title = "OFFLINE STATE", status = "LOCAL", statusSeverity = ai.calistir.design.components.Severity.WARN, onBack = onBack) {
        OfflineState("Relay unreachable. Local data only.", retry = {})
    }
}

@Composable
fun StatePermissionDeniedScreen(onBack: () -> Unit = {}) {
    BaseScreen(title = "PERMISSION", status = "DENIED", statusSeverity = ai.calistir.design.components.Severity.WARN, onBack = onBack) {
        PermissionState("OVERLAY", "The pill needs this to float over navigation.", request = {})
    }
}

/** Shared action slot so the state screens keep the bottom-third anchor. */
@Composable
fun StateAction(label: String) {
    PrimaryAction(label, state = ControlState.Idle, onClick = {})
}
