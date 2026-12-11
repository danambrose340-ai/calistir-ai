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
fun TypeSpecimenWire() = TypeSpecimenPreview(Theme.Wire)

@Preview(name = "type-specimen-atlas", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenAtlas() = TypeSpecimenPreview(Theme.Atlas)

@Preview(name = "type-specimen-contrast", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenHighContrast() = TypeSpecimenPreview(Theme.HighContrast)

@Preview(name = "type-specimen-dim", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenDim() = TypeSpecimenPreview(Theme.Dim)

@Preview(name = "type-specimen-miami", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenMiami() = TypeSpecimenPreview(Theme.Miami)

@Preview(name = "type-specimen-mono", widthDp = W, heightDp = H)
@Composable
fun TypeSpecimenMono() = TypeSpecimenPreview(Theme.Mono)

@Composable
private fun TypeSpecimenPreview(theme: Theme) {
    PreviewFrame(theme) {
        val tokens = LocalCalistirTokens.current
        Column(
            modifier = Modifier.fillMaxWidth().padding(tokens.metrics.gutter),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.grid.dp),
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
                    lineHeight = (tokens.metrics.type.body * 1.5f).sp,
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
                    lineHeight = (tokens.metrics.type.meta * 1.5f).sp,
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
                    letterSpacing = 0.14f.em(),
                ),
                color = tokens.colors.textMuted,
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
        }
    }
}


