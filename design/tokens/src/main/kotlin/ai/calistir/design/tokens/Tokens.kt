package ai.calistir.design.tokens

import ai.calistir.core.model.Theme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

private fun colors(
    bg: Long, surface: Long, text: Long, dim: Long, muted: Long,
    action: Long, alarm: Long, motion: Long, bracket: Long, bloom: Long, hud: Long,
    sunken: Long, raised: Long, overlay: Long,
) = TokenColors(
    bg = Color(bg), surface = Color(surface), text = Color(text), textDim = Color(dim),
    textMuted = Color(muted), action = Color(action), alarm = Color(alarm), motion = Color(motion),
    bracket = Color(bracket), scanline = Color(0xFF000000), bloom = Color(bloom), hud = Color(hud),
    sunken = Color(sunken), raised = Color(raised), overlay = Color(overlay),
)

object WireTokens : CalistirTokens {
    override val name = "WIRE"
    override val colors = colors(
        0xFF07090A, 0xFF101516, 0xFFEDF1F2, 0xFF9AA5A8, 0xFF6C7884,
        0xFFFFB020, 0xFFFF3B30, 0xFF00E5FF, 0xFF2A3235, 0xFF00E5FF, 0xFFEDF1F2,
        0xFF0B0E12, 0xFF1A212A, 0xFF0A0C10,
    )
    override val metrics = TokenMetricsDefaults.Default
    override val fontDisplay = FontFamily.Monospace
    override val fontBody = FontFamily.SansSerif
}

object AtlasTokens : CalistirTokens {
    override val name = "ATLAS"
    override val colors = colors(
        0xFF0C0E0F, 0xFF16191B, 0xFFF2F3F3, 0xFFA3A9AC, 0xFF757C80,
        0xFFE8A33D, 0xFFE5484D, 0xFF4CC9F0, 0xFF2B3033, 0xFF4CC9F0, 0xFFF2F3F3,
        0xFF101314, 0xFF1C2023, 0xFF0A0C0D,
    )
    override val metrics = TokenMetricsDefaults.Default
    override val fontDisplay = FontFamily.Monospace
    override val fontBody = FontFamily.SansSerif
}

object HighContrastTokens : CalistirTokens {
    override val name = "HIGH_CONTRAST"
    override val colors = colors(
        0xFF000000, 0xFF0A0A0A, 0xFFFFFFFF, 0xFFC8C8C8, 0xFF9C9C9C,
        0xFFFFC400, 0xFFFF5252, 0xFF00FFFF, 0xFFFFFFFF, 0xFF00FFFF, 0xFFFFFFFF,
        0xFF000000, 0xFF141414, 0xFF000000,
    )
    override val metrics = TokenMetricsDefaults.Default
    override val fontDisplay = FontFamily.Monospace
    override val fontBody = FontFamily.SansSerif
}

object DimTokens : CalistirTokens {
    override val name = "DIM"
    override val colors = colors(
        0xFF101112, 0xFF17191A, 0xFFD5D8D9, 0xFF939899, 0xFF6F7476,
        0xFFDFA04A, 0xFFDC5A55, 0xFF59C7D6, 0xFF2A2E30, 0xFF59C7D6, 0xFFD5D8D9,
        0xFF0D0E0F, 0xFF1D2022, 0xFF0B0C0D,
    )
    override val metrics = TokenMetricsDefaults.Default
    override val fontDisplay = FontFamily.Monospace
    override val fontBody = FontFamily.SansSerif
}

object MiamiTokens : CalistirTokens {
    override val name = "MIAMI"
    override val colors = colors(
        0xFF0B0F1A, 0xFF141C2B, 0xFFF6F1FF, 0xFFA9A6BD, 0xFF7E7A93,
        0xFFFF9E4F, 0xFFFF4060, 0xFF3BF0B0, 0xFF2A3350, 0xFF3BF0B0, 0xFFF6F1FF,
        0xFF0E131F, 0xFF1B2537, 0xFF090C14,
    )
    override val metrics = TokenMetricsDefaults.Default
    override val fontDisplay = FontFamily.Monospace
    override val fontBody = FontFamily.SansSerif
}

object MonoTokens : CalistirTokens {
    override val name = "MONO"
    override val colors = colors(
        0xFF0B0B0B, 0xFF141414, 0xFFE8E8E8, 0xFFA6A6A6, 0xFF7A7A7A,
        0xFFE0E0E0, 0xFFFF6B6B, 0xFFB8B8B8, 0xFF2E2E2E, 0xFFB8B8B8, 0xFFE8E8E8,
        0xFF0D0D0D, 0xFF1A1A1A, 0xFF080808,
    )
    override val metrics = TokenMetricsDefaults.Default
    override val fontDisplay = FontFamily.Monospace
    override val fontBody = FontFamily.SansSerif
}

/** Theme-to-token resolution. The only switch in the design system. */
fun tokensFor(theme: Theme): CalistirTokens = when (theme) {
    Theme.Wire -> WireTokens
    Theme.Atlas -> AtlasTokens
    Theme.HighContrast -> HighContrastTokens
    Theme.Dim -> DimTokens
    Theme.Miami -> MiamiTokens
    Theme.Mono -> MonoTokens
}
