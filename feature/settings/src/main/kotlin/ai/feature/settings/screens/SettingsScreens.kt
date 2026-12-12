package ai.feature.settings.screens

import ai.calistir.design.components.BodyText
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DangerAction
import ai.calistir.design.components.ListRow
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.NumeralText
import ai.calistir.design.components.Panel
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.SegmentedControl
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.SliderRow
import ai.calistir.design.components.ToggleRow
import ai.calistir.design.themes.LocalCalistirTokens
import ai.feature.settings.BaseScreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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

/** Stable open keys, mirrored by the route table. */
object SettingsKeys {
    const val TENANT = "tenant"
    const val LICENSE = "license"
    const val THEME = "theme"
    const val NOTIFICATIONS = "notifications"
    const val URGENCY = "urgency"
    const val REDACTION = "redaction"
    const val RETENTION = "retention"
    const val MAP = "map"
    const val DIAGNOSTICS = "diagnostics"
}

@Immutable
private data class SettingsRootState(val version: String = "0.1.0 / BUILD 16")

@Composable
fun SettingsRootScreen(onBack: () -> Unit = {}, onOpen: (String) -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    val state = remember { SettingsRootState() }
    BaseScreen(
        title = "SETTINGS",
        status = "CONFIG",
        statusSeverity = Severity.INFO,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item {
                Panel(Modifier.fillMaxWidth()) {
                    BodyText("Tenant, alerts, privacy, map and data. Every key here changes what the console promises.")
                }
            }
            item { SectionRule("ACCOUNT") }
            item {
                ListRow(
                    title = "TENANT PROFILE",
                    subtitle = "brand, currency, presets and caps",
                    modifier = Modifier.semantics { contentDescription = "Open tenant profile" },
                    onClick = { onOpen(SettingsKeys.TENANT) },
                )
            }
            item {
                ListRow(
                    title = "LICENSE",
                    subtitle = "plan, seats, install bound",
                    modifier = Modifier.semantics { contentDescription = "Open license account" },
                    onClick = { onOpen(SettingsKeys.LICENSE) },
                    trailing = { SeverityTag(Severity.INFO, "ACTIVE") },
                )
            }
            item {
                ListRow(
                    title = "THEME",
                    subtitle = "six locked token sets",
                    modifier = Modifier.semantics { contentDescription = "Open theme picker" },
                    onClick = { onOpen(SettingsKeys.THEME) },
                    trailing = { MicroLabel("WIRE") },
                )
            }
            item { SectionRule("ALERTS") }
            item {
                ListRow(
                    title = "NOTIFICATIONS",
                    subtitle = "rungs and quiet hours",
                    modifier = Modifier.semantics { contentDescription = "Open notification settings" },
                    onClick = { onOpen(SettingsKeys.NOTIFICATIONS) },
                )
            }
            item {
                ListRow(
                    title = "URGENCY",
                    subtitle = "escalation profile and full-screen intent",
                    modifier = Modifier.semantics { contentDescription = "Open urgency settings" },
                    onClick = { onOpen(SettingsKeys.URGENCY) },
                )
            }
            item { SectionRule("PRIVACY") }
            item {
                ListRow(
                    title = "REDACTION",
                    subtitle = "what leaves the vault",
                    modifier = Modifier.semantics { contentDescription = "Open redaction settings" },
                    onClick = { onOpen(SettingsKeys.REDACTION) },
                )
            }
            item {
                ListRow(
                    title = "RETENTION",
                    subtitle = "purge windows and surfaces",
                    modifier = Modifier.semantics { contentDescription = "Open retention settings" },
                    onClick = { onOpen(SettingsKeys.RETENTION) },
                )
            }
            item { SectionRule("MAP") }
            item {
                ListRow(
                    title = "MAP RENDERER",
                    subtitle = "WIRE live / ATLAS opt-in",
                    modifier = Modifier.semantics { contentDescription = "Open map settings" },
                    onClick = { onOpen(SettingsKeys.MAP) },
                    trailing = { MicroLabel("WIRE") },
                )
            }
            item { SectionRule("DATA") }
            item {
                ListRow(
                    title = "DIAGNOSTICS",
                    subtitle = "package and export",
                    modifier = Modifier.semantics { contentDescription = "Open diagnostics export" },
                    onClick = { onOpen(SettingsKeys.DIAGNOSTICS) },
                )
            }
            item {
                MicroLabel(
                    "VERSION ${state.version}",
                    Modifier.padding(top = tokens.metrics.space12),
                )
            }
        }
    }
}

@Immutable
private data class NotificationsState(
    val arrivalReminders: Boolean = true,
    val adapterAlerts: Boolean = true,
    val quietHours: Boolean = true,
    val quietFrom: Float = 0.7f,
)

