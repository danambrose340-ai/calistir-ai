package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import ai.design.components.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/** Global offline strip: local data only until the relay returns. */
@Composable
fun OfflineBanner(
    modifier: Modifier = Modifier,
    state: ControlState = ControlState.Idle,
    detail: String = stringResource(R.string.offline_banner_detail),
    retry: (() -> Unit)? = null,
) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.colors.sunken)
            .drawBehind {
                val hair = tokens.metrics.hairline.toPx()
                val y = size.height - hair / 2f
                drawLine(
                    color = if (state.isEnabled()) tokens.colors.bracket else tokens.colors.textMuted,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = hair,
                )
            }
            .padding(horizontal = tokens.metrics.gutter, vertical = tokens.metrics.space8)
            .testTag(OFFLINE_BANNER_TAG)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SeverityTag(Severity.WARN, stringResource(R.string.offline_banner_label), state = state)
        Text(
            text = detail,
            modifier = Modifier.weight(1f),
            style = TextStyle(
                fontFamily = tokens.fontBody,
                fontSize = tokens.metrics.type.meta.sp,
                lineHeight = (tokens.metrics.type.meta * BODY_LINE).sp,
            ),
            color = if (state.isEnabled()) tokens.colors.textDim else tokens.colors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (retry != null) GhostAction(stringResource(R.string.action_retry), state = state, onClick = retry)
    }
}

internal const val OFFLINE_BANNER_TAG = "offline-banner"

@Preview(name = "offline-banner-wire", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineBannerWire() = OfflineBannerPreview(Theme.Wire)

@Preview(name = "offline-banner-atlas", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineBannerAtlas() = OfflineBannerPreview(Theme.Atlas)

@Preview(name = "offline-banner-contrast", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineBannerContrast() = OfflineBannerPreview(Theme.HighContrast)

@Preview(name = "offline-banner-dim", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineBannerDim() = OfflineBannerPreview(Theme.Dim)

@Preview(name = "offline-banner-miami", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineBannerMiami() = OfflineBannerPreview(Theme.Miami)

@Preview(name = "offline-banner-mono", widthDp = PREVIEW_W, heightDp = PREVIEW_H)
@Composable fun OfflineBannerMono() = OfflineBannerPreview(Theme.Mono)

@Composable
private fun OfflineBannerPreview(theme: Theme) {
    ComponentPreview(theme) { state -> OfflineBanner(state = state, retry = {}) }
}
