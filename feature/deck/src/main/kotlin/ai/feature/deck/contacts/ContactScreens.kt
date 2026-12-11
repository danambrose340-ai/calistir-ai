package ai.feature.deck.contacts

import ai.feature.deck.deck.BaseScreen
import ai.calistir.design.components.ActionBar
import ai.calistir.design.components.Badge
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.FieldText
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.ListRow
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.SegmentedControl
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.controlFrame
import ai.calistir.design.components.cornerBrackets
import ai.calistir.design.themes.LocalCalistirTokens
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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

/** The roll: filter by tier, search by name or masked number. */
@Composable
fun ContactsScreen(
    onBack: () -> Unit = {},
    onContact: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(0) }
    val shown = CONTACTS.filter { contact ->
        val tierMatch = filter == 0 || contact.tier == FILTER_TIERS[filter]
        val nameMatch = query.isBlank() ||
            contact.name.contains(query, ignoreCase = true) ||
            contact.summary.contains(query, ignoreCase = true)
        tierMatch && nameMatch
    }
    BaseScreen(
        title = "CONTACTS",
        status = "24",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                "NEW CONTACT",
                modifier = Modifier.semantics { contentDescription = "new contact" },
            )
        },
    ) {
        ContactsBody {
            item {
                FieldText(
                    value = query,
                    placeholder = "SEARCH NAME / NUMBER",
                    modifier = Modifier.semantics { contentDescription = "search contacts" },
                    onValueChange = { query = it },
                )
            }
            item {
                SegmentedControl(
                    options = FILTER_LABELS,
                    selectedIndex = filter,
                    modifier = Modifier.semantics { contentDescription = "filter by tier" },
                    onSelect = { filter = it },
                )
            }
            if (shown.isEmpty()) {
                item {
                    Panel(Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                            MicroLabel("NO MATCH")
                            BodyText("No contact matches that name or number.")
                        }
                    }
                }
            }
            items(shown, key = { it.name }) { contact ->
                ListRow(
                    title = contact.name,
                    subtitle = contact.summary,
                    modifier = Modifier.semantics {
                        contentDescription =
                            "${contact.name}, ${contact.summary}, tier ${contact.tier}" +
                                if (contact.unread > 0) ", ${contact.unread} unread" else ""
                    },
                    onClick = onContact,
                    trailing = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                        ) {
                            if (contact.unread > 0) {
                                Badge(contact.unread, "unread")
                            }
                            SeverityTag(
                                severity = if (contact.tier == "A") Severity.INFO else Severity.WARN,
                                label = contact.tier,
                            )
                        }
                    },
                )
            }
        }
    }
}

/** One contact: trust, aliases, the last thread and the notes that matter. */
@Composable
fun ContactDetailScreen(
    onBack: () -> Unit = {},
    onThread: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "CONTACT",
        onBack = onBack,
        action = {
            ActionBar {
                GhostAction(
                    "TIER",
                    modifier = Modifier.semantics { contentDescription = "edit tier" },
                )
                PrimaryAction(
                    "THREAD",
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "open thread" },
                    onClick = onThread,
                )
            }
        },
    ) {
        ContactsBody {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MicroLabel("CONTACT")
                            SeverityTag(Severity.INFO, "A LIST")
                        }
                        DisplayValue("AYŞE", "BLIND INDEX / 9F:2C:••:8B")
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Stat("SALES", "14")
                        Stat("LAST", "2 D")
                        Stat("TIER", "A")
                    }
                }
            }
            item { SectionRule("ALIASES") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                    ALIASES.forEach { alias ->
                        Chip(
                            label = alias,
                            selected = false,
                            modifier = Modifier.semantics {
                                contentDescription = "alias $alias"
                            },
                            onClick = {},
                        )
                    }
                }
            }
            item { SectionRule("RECENT THREAD") }
            item {
                ListRow(
                    title = "AYŞE",
                    subtitle = "2 pow / at the pin",
                    modifier = Modifier.semantics {
                        contentDescription = "recent thread, Ayşe, two pow at the pin"
                    },
                    onClick = onThread,
                    trailing = { NumeralText("21:14", color = tokens.colors.action) },
                )
            }
            item { SectionRule("NOTES") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                        MicroLabel("PIN BEHAVIOUR")
                        BodyText("Pays exact. Pin moves after 22:00; wait for the callout.")
                    }
                }
            }
        }
    }
}

/** Trust is a boundary, not a label: each tier rewrites the reply envelope. */
@Composable
fun TierEditScreen(
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    var selected by remember { mutableStateOf(0) }
    BaseScreen(
        title = "TIER",
        status = "A LIST",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                "SAVE TIER",
                modifier = Modifier.semantics { contentDescription = "save tier" },
                onClick = onSave,
            )
        },
    ) {
        ContactsBody {
            item { SectionRule("REPLY BOUNDARY") }
            itemsIndexed(TIERS) { index, tier ->
                TierCard(
                    tier = tier,
                    selected = index == selected,
                    onSelect = { selected = index },
                )
            }
            item { SectionRule("BOUNDARY") }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                        MicroLabel("BOUNDARY MOVES ARE LOGGED")
                        BodyText("Tier changes rewrite the reply envelope and the detour cap.")
                    }
                }
            }
        }
    }
}

@Composable
private fun TierCard(
    tier: Tier,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val tokens = LocalCalistirTokens.current
    Panel(
        state = if (selected) ControlState.Focus else ControlState.Idle,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (selected) Modifier.cornerBrackets(tokens.colors.action) else Modifier)
            .semantics {
                contentDescription =
                    "${tier.label}, ${tier.detail}" + if (selected) ", selected" else ""
            }
            .controlFrame(tokens, ControlState.Idle, onSelect),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                BodyText(tier.label)
                SeverityTag(tier.severity, tier.label)
            }
            MicroLabel(tier.detail, state = ControlState.Disabled)
        }
    }
}

@Composable
private fun RowScope.Stat(label: String, value: String) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
    ) {
        MicroLabel(label)
        NumeralText(value)
    }
}

@Composable
private fun ContactsBody(content: LazyListScope.() -> Unit) {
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
private data class DeckContact(
    val name: String,
    val summary: String,
    val tier: String,
    val unread: Int = 0,
)

@Immutable
private data class Tier(val label: String, val severity: Severity, val detail: String)

private val TIERS = listOf(
    Tier("A LIST", Severity.INFO, "auto-send replies / 15 min detour"),
    Tier("B LIST", Severity.WARN, "draft replies / 10 min"),
    Tier("UNKNOWN", Severity.ALARM, "hold replies / 5 min"),
)

private val CONTACTS = listOf(
    DeckContact("AYŞE", "2 TENTHS / KADIKÖY", "A", unread = 2),
    DeckContact("MERT", "1 TAB / MODA", "A"),
    DeckContact("SELİN", "3 TENTHS / KADIKÖY", "A"),
    DeckContact("BURAK", "1 POINT / HASANPAŞA", "B"),
    DeckContact("DENİZ", "1 HALF / MODA", "B", unread = 1),
    DeckContact("ECE", "2 TABS / KADIKÖY", "B"),
    DeckContact("KEREM", "1 GRAM-BAG / MODA", "A", unread = 4),
    DeckContact("UMUT", "2 TENTHS / HASANPAŞA", "B"),
)

private val FILTER_LABELS = listOf("ALL", "A", "B")
private val FILTER_TIERS = listOf("", "A", "B")
private val ALIASES = listOf("FETTY", "POW", "TEN")
private const val COLUMN_UNITS = 9f
