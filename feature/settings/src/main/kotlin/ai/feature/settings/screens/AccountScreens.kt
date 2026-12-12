package ai.feature.settings.screens

import ai.calistir.core.model.Theme
import ai.calistir.design.components.Badge
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.Chip
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.FieldText
import ai.calistir.design.components.KeyValueRow
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.ListRow
import ai.calistir.design.components.MicroLabel
import ai.calistir.design.components.Panel
import ai.calistir.design.components.PrimaryAction
import ai.calistir.design.components.SectionRule
import ai.calistir.design.components.SegmentedControl
import ai.calistir.design.components.Severity
import ai.calistir.design.components.SeverityTag
import ai.calistir.design.components.controlFrame
import ai.calistir.design.themes.LocalCalistirTokens
import ai.calistir.design.tokens.TokenThemes
import ai.calistir.design.tokens.tokensFor
import ai.feature.settings.BaseScreen
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics

@Immutable
private data class TenantState(
    val brand: String = "CALISTIR",
    val currency: Int = 0,
    val preset: Int = 0,
    val detour: String = "15 MIN",
    val arrival: String = "3",
)

private val CURRENCIES = listOf("EUR", "USD", "GBP")
private val PRESETS = listOf("FLOWER", "POWDER", "PILLS")

@Composable
fun TenantProfileScreen(onBack: () -> Unit = {}, onSave: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    var state by remember { mutableStateOf(TenantState()) }
    BaseScreen(
        title = "TENANT PROFILE",
        status = "TENANT",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                label = "SAVE",
                modifier = Modifier.semantics { contentDescription = "Save tenant profile" },
                onClick = onSave,
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item { SectionRule("BRAND") }
            item {
                FieldText(
                    value = state.brand,
                    placeholder = "brand",
                    modifier = Modifier.semantics { contentDescription = "Brand name" },
                    onValueChange = { state = state.copy(brand = it) },
                )
            }
            item { SectionRule("CURRENCY") }
            item {
                SegmentedControl(
                    options = CURRENCIES,
                    selectedIndex = state.currency,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Currency" },
                    onSelect = { state = state.copy(currency = it) },
                )
            }
            item { SectionRule("PRESET") }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8)) {
                    PRESETS.forEachIndexed { index, preset ->
                        Chip(
                            label = preset,
                            selected = index == state.preset,
                            modifier = Modifier.semantics { contentDescription = "$preset preset" },
                            onClick = { state = state.copy(preset = index) },
                        )
                    }
                }
            }
            item { SectionRule("CAPS") }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    MicroLabel("DETOUR")
                    FieldText(
                        value = state.detour,
                        placeholder = "detour cap",
                        modifier = Modifier.semantics { contentDescription = "Detour cap in minutes" },
                        onValueChange = { state = state.copy(detour = it) },
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    MicroLabel("ARRIVAL")
                    FieldText(
                        value = state.arrival,
                        placeholder = "arrival cap",
                        modifier = Modifier.semantics { contentDescription = "Arrival cap" },
                        onValueChange = { state = state.copy(arrival = it) },
                    )
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    BodyText(
                        "PRESETS SEED PRODUCTS AND PRICES",
                        state = ControlState.Disabled,
                    )
                }
            }
        }
    }
}

@Composable
fun LicenseAccountScreen(onBack: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "LICENSE",
        status = "ACTIVE",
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
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MicroLabel("PLAN")
                            SeverityTag(Severity.INFO, "PAID")
                        }
                        BodyText("OPERATOR / 3 SEATS")
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    KeyValueRow(key = "EXPIRES", value = "2027-12-11")
                    KeyValueRow(key = "INSTALL BOUND", value = "3/3")
                    KeyValueRow(key = "OFFLINE GRACE", value = "14 D")
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    BodyText("LAPSE IS READ-ONLY / DATA INTACT", state = ControlState.Disabled)
                }
            }
            item { SectionRule("BOUND DEVICES") }
            item {
                ListRow(
                    title = "PIXEL 9 PRO",
                    subtitle = "current / hardware backed",
                    trailing = { SeverityTag(Severity.INFO, "THIS") },
                )
            }
            item {
                ListRow(
                    title = "ALIENWARE X15 R2",
                    subtitle = "last seen 6 d ago",
                    trailing = { GhostAction("REVOKE") },
                )
            }
            item {
                ListRow(
                    title = "EMULATOR",
                    subtitle = "debug build only",
                    trailing = { GhostAction("REVOKE") },
                )
            }
        }
    }
}

