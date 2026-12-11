package ai.calistir.design.components

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val W = 320
private const val H = 640

@Preview(name = "type-specimen-wire", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenWire() = TypeSpecimenSheet(Theme.Wire)

@Preview(name = "type-specimen-atlas", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenAtlas() = TypeSpecimenSheet(Theme.Atlas)

@Preview(name = "type-specimen-contrast", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenHighContrast() = TypeSpecimenSheet(Theme.HighContrast)

@Preview(name = "type-specimen-dim", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenDim() = TypeSpecimenSheet(Theme.Dim)

@Preview(name = "type-specimen-miami", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenMiami() = TypeSpecimenSheet(Theme.Miami)

@Preview(name = "type-specimen-mono", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenMono() = TypeSpecimenSheet(Theme.Mono)

@Composable
fun TypeSpecimenSheet(theme: Theme) {
    PreviewFrame(theme) {
        val tokens = LocalCalistirTokens.current
        Column(
            modifier = Modifier.fillMaxWidth().padding(tokens.metrics.gutter),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            // Display 40
            Text(
                text = "DISPLAY 40",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.display.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.02f.em(),
                ),
                color = tokens.colors.text,
            )
            // Display 40 SemiBold
            Text(
                text = "DISPLAY 40 SEMIBOLD",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.display.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = tokens.metrics.trackingDisplay.em(),
                ),
                color = tokens.colors.action,
            )
            // Key 22
            Text(
                text = "KEY 22",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.key.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.02f.em(),
                ),
                color = tokens.colors.textDim,
            )
            // Body 16
            Text(
                text = "Body 16 — The quick brown fox jumps over the lazy dog.",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontBody,
                    fontSize = tokens.metrics.type.body.sp,
                    lineHeight = (tokens.metrics.type.body * tokens.metrics.leadingBody).sp,
                ),
                color = tokens.colors.text,
            )
            // Body 16 SemiBold
            Text(
                text = "Body 16 SemiBold — The quick brown fox jumps over the lazy dog.",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontBody,
                    fontSize = tokens.metrics.type.body.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = (tokens.metrics.type.body * tokens.metrics.leadingBody).sp,
                ),
                color = tokens.colors.text,
            )
            // Meta 14
            Text(
                text = "Meta 14 — Secondary metadata line for supporting info.",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontBody,
                    fontSize = tokens.metrics.type.meta.sp,
                    lineHeight = (tokens.metrics.type.meta * tokens.metrics.leadingTight).sp,
                ),
                color = tokens.colors.textDim,
            )
            // Meta 14 SemiBold
            Text(
                text = "Meta 14 SemiBold — Secondary metadata line for supporting info.",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontBody,
                    fontSize = tokens.metrics.type.meta.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = (tokens.metrics.type.meta * tokens.metrics.leadingTight).sp,
                ),
                color = tokens.colors.textDim,
            )
            // Micro 11
            Text(
                text = "MICRO 11 — UPPERCASE LABEL WITH WIDE TRACKING",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.micro.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = tokens.metrics.trackingMicro.em(),
                ),
                color = tokens.colors.textMuted,
            )
            // Micro 11 SemiBold + tracking ladder
            Text(
                text = "MICRO 11 SEMIBOLD — TRACKING LADDER",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.micro.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = tokens.metrics.trackingMicro.em(),
                ),
                color = tokens.colors.action,
            )
            // Tabular figures row in display family
            Text(
                text = "0123456789",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.display.sp,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum",
                    letterSpacing = 0.02f.em(),
                ),
                color = tokens.colors.action,
            )
            // Tabular figures SemiBold + trackingDisplay
            Text(
                text = "0123456789",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = tokens.fontDisplay,
                    fontSize = tokens.metrics.type.display.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                    letterSpacing = tokens.metrics.trackingDisplay.em(),
                ),
                color = tokens.colors.motion,
            )
        }
    }
}


