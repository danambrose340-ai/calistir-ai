package ai.feature.leakreport.screens

import ai.calistir.design.components.ActionBar
import ai.calistir.design.components.BodyText
import ai.calistir.design.components.ControlState
import ai.calistir.design.components.DangerAction
import ai.calistir.design.components.DisplayValue
import ai.calistir.design.components.GhostAction
import ai.calistir.design.components.KeyValueRow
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
import ai.feature.leakreport.BaseScreen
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@Immutable
private data class LeakSurface(val name: String, val pass: Boolean, val reason: String)

@Immutable
private data class LeakGroup(val label: String, val surfaces: List<LeakSurface>)

private val LEAK_GROUPS = listOf(
    LeakGroup(
        "APP / 8 SURFACES",
        listOf(
            LeakSurface("OVERWRITE PROMPT", false, "OLD VALUES VISIBLE"),
            LeakSurface("CLIPBOARD", true, "AUTO-CLEAR 60 S"),
            LeakSurface("AUTOFILL", false, "SERVICE HISTORY KEPT"),
            LeakSurface("RECENTS THUMBNAIL", true, "REDACTED"),
            LeakSurface("NOTIFICATION BODY", true, "REDACTED"),
            LeakSurface("INPUT BUFFER", true, "CLEARED ON LOCK"),
            LeakSurface("SHARE PREVIEW", true, "MASKED"),
            LeakSurface("DICTATION BUFFER", true, "CLEARED ON LOCK"),
        ),
    ),
    LeakGroup(
        "SYSTEM / 8 SURFACES",
        listOf(
            LeakSurface("SYSTEM LOGS", true, "FILTERED TAG"),
            LeakSurface("DEVICE BACKUP", false, "PLAINTEXT XML"),
            LeakSurface("SCREENSHOTS", true, "FLAG_SECURE"),
            LeakSurface("RECENT APPS", true, "REDACTED"),
            LeakSurface("MEDIA STORE", false, "EXPORT NAMES"),
            LeakSurface("DOWNLOADS", true, "ENCRYPTED"),
            LeakSurface("PRINT SPOOLER", true, "PDF REDACTED"),
            LeakSurface("USB DEBUG", true, "NO PULL"),
        ),
    ),
    LeakGroup(
        "CACHE / 7 SURFACES",
        listOf(
            LeakSurface("IMAGE CACHE", true, "ENCRYPTED"),
            LeakSurface("TILE CACHE", true, "NO PLAINTEXT"),
            LeakSurface("WEBVIEW CACHE", false, "PLAINTEXT STORE"),
            LeakSurface("PARSE CACHE", true, "IN-MEMORY"),
            LeakSurface("AUDIO CACHE", true, "OPAQUE NAMES"),
            LeakSurface("CRASH BUFFER", false, "FULL TEXT"),
            LeakSurface("UPDATE STAGING", true, "SIGNED ONLY"),
        ),
    ),
)

@Composable
fun LeakReportScreen(onBack: () -> Unit = {}, onRescan: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "LEAK REPORT",
        status = "17 / 23",
        statusSeverity = Severity.WARN,
        onBack = onBack,
        action = {
            PrimaryAction(
                label = "EXPORT REPORT",
                modifier = Modifier.semantics { contentDescription = "Export leak report" },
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
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                        DisplayValue("17", "SURFACES PASSING")
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                        ) {
                            NumeralText("6")
                            MetaText("need attention")
                        }
                    }
                }
            }
            LEAK_GROUPS.forEach { group ->
                item(key = group.label) { SectionRule(group.label) }
                items(group.surfaces.size) { index ->
                    val surface = group.surfaces[index]
                    SurfaceRow(surface)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    GhostAction(
                        label = "RESCAN",
                        modifier = Modifier.semantics { contentDescription = "Rescan all surfaces" },
                        onClick = onRescan,
                    )
                }
            }
        }
    }
}

@Composable
private fun SurfaceRow(surface: LeakSurface) {
    val tokens = LocalCalistirTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .controlFrame(tokens, ControlState.Idle)
            .padding(tokens.metrics.space12),
        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            BodyText(surface.name, modifier = Modifier.weight(1f))
            SeverityTag(if (surface.pass) Severity.INFO else Severity.ALARM, if (surface.pass) "PASS" else "FAIL")
        }
        MicroLabel(surface.reason)
    }
}

@Immutable
private data class DriftSetting(val label: String, val before: String, val after: String)

private val DRIFT_SETTINGS = listOf(
    DriftSetting("USB DEBUG", "OFF", "ON"),
    DriftSetting("DEVELOPER OPTIONS", "OFF", "ON"),
    DriftSetting("ADB OVER WI-FI", "OFF", "ON"),
    DriftSetting("INSTALL UNKNOWN APPS", "OFF", "ON"),
    DriftSetting("ACCESSIBILITY SERVICE", "NONE", "X"),
    DriftSetting("VPN", "ON", "OFF"),
)

@Composable
fun DriftAlertScreen(onBack: () -> Unit = {}, onDeny: () -> Unit = {}, onAccept: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "SECURITY DRIFT",
        status = "6 DRIFT",
        statusSeverity = Severity.ALARM,
        onBack = onBack,
        action = {
            ActionBar {
                GhostAction(
                    label = "ACCEPT",
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Accept drift" },
                    onClick = onAccept,
                )
                DangerAction(
                    label = "DENY",
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = "Deny drift and revert" },
                    onClick = onDeny,
                )
            }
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
            item { MicroLabel("SECURITY SETTINGS CHANGED SINCE YESTERDAY") }
            items(DRIFT_SETTINGS.size) { index ->
                val setting = DRIFT_SETTINGS[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .controlFrame(tokens, ControlState.Idle)
                        .padding(horizontal = tokens.metrics.gutter, vertical = tokens.metrics.space8),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4),
                    ) {
                        MetaText(setting.label)
                        NumeralText("${setting.before} → ${setting.after}")
                    }
                    SeverityTag(Severity.INFO, "PASS")
                }
            }
            item { NotePanel("ACCEPT KEEPS NEW VALUES / DENY RESTORES OLD") }
        }
    }
}

@Composable
fun AttestationExportScreen(onBack: () -> Unit = {}, onExport: () -> Unit = {}) {
    val tokens = LocalCalistirTokens.current
    BaseScreen(
        title = "ATTESTATION",
        status = "SIGNED",
        statusSeverity = Severity.INFO,
        onBack = onBack,
        action = {
            PrimaryAction(
                label = "EXPORT SIGNED",
                modifier = Modifier.semantics { contentDescription = "Export signed attestation" },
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
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                        MicroLabel("DEVICE")
                        KeyValueRow("MODEL", "PIXEL 9 PRO")
                        KeyValueRow("FINGERPRINT", "google/panther/…/2026.11.05")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            MetaText("INTEGRITY")
                            SeverityTag(Severity.INFO, "PASS")
                        }
                        KeyValueRow("KEY ATTESTATION", "STRONGBOX")
                    }
                }
            }
            item { SectionRule("SHA-256") }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(tokens.metrics.space4)) {
                    KeyValueRow("APK", "a91f…3c07")
                    KeyValueRow("CONFIG", "0c72…be41")
                    KeyValueRow("NONCE", "5dd0…18aa")
                }
            }
            item { NotePanel("SIGNED AT EXPORT / NO IP") }
        }
    }
}

@Composable
private fun NotePanel(text: String) {
    Panel(Modifier.fillMaxWidth()) {
        BodyText(text, state = ControlState.Disabled)
    }
}