@Composable
fun ThemePickerScreen(
    currentTheme: Theme,
    onSelect: (Theme) -> Unit = {},
    onBack: () -> Unit = {},
) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "THEME",
        status = "SIX",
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
            items(TokenThemes.all.size) { index ->
                val theme = TokenThemes.all[index]
                ThemeRow(
                    theme = theme,
                    active = theme == currentTheme,
                    onSelect = { onSelect(theme) },
                )
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    BodyText("NO ACTIVITY RECREATE / PERSISTED", state = ControlState.Disabled)
                }
            }
        }
    }
}

@Composable
private fun ThemeRow(theme: Theme, active: Boolean, onSelect: () -> Unit) {
    val tokens = LocalCalistirTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .controlFrame(tokens, ControlState.Idle, onSelect)
            .semantics {
                contentDescription = "Select ${theme.id.replace('_', ' ')} theme"
                selected = active
            }
            .padding(horizontal = tokens.metrics.gutter),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
    ) {
        ThemeSwatches(theme)
        BodyText(
            theme.id.replace('_', ' ').uppercase(),
            modifier = Modifier.weight(1f),
        )
        if (active) Chip("ACTIVE", selected = true)
    }
}

@Composable
private fun ThemeSwatches(theme: Theme) {
    val tokens = LocalCalistirTokens.current
    val swatch = remember(theme) { tokensFor(theme) }
    Canvas(Modifier.size(tokens.metrics.space48, tokens.metrics.space24)) {
        val width = size.width / SWATCHES
        drawRect(swatch.colors.bg, Offset.Zero, Size(width, size.height))
        drawRect(swatch.colors.surface, Offset(width, 0f), Size(width, size.height))
        drawRect(swatch.colors.action, Offset(width * 2f, 0f), Size(width, size.height))
        drawRect(swatch.colors.motion, Offset(width * 3f, 0f), Size(width, size.height))
    }
}

private const val SWATCHES = 4

@Immutable
private data class DiagnosticsCheck(val name: String, val reason: String, val pass: Boolean)

private val DIAGNOSTICS = listOf(
    DiagnosticsCheck("ENCRYPTED DB", "SQLCIPHER / KEYS IN STRONGBOX", true),
    DiagnosticsCheck("KEYS", "KEK AUTH-REQUIRED", true),
    DiagnosticsCheck("SCREENSHOTS BLOCKED", "FLAG_SECURE ON EVERY ROUTE", true),
    DiagnosticsCheck("PINS", "4 PINNED HOSTS", true),
    DiagnosticsCheck("ROOT ABSENT", "MAGISK UNDETECTED / MANUAL CHECK", false),
    DiagnosticsCheck("RELAY QUEUE", "3 PUSHES PENDING", false),
)

@Composable
fun DiagnosticsExportScreen(onBack: () -> Unit = {}, onExport: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "DIAGNOSTICS",
        status = "PACKAGE",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                label = "EXPORT PACKAGE",
                modifier = Modifier.semantics { contentDescription = "Export diagnostics package" },
                onClick = onExport,
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = tokens.metrics.space48 * 9f)
                .fillMaxSize()
                .align(Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8),
            contentPadding = PaddingValues(bottom = tokens.metrics.space24),
        ) {
            item { SectionRule("CHECKS") }
            items(DIAGNOSTICS.size) { index ->
                val check = DIAGNOSTICS[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .controlFrame(tokens, ControlState.Idle)
                        .padding(horizontal = tokens.metrics.gutter),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                    ) {
                        BodyText(check.name)
                        MicroLabel(check.reason)
                    }
                    SeverityTag(if (check.pass) Severity.INFO else Severity.WARN, if (check.pass) "PASS" else "WARN")
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    KeyValueRow(key = "SIZE", value = "12 KB")
                    KeyValueRow(key = "REDACTED", value = "YES")
                }
            }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Badge(count = 2, label = "Warnings")
                        BodyText(
                            "PACKAGE STRIPS TENANT NAMES AND NUMBERS",
                            modifier = Modifier.padding(start = tokens.metrics.space8),
                        )
                    }
                }
            }
        }
    }
}
