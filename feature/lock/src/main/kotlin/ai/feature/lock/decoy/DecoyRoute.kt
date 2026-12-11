package ai.feature.lock.decoy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/** Stateful entry point. The shell wires navigation; this owns the ViewModel. */
@Composable
fun DecoyRoute(
    modifier: Modifier = Modifier,
    onUnlock: () -> Unit = {},
) {
    val viewModel: DecoyViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    DecoyScreen(
        state = state,
        modifier = modifier,
        onKey = viewModel::onKey,
        onUnlock = viewModel::onUnlock,
    )
    LaunchedEffect(viewModel) {
        viewModel.effectFlow.collect { effect ->
            if (effect is DecoyEffect.Unlock) onUnlock()
        }
    }
}
