package ai.feature.lock.decoy

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

private data class Shot(val theme: Theme, val name: String)

private val SHOTS = listOf(
    Shot(Theme.Wire, "wire"),
    Shot(Theme.Atlas, "atlas"),
    Shot(Theme.HighContrast, "contrast"),
    Shot(Theme.Dim, "dim"),
    Shot(Theme.Miami, "miami"),
    Shot(Theme.Mono, "mono"),
)

@Preview(name = "decoy-wire", widthDp = 320, heightDp = 640)
@Composable
fun DecoyWire() = DecoyPreview(SHOTS[0])

@Preview(name = "decoy-atlas", widthDp = 320, heightDp = 640)
@Composable
fun DecoyAtlas() = DecoyPreview(SHOTS[1])

@Preview(name = "decoy-contrast", widthDp = 320, heightDp = 640)
@Composable
fun DecoyContrast() = DecoyPreview(SHOTS[2])

@Preview(name = "decoy-dim", widthDp = 320, heightDp = 640)
@Composable
fun DecoyDim() = DecoyPreview(SHOTS[3])

@Preview(name = "decoy-miami", widthDp = 320, heightDp = 640)
@Composable
fun DecoyMiami() = DecoyPreview(SHOTS[4])

@Preview(name = "decoy-mono", widthDp = 320, heightDp = 640)
@Composable
fun DecoyMono() = DecoyPreview(SHOTS[5])

@Composable
private fun DecoyPreview(shot: Shot) {
    CalistirTheme(theme = shot.theme) {
        DecoyScreen(state = DecoyState(entry = "42", history = SEED_HISTORY), modifier = Modifier.fillMaxSize())
    }
}
