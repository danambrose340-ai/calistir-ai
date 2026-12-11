package ai.calistir.app.nav

import ai.calistir.app.scaffold.StubScreen
import ai.calistir.core.model.Theme
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink

/** One destination per route, each with a deep link stub. */
fun NavGraphBuilder.routeTable(currentTheme: Theme, onSelectTheme: (Theme) -> Unit) {
    composable<Route.LockCalculator>(deepLinks = listOf(navDeepLink<Route.LockCalculator>(basePath = "calistir://lock-calculator"))) {
        ai.feature.lock.decoy.DecoyRoute()
    }
    composable<Route.PinPad>(deepLinks = listOf(navDeepLink<Route.PinPad>(basePath = "calistir://pin-pad"))) {
        StubScreen(title = "pin-pad")
    }
    composable<Route.StepUp>(deepLinks = listOf(navDeepLink<Route.StepUp>(basePath = "calistir://step-up"))) {
        StubScreen(title = "step-up")
    }
    composable<Route.Backoff>(deepLinks = listOf(navDeepLink<Route.Backoff>(basePath = "calistir://backoff"))) {
        StubScreen(title = "backoff")
    }
    composable<Route.DecoyUnlock>(deepLinks = listOf(navDeepLink<Route.DecoyUnlock>(basePath = "calistir://decoy-unlock"))) {
        StubScreen(title = "decoy-unlock")
    }
    composable<Route.RecoveryPhrase>(deepLinks = listOf(navDeepLink<Route.RecoveryPhrase>(basePath = "calistir://recovery-phrase"))) {
        StubScreen(title = "recovery-phrase")
    }
    composable<Route.BurnConfirm>(deepLinks = listOf(navDeepLink<Route.BurnConfirm>(basePath = "calistir://burn-confirm"))) {
        StubScreen(title = "burn-confirm")
    }
    composable<Route.BurnDrill>(deepLinks = listOf(navDeepLink<Route.BurnDrill>(basePath = "calistir://burn-drill"))) {
        StubScreen(title = "burn-drill")
    }
    composable<Route.HomeDeck>(deepLinks = listOf(navDeepLink<Route.HomeDeck>(basePath = "calistir://home-deck"))) {
        StubScreen(title = "home-deck")
    }
    composable<Route.DeckCardExpanded>(deepLinks = listOf(navDeepLink<Route.DeckCardExpanded>(basePath = "calistir://deck-card-expanded"))) {
        StubScreen(title = "deck-card-expanded")
    }
    composable<Route.ThreadView>(deepLinks = listOf(navDeepLink<Route.ThreadView>(basePath = "calistir://thread-view"))) {
        StubScreen(title = "thread-view")
    }
    composable<Route.ReplyComposer>(deepLinks = listOf(navDeepLink<Route.ReplyComposer>(basePath = "calistir://reply-composer"))) {
        StubScreen(title = "reply-composer")
    }
    composable<Route.Contacts>(deepLinks = listOf(navDeepLink<Route.Contacts>(basePath = "calistir://contacts"))) {
        StubScreen(title = "contacts")
    }
    composable<Route.ContactDetail>(deepLinks = listOf(navDeepLink<Route.ContactDetail>(basePath = "calistir://contact-detail"))) {
        StubScreen(title = "contact-detail")
    }
    composable<Route.TierEdit>(deepLinks = listOf(navDeepLink<Route.TierEdit>(basePath = "calistir://tier-edit"))) {
        StubScreen(title = "tier-edit")
    }
    composable<Route.VehicleCapture>(deepLinks = listOf(navDeepLink<Route.VehicleCapture>(basePath = "calistir://vehicle-capture"))) {
        StubScreen(title = "vehicle-capture")
    }
    composable<Route.ModeDial>(deepLinks = listOf(navDeepLink<Route.ModeDial>(basePath = "calistir://mode-dial"))) {
        StubScreen(title = "mode-dial")
    }
    composable<Route.StatusBanner>(deepLinks = listOf(navDeepLink<Route.StatusBanner>(basePath = "calistir://status-banner"))) {
        StubScreen(title = "status-banner")
    }
    composable<Route.LedgerSheet>(deepLinks = listOf(navDeepLink<Route.LedgerSheet>(basePath = "calistir://ledger-sheet"))) {
        StubScreen(title = "ledger-sheet")
    }
    composable<Route.DayStart>(deepLinks = listOf(navDeepLink<Route.DayStart>(basePath = "calistir://day-start"))) {
        StubScreen(title = "day-start")
    }
    composable<Route.PnlSummary>(deepLinks = listOf(navDeepLink<Route.PnlSummary>(basePath = "calistir://pnl-summary"))) {
        StubScreen(title = "pnl-summary")
    }
    composable<Route.ArrivalBoard>(deepLinks = listOf(navDeepLink<Route.ArrivalBoard>(basePath = "calistir://arrival-board"))) {
        StubScreen(title = "arrival-board")
    }
    composable<Route.ArrivalCard>(deepLinks = listOf(navDeepLink<Route.ArrivalCard>(basePath = "calistir://arrival-card"))) {
        StubScreen(title = "arrival-card")
    }
    composable<Route.SlotConflict>(deepLinks = listOf(navDeepLink<Route.SlotConflict>(basePath = "calistir://slot-conflict"))) {
        StubScreen(title = "slot-conflict")
    }
    composable<Route.CorridorSetup>(deepLinks = listOf(navDeepLink<Route.CorridorSetup>(basePath = "calistir://corridor-setup"))) {
        StubScreen(title = "corridor-setup")
    }
    composable<Route.CorridorBrief>(deepLinks = listOf(navDeepLink<Route.CorridorBrief>(basePath = "calistir://corridor-brief"))) {
        StubScreen(title = "corridor-brief")
    }
    composable<Route.TripHud>(deepLinks = listOf(navDeepLink<Route.TripHud>(basePath = "calistir://trip-hud"))) {
        StubScreen(title = "trip-hud")
    }
    composable<Route.TripSummary>(deepLinks = listOf(navDeepLink<Route.TripSummary>(basePath = "calistir://trip-summary"))) {
        StubScreen(title = "trip-summary")
    }
    composable<Route.MapWire>(deepLinks = listOf(navDeepLink<Route.MapWire>(basePath = "calistir://map-wire"))) {
        StubScreen(title = "map-wire")
    }
    composable<Route.MapAtlas>(deepLinks = listOf(navDeepLink<Route.MapAtlas>(basePath = "calistir://map-atlas"))) {
        StubScreen(title = "map-atlas")
    }
    composable<Route.PlacePicker>(deepLinks = listOf(navDeepLink<Route.PlacePicker>(basePath = "calistir://place-picker"))) {
        StubScreen(title = "place-picker")
    }
    composable<Route.PlaceRating>(deepLinks = listOf(navDeepLink<Route.PlaceRating>(basePath = "calistir://place-rating"))) {
        StubScreen(title = "place-rating")
    }
    composable<Route.LeakReport>(deepLinks = listOf(navDeepLink<Route.LeakReport>(basePath = "calistir://leak-report"))) {
        StubScreen(title = "leak-report")
    }
    composable<Route.DriftAlert>(deepLinks = listOf(navDeepLink<Route.DriftAlert>(basePath = "calistir://drift-alert"))) {
        StubScreen(title = "drift-alert")
    }
    composable<Route.AttestationExport>(deepLinks = listOf(navDeepLink<Route.AttestationExport>(basePath = "calistir://attestation-export"))) {
        StubScreen(title = "attestation-export")
    }
    composable<Route.TenantProfile>(deepLinks = listOf(navDeepLink<Route.TenantProfile>(basePath = "calistir://tenant-profile"))) {
        StubScreen(title = "tenant-profile")
    }
    composable<Route.LicenseAccount>(deepLinks = listOf(navDeepLink<Route.LicenseAccount>(basePath = "calistir://license-account"))) {
        StubScreen(title = "license-account")
    }
    composable<Route.ThemePicker>(deepLinks = listOf(navDeepLink<Route.ThemePicker>(basePath = "calistir://theme-picker"))) {
        ThemePickerStub(currentTheme, onSelectTheme)
    }
    composable<Route.SettingsRoot>(deepLinks = listOf(navDeepLink<Route.SettingsRoot>(basePath = "calistir://settings-root"))) {
        StubScreen(title = "settings-root")
    }
    composable<Route.SettingsNotifications>(deepLinks = listOf(navDeepLink<Route.SettingsNotifications>(basePath = "calistir://settings-notifications"))) {
        StubScreen(title = "settings-notifications")
    }
    composable<Route.SettingsUrgency>(deepLinks = listOf(navDeepLink<Route.SettingsUrgency>(basePath = "calistir://settings-urgency"))) {
        StubScreen(title = "settings-urgency")
    }
    composable<Route.SettingsRedaction>(deepLinks = listOf(navDeepLink<Route.SettingsRedaction>(basePath = "calistir://settings-redaction"))) {
        StubScreen(title = "settings-redaction")
    }
    composable<Route.SettingsRetention>(deepLinks = listOf(navDeepLink<Route.SettingsRetention>(basePath = "calistir://settings-retention"))) {
        StubScreen(title = "settings-retention")
    }
    composable<Route.SettingsMap>(deepLinks = listOf(navDeepLink<Route.SettingsMap>(basePath = "calistir://settings-map"))) {
        StubScreen(title = "settings-map")
    }
    composable<Route.DiagnosticsExport>(deepLinks = listOf(navDeepLink<Route.DiagnosticsExport>(basePath = "calistir://diagnostics-export"))) {
        StubScreen(title = "diagnostics-export")
    }
    composable<Route.StateEmpty>(deepLinks = listOf(navDeepLink<Route.StateEmpty>(basePath = "calistir://state-empty"))) {
        StubScreen(title = "state-empty")
    }
    composable<Route.StateLoading>(deepLinks = listOf(navDeepLink<Route.StateLoading>(basePath = "calistir://state-loading"))) {
        StubScreen(title = "state-loading")
    }
    composable<Route.StateError>(deepLinks = listOf(navDeepLink<Route.StateError>(basePath = "calistir://state-error"))) {
        StubScreen(title = "state-error")
    }
    composable<Route.StateOffline>(deepLinks = listOf(navDeepLink<Route.StateOffline>(basePath = "calistir://state-offline"))) {
        StubScreen(title = "state-offline")
    }
    composable<Route.StatePermissionDenied>(deepLinks = listOf(navDeepLink<Route.StatePermissionDenied>(basePath = "calistir://state-permission-denied"))) {
        StubScreen(title = "state-permission-denied")
    }
    composable<Route.OnboardingWizard>(
        deepLinks = listOf(navDeepLink<Route.OnboardingWizard>(basePath = "calistir://onboarding-wizard")),
    ) { entry ->
        StubScreen(title = "onboarding-wizard/${entry.arguments?.getInt("step") ?: 0}")
    }
}

@androidx.compose.runtime.Composable
private fun ThemePickerStub(current: Theme, onSelect: (Theme) -> Unit) {
    ai.calistir.app.scaffold.BaseScreen(title = "theme-picker") {
        ai.calistir.design.components.SectionRule("SIX LOCKED THEMES")
        listOf(Theme.Wire, Theme.Atlas, Theme.HighContrast, Theme.Dim, Theme.Miami, Theme.Mono).forEach { theme ->
            ai.calistir.design.components.ListRow(
                title = theme.id.uppercase(),
                subtitle = if (theme.isDefault) "default" else theme.id,
                trailing = {
                    if (theme == current) {
                        ai.calistir.design.components.Chip("ACTIVE", selected = true)
                    }
                },
                onClick = { onSelect(theme) },
            )
        }
    }
}