@Composable
fun SettingsNotificationsScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var state by remember { mutableStateOf(NotificationsState()) }
    BaseScreen(
        title = "NOTIFICATIONS",
        status = "ALERTS",
        statusSeverity = Severity.INFO,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item { SectionRule("CHANNELS") }
            item {
                ToggleRow(
                    label = "ARRIVAL REMINDERS",
                    checked = state.arrivalReminders,
                    modifier = Modifier.semantics { contentDescription = "Arrival reminders" },
                    onCheckedChange = { state = state.copy(arrivalReminders = it) },
                )
            }
            item {
                ToggleRow(
                    label = "ADAPTER ALERTS",
                    checked = state.adapterAlerts,
                    modifier = Modifier.semantics { contentDescription = "Adapter alerts" },
                    onCheckedChange = { state = state.copy(adapterAlerts = it) },
                )
            }
            item {
                ToggleRow(
                    label = "QUIET HOURS",
                    checked = state.quietHours,
                    modifier = Modifier.semantics { contentDescription = "Quiet hours" },
                    onCheckedChange = { state = state.copy(quietHours = it) },
                )
            }
            item {
                SliderRow(
                    label = "QUIET FROM",
                    fraction = state.quietFrom,
                    modifier = Modifier.semantics { contentDescription = "Quiet hours start" },
                    valueText = "22:00",
                    onFraction = { state = state.copy(quietFrom = it) },
                )
            }
            item {
                NotePanel("ONE CHANNEL PER RUNG / DND BYPASS")
            }
            item { SectionRule("BEHAVIOUR") }
            item { NotePanel("QUIET HOURS DELAY ONSET, NEVER THE BURN. A STRONG ACK STILL STOPS THE LADDER.") }
        }
    }
}

@Immutable
private data class UrgencyState(val selected: Int = 1, val fullScreen: Boolean = true)

@Immutable
private data class UrgencyCopy(
    val label: String,
    val first: String,
    val repeat: String,
    val summary: String,
)

private val URGENCY_COPY = listOf(
    UrgencyCopy("CHILL", "180 S", "300 S", "Long runway. One quiet rung, then a second."),
    UrgencyCopy("STANDARD", "75 S", "150 S", "The default. Escalates while the customer is moving."),
    UrgencyCopy("PUSHY", "30 S", "90 S", "Fast ladder. Full-screen intent opens the overlay."),
)

@Composable
fun SettingsUrgencyScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var state by remember { mutableStateOf(UrgencyState()) }
    val status = URGENCY_COPY[state.selected].label
    BaseScreen(
        title = "URGENCY",
        status = status,
        statusSeverity = Severity.INFO,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item {
                SegmentedControl(
                    options = URGENCY_COPY.map { it.label },
                    selectedIndex = state.selected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Escalation profile" },
                    onSelect = { state = state.copy(selected = it) },
                )
            }
            URGENCY_COPY.forEachIndexed { index, copy ->
                item(key = copy.label) {
                    Panel(
                        modifier = Modifier.fillMaxWidth(),
                        state = if (index == state.selected) ControlState.Focus else ControlState.Idle,
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                MicroLabel(copy.label)
                                if (index == state.selected) {
                                    SeverityTag(Severity.INFO, "SET")
                                }
                            }
                            BodyText(copy.summary)
                            KeyValueLine("FIRST ESCALATION", copy.first)
                            KeyValueLine("REPEAT", copy.repeat)
                        }
                    }
                }
            }
            item {
                ToggleRow(
                    label = "FULL-SCREEN INTENT",
                    checked = state.fullScreen,
                    modifier = Modifier.semantics { contentDescription = "Full-screen intent" },
                    onCheckedChange = { state = state.copy(fullScreen = it) },
                )
            }
            item { NotePanel("UNCKED ESCALATES / ACK STOPS DEAD") }
        }
    }
}

@Immutable
private data class RedactionState(
    val overlay: Boolean = true,
    val notification: Boolean = true,
    val clipboard: Boolean = true,
    val stepUp: Boolean = false,
)

