package ai.calistir.design.tokens

/**
 * The colour and metric surface every theme exposes. Values only: no logic,
 * no Material types, no composition.
 */
interface CalistirTokens {
    val name: String
    val colors: TokenColors
    val metrics: TokenMetrics
    val fontDisplay: androidx.compose.ui.text.font.FontFamily
    val fontBody: androidx.compose.ui.text.font.FontFamily
}

/** Colour slots, one field per semantic role. */
@Suppress("LongParameterList")
data class TokenColors(
    val bg: androidx.compose.ui.graphics.Color,
    val surface: androidx.compose.ui.graphics.Color,
    val text: androidx.compose.ui.graphics.Color,
    val textDim: androidx.compose.ui.graphics.Color,
    val textMuted: androidx.compose.ui.graphics.Color,
    val action: androidx.compose.ui.graphics.Color,
    val alarm: androidx.compose.ui.graphics.Color,
    val motion: androidx.compose.ui.graphics.Color,
    val bracket: androidx.compose.ui.graphics.Color,
    val scanline: androidx.compose.ui.graphics.Color,
    val bloom: androidx.compose.ui.graphics.Color,
    val hud: androidx.compose.ui.graphics.Color,
    val sunken: androidx.compose.ui.graphics.Color,
    val raised: androidx.compose.ui.graphics.Color,
    val overlay: androidx.compose.ui.graphics.Color,
)

/** One hard-shadow offset in dp. */
data class ShadowOffset(val x: androidx.compose.ui.unit.Dp, val y: androidx.compose.ui.unit.Dp)

/** Mechanical motion, in milliseconds. */
@Suppress("LongParameterList")
data class MotionMetrics(
    val press: Int,
    val state: Int,
    val transition: Int,
    val tick: Int,
    val boot: Int,
    val unlockHold: Long,
)

/** Type scale, sp only. Body is the dynamic-type floor. */
@Suppress("LongParameterList")
data class TypeMetrics(
    val display: Int,
    val body: Int,
    val meta: Int,
    val micro: Int,
    val key: Int,
)

/** Every layout constant the system exposes. 8 dp grid, 2 px radius. */
@Suppress("LongParameterList")
data class TokenMetrics(
    val grid: Int,
    val radius: androidx.compose.ui.unit.Dp,
    val touchMin: androidx.compose.ui.unit.Dp,
    val gutter: androidx.compose.ui.unit.Dp,
    val type: TypeMetrics,
    val shadowNear: ShadowOffset,
    val shadowFar: ShadowOffset,
    val motion: MotionMetrics,
    val scanlineAlpha: Float,
    val scanlineStep: androidx.compose.ui.unit.Dp,
    val bracketLen: androidx.compose.ui.unit.Dp,
    val bracketWidth: androidx.compose.ui.unit.Dp,
    val bloomCap: Float,
    val space4: androidx.compose.ui.unit.Dp,
    val space8: androidx.compose.ui.unit.Dp,
    val space12: androidx.compose.ui.unit.Dp,
    val space24: androidx.compose.ui.unit.Dp,
    val space32: androidx.compose.ui.unit.Dp,
    val space48: androidx.compose.ui.unit.Dp,
    val hairline: androidx.compose.ui.unit.Dp,
    val rule: androidx.compose.ui.unit.Dp,
    val heavy: androidx.compose.ui.unit.Dp,
    val trackingDisplay: Float,
    val trackingBody: Float,
    val trackingLabel: Float,
    val trackingMicro: Float,
    val leadingTight: Float,
    val leadingBody: Float,
)

/** The single metric set. Themes differ in colour and flags, not geometry. */
object TokenMetricsDefaults {
    val Default = TokenMetrics(
        grid = 8,
        radius = androidx.compose.ui.unit.Dp(2f),
        touchMin = androidx.compose.ui.unit.Dp(48f),
        gutter = androidx.compose.ui.unit.Dp(16f),
        type = TypeMetrics(display = 40, body = 16, meta = 14, micro = 11, key = 22),
        shadowNear = ShadowOffset(androidx.compose.ui.unit.Dp(2f), androidx.compose.ui.unit.Dp(2f)),
        shadowFar = ShadowOffset(androidx.compose.ui.unit.Dp(4f), androidx.compose.ui.unit.Dp(4f)),
        motion = MotionMetrics(press = 120, state = 160, transition = 180, tick = 1000, boot = 400, unlockHold = 1200L),
        scanlineAlpha = 0.07f,
        scanlineStep = androidx.compose.ui.unit.Dp(3f),
        bracketLen = androidx.compose.ui.unit.Dp(12f),
        bracketWidth = androidx.compose.ui.unit.Dp(2f),
        bloomCap = 0.12f,
        space4 = androidx.compose.ui.unit.Dp(4f),
        space8 = androidx.compose.ui.unit.Dp(8f),
        space12 = androidx.compose.ui.unit.Dp(12f),
        space24 = androidx.compose.ui.unit.Dp(24f),
        space32 = androidx.compose.ui.unit.Dp(32f),
        space48 = androidx.compose.ui.unit.Dp(48f),
        hairline = androidx.compose.ui.unit.Dp(1f),
        rule = androidx.compose.ui.unit.Dp(2f),
        heavy = androidx.compose.ui.unit.Dp(3f),
        trackingDisplay = -0.015f,
        trackingBody = 0f,
        trackingLabel = 0.10f,
        trackingMicro = 0.06f,
        leadingTight = 1.15f,
        leadingBody = 1.5f,
    )
}
