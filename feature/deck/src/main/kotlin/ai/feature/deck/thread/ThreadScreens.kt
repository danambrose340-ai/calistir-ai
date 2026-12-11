package ai.feature.deck.thread

import ai.feature.deck.deck.BaseScreen
import ai.calistir.design.components.ActionBar
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.MetaText
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.controlFrame
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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

/** The thread: what was said, who said it, and the envelope it arrived under. */
@Composable
fun ThreadViewScreen(
    onBack: () -> Unit = {},
    onCompose: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "THREAD",
        status = "A LIST",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                "REPLY",
                modifier = Modifier.semantics { contentDescription = "reply to Ayşe" },
                onClick = onCompose,
            )
        },
    ) {
        ThreadBody {
            item { ContactHeader() }
            items(MESSAGES) { message -> Bubble(message) }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    ) {
                        SeverityTag(Severity.INFO, "MODE")
                        MicroLabel("EN_ROUTE / CORRIDOR + WINDOW ONLY")
                    }
                }
            }
        }
    }
}

/** The composer: one draft, one cryptic level, one explicit envelope. */
@Composable
fun ReplyComposerScreen(
    onBack: () -> Unit = {},
    onSend: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    var codebook by remember { mutableStateOf(CODEBOOKS[0].label) }
    BaseScreen(
        title = "REPLY",
        status = "DRAFT",
        statusSeverity = Severity.WARN,
        onBack = onBack,
        action = {
            ActionBar {
                GhostAction(
                    "REGEN",
                    modifier = Modifier.semantics { contentDescription = "regenerate draft" },
                )
                PrimaryAction(
                    "SEND",
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "send reply" },
                    onClick = onSend,
                )
            }
        },
    ) {
        ThreadBody {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                    ) {
                        MicroLabel("DRAFT / AYŞE")
                        BodyText("at the pin in 6, 2 pow held til :45")
                    }
                }
            }
            item { SectionRule("CODEBOOK") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                ) {
                    CODEBOOKS.forEach { entry ->
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                        ) {
                            Chip(
                                label = entry.label,
                                selected = codebook == entry.label,
                                modifier = Modifier.semantics {
                                    contentDescription = "${entry.label.lowercase()} codebook"
                                },
                                onClick = { codebook = entry.label },
                            )
                            MicroLabel(entry.hint, state = ControlState.Disabled)
                        }
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                    ) {
                        MicroLabel("ENVELOPE / PARANOID")
                        BodyText("PARANOID emits no quantity or time.")
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactHeader() {
    val tokens = LocalCalistirTokens.current
    Panel(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                BodyText("AYŞE")
                MetaText("A list / replies auto-send")
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
            ) {
                MicroLabel("LAST SEEN")
                NumeralText("2 MIN")
            }
        }
    }
}

@Composable
private fun Bubble(message: Message) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.inbound) Arrangement.Start else Arrangement.End,
    ) {
        Panel(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * BUBBLE_UNITS)
                .semantics {
                    contentDescription =
                        "${if (message.inbound) "from Ayşe" else "to Ayşe"}: ${message.text}, ${message.time}"
                }
                .controlFrame(tokens, ControlState.Idle),
            state = if (message.inbound) ControlState.Idle else ControlState.Focus,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                BodyText(message.text)
                Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                    MicroLabel(if (message.inbound) "IN" else "OUT")
                    NumeralText(message.time, color = tokens.colors.textDim)
                }
            }
        }
    }
}

@Composable
private fun ThreadBody(content: LazyListScope.() -> Unit) {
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
private data class Message(val text: String, val time: String, val inbound: Boolean)

@Immutable
private data class CodebookEntry(val label: String, val hint: String)

private val CODEBOOKS = listOf(
    CodebookEntry("CLEAR", "FULL WORDS"),
    CodebookEntry("STREET", "NAMES, NO NUMBERS"),
    CodebookEntry("PARANOID", "NO QTY, NO TIME"),
)

private val MESSAGES = listOf(
    Message("you around", "21:04", inbound = true),
    Message("need 2 pow", "21:05", inbound = false),
    Message("120", "21:07", inbound = true),
    Message("be there 10", "21:11", inbound = false),
    Message("at the pin", "21:14", inbound = true),
)

private const val COLUMN_UNITS = 9f
private const val BUBBLE_UNITS = 6f
