package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalReduceMotion
import ai.calistir.design.themes.LocalThemeSpec
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/**
 * One scanline canvas over its content. Off under reduce-motion and on themes
 * whose spec says no scanlines.
 */
@Composable
fun ScanlineLayer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val spec = LocalThemeSpec.current
    val reduce = LocalReduceMotion.current
    val ink = if (spec.scanlines && !reduce) Modifier.scanlines() else Modifier
    Box(
        modifier = modifier
            .sizeIn(minWidth = ai.calistir.design.tokens.TokenMetricsDefaults.Default.touchMin)
            .then(ink),
        content = content,
    )
}

@Preview(name = "scan-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ScanlineWire() = ScanlinePreview(Theme.Wire)

@Preview(name = "scan-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ScanlineAtlas() = ScanlinePreview(Theme.Atlas)

@Preview(name = "scan-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ScanlineContrast() = ScanlinePreview(Theme.HighContrast)

@Preview(name = "scan-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ScanlineDim() = ScanlinePreview(Theme.Dim)

@Preview(name = "scan-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ScanlineMiami() = ScanlinePreview(Theme.Miami)

@Preview(name = "scan-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun ScanlineMono() = ScanlinePreview(Theme.Mono)

@Composable
private fun ScanlinePreview(theme: Theme) {
    ComponentPreview(theme) { state ->
        ScanlineLayer {
            Panel(state = state) { BodyText("GROUND") }
        }
    }
}
