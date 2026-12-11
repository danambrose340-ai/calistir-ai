package ai.feature.deck.status

import ai.feature.deck.deck.BaseScreen
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.Panel
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/** The banner family, every severity, dismissible one by one. */
@Composable
fun StatusBannerScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var dismissed by remember { mutableStateOf(emptySet<String>()) }
    BaseScreen(
        title = "STATUS",
        status = "6",
        statusSeverity = Severity.INFO,
        onBack = onBack,
    ) {
        StatusBody {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    ) {
                        SeverityTag(Severity.WARN, "WARN")
                        MicroLabel("RELAY QUEUED")
                    }
                }
            }
            item { SectionRule("BANNER VARIANTS") }
            items(BANNERS, key = { it.text }) { banner ->
                BannerRow(
                    banner = banner,
                    dimmed = banner.text in dismissed,
                    onDismiss = {
                        dismissed = if (banner.text in dismissed) {
                            dismissed - banner.text
                        } else {
                            dismissed + banner.text
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun BannerRow(
    banner: Banner,
    dimmed: Boolean,
    onDismiss: () -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    val state = if (dimmed) ControlState.Disabled else ControlState.Idle
    Panel(Modifier.fillMaxWidth(), state = state) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
        ) {
            SeverityTag(banner.severity, banner.severity.name, state = state)
            MicroLabel(banner.text, Modifier.weight(1f), state = state)
            GhostAction(
                "DISMISS",
                modifier = Modifier.semantics {
                    contentDescription = "dismiss ${banner.text}"
                },
                onClick = onDismiss,
            )
        }
    }
}

@Composable
private fun StatusBody(content: LazyListScope.() -> Unit) {
    val tokens = LocalCalistirTokens.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = tokens.metrics.space48 * COLUMN_UNITS),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            content = content,
        )
    }
}

@Immutable
private data class Banner(val severity: Severity, val text: String)

private val BANNERS = listOf(
    Banner(Severity.WARN, "offline / local only"),
    Banner(Severity.INFO, "adapter / SMS fallback"),
    Banner(Severity.ALARM, "slot conflict / 22:10"),
    Banner(Severity.WARN, "battery saver / 18%"),
    Banner(Severity.INFO, "map sketch mode / no tiles"),
    Banner(Severity.ALARM, "burn armed / 10 s"),
)

private const val COLUMN_UNITS = 9f