@Composable
fun SettingsRedactionScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var state by remember { mutableStateOf(RedactionState()) }
    BaseScreen(
        title = "REDACTION",
        status = "PRIVACY",
        statusSeverity = Severity.INFO,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item { SectionRule("SURFACES") }
            item {
                ToggleRow(
                    label = "OVERLAY TEXT",
                    checked = state.overlay,
                    modifier = Modifier.semantics { contentDescription = "Overlay text redaction" },
                    onCheckedChange = { state = state.copy(overlay = it) },
                )
            }
            item {
                ToggleRow(
                    label = "NOTIFICATION TEXT",
                    checked = state.notification,
                    modifier = Modifier.semantics { contentDescription = "Notification text redaction" },
                    onCheckedChange = { state = state.copy(notification = it) },
                )
            }
            item {
                ToggleRow(
                    label = "CLIPBOARD",
                    checked = state.clipboard,
                    modifier = Modifier.semantics { contentDescription = "Clipboard redaction" },
                    onCheckedChange = { state = state.copy(clipboard = it) },
                )
            }
            item { SectionRule("STEP-UP") }
            item {
                ToggleRow(
                    label = "STEP-UP FOR OVERLAY",
                    checked = state.stepUp,
                    modifier = Modifier.semantics { contentDescription = "Step-up for overlay" },
                    onCheckedChange = { state = state.copy(stepUp = it) },
                )
            }
            item { NotePanel("15 S GRACE KEEPS OVERLAY REDACTED") }
        }
    }
}

@Immutable
private data class RetentionState(val window: Int = 1)

@Immutable
private data class PurgeSurface(val name: String, val rule: String)

private val PURGE_SURFACES = listOf(
    PurgeSurface("OVERLAY SNAPSHOTS", "SHRED ON WINDOW"),
    PurgeSurface("NOTIFICATION TEXT", "SHRED ON WINDOW"),
    PurgeSurface("CLIPBOARD", "60 S AFTER COPY"),
    PurgeSurface("IMAGE CACHE", "KEYS FIRST"),
    PurgeSurface("PARSE CACHE", "IN-MEMORY ONLY"),
    PurgeSurface("LOG BUFFER", "REDACTED LINES"),
)

@Composable
fun SettingsRetentionScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var state by remember { mutableStateOf(RetentionState()) }
    val windows = listOf("24 H", "7 D", "30 D")
    BaseScreen(
        title = "RETENTION",
        status = windows[state.window],
        statusSeverity = Severity.INFO,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item {
                SegmentedControl(
                    options = windows,
                    selectedIndex = state.window,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Retention window" },
                    onSelect = { state = state.copy(window = it) },
                )
            }
            item { SectionRule("PURGE SURFACES") }
            items(PURGE_SURFACES.size) { index ->
                val surface = PURGE_SURFACES[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = tokens.metrics.space4),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                    ) {
                        BodyText(surface.name)
                        MicroLabel(surface.rule)
                    }
                    SeverityTag(Severity.INFO, "PASS")
                }
            }
            item {
                DangerAction(
                    label = "BURN NOW",
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Burn all retained surfaces now" },
                    onClick = {},
                )
            }
            item { NotePanel("SHRED KEYS FIRST / DELETE SECOND") }
        }
    }
}

@Immutable
private data class MapSettingsState(val renderer: Int = 0, val preCache: Boolean = true, val sketch: Boolean = true)

@Composable
fun SettingsMapScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var state by remember { mutableStateOf(MapSettingsState()) }
    BaseScreen(
        title = "MAP",
        status = listOf("WIRE", "ATLAS")[state.renderer],
        statusSeverity = Severity.INFO,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item { SectionRule("RENDERER") }
            item {
                SegmentedControl(
                    options = listOf("WIRE", "ATLAS"),
                    selectedIndex = state.renderer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Map renderer" },
                    onSelect = { state = state.copy(renderer = it) },
                )
            }
            item { SectionRule("OFFLINE TILES") }
            item {
                ListRow(
                    title = "İSTANBUL",
                    subtitle = "148 MB / WI-FI",
                    modifier = Modifier.semantics { contentDescription = "Download İstanbul tiles" },
                    onClick = {},
                    trailing = { SeverityTag(Severity.INFO, "READY") },
                )
            }
            item { SectionRule("CACHE") }
            item {
                ToggleRow(
                    label = "PRE-CACHE ON GO",
                    checked = state.preCache,
                    modifier = Modifier.semantics { contentDescription = "Pre-cache tiles on GO" },
                    onCheckedChange = { state = state.copy(preCache = it) },
                )
            }
            item {
                ToggleRow(
                    label = "SKETCH ON MISS",
                    checked = state.sketch,
                    modifier = Modifier.semantics { contentDescription = "Draw sketch when a tile is missing" },
                    onCheckedChange = { state = state.copy(sketch = it) },
                )
            }
            item { NotePanel("QUARTERLY REFRESH / MAP MAY LAG") }
            item { KeyValueLine("BASEMAP", "ODbL / 2026-11") }
        }
    }
}

@Composable
private fun KeyValueLine(key: String, value: String) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        MicroLabel(key)
        NumeralText(value)
    }
}

@Composable
private fun NotePanel(text: String) {
    Panel(Modifier.fillMaxWidth()) {
        BodyText(text, state = ControlState.Disabled)
    }
}
