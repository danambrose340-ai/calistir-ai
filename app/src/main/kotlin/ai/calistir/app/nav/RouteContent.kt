package ai.calistir.app.nav

import ai.calistir.app.state.StateEmptyScreen
import ai.calistir.app.state.StateErrorScreen
import ai.calistir.app.state.StateLoadingScreen
import ai.calistir.app.state.StateOfflineScreen
import ai.calistir.app.state.StatePermissionDeniedScreen
import ai.calistir.core.model.Theme
import ai.feature.arrival.ArrivalBoardScreen
import ai.feature.arrival.ArrivalCardScreen
import ai.feature.arrival.SlotConflictScreen
import ai.feature.corridor.CorridorBriefScreen
import ai.feature.corridor.CorridorSetupScreen
import ai.feature.corridor.TripHudScreen
import ai.feature.corridor.TripSummaryScreen
import ai.feature.deck.contacts.ContactDetailScreen
import ai.feature.deck.contacts.ContactsScreen
import ai.feature.deck.deck.DeckCardExpandedScreen
import ai.feature.deck.deck.HomeDeckScreen
import ai.feature.deck.mode.ModeDialScreen
import ai.feature.deck.status.StatusBannerScreen
import ai.feature.deck.thread.ReplyComposerScreen
import ai.feature.deck.thread.ThreadViewScreen
import ai.feature.deck.vehicle.VehicleCaptureScreen
import ai.feature.ledger.DayStartScreen
import ai.feature.ledger.LedgerSheetScreen
import ai.feature.ledger.PnlSummaryScreen
import ai.feature.leakreport.screens.AttestationExportScreen
import ai.feature.leakreport.screens.DriftAlertScreen
import ai.feature.leakreport.screens.LeakReportScreen
import ai.feature.lock.auth.BackoffScreen
import ai.feature.lock.auth.BurnConfirmScreen
import ai.feature.lock.auth.BurnDrillScreen
import ai.feature.lock.auth.DecoyUnlockScreen
import ai.feature.lock.auth.PinPadScreen
import ai.feature.lock.auth.RecoveryPhraseScreen
import ai.feature.lock.auth.StepUpScreen
import ai.feature.map.screens.MapAtlasScreen
import ai.feature.map.screens.MapWireScreen
import ai.feature.map.screens.PlacePickerScreen
import ai.feature.map.screens.PlaceRatingScreen
import ai.feature.onboarding.screens.OnboardingWizardScreen
import ai.feature.settings.screens.DiagnosticsExportScreen
import ai.feature.settings.screens.LicenseAccountScreen
import ai.feature.settings.screens.SettingsMapScreen
import ai.feature.settings.screens.SettingsNotificationsScreen
import ai.feature.settings.screens.SettingsRedactionScreen
import ai.feature.settings.screens.SettingsRetentionScreen
import ai.feature.settings.screens.SettingsRootScreen
import ai.feature.settings.screens.SettingsUrgencyScreen
import ai.feature.settings.screens.TenantProfileScreen
import ai.feature.settings.screens.ThemePickerScreen
import androidx.compose.runtime.Composable

/** Settings keys are typed at the call site even though the route is a string. */
object SettingsKey {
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

/**
 * One screen per route. Navigation callbacks are optional so previews and
 * screenshot tests can render the real content without a NavHost.
 */
@Composable
@Suppress("LongMethod")
fun RouteContent(
    route: Route,
    currentTheme: Theme = Theme.default,
    onNavigate: (Route) -> Unit = {},
    onBack: () -> Unit = {},
    onSelectTheme: (Theme) -> Unit = {},
) {
    val openSettings: (String) -> Unit = { key ->
        val target = when (key) {
            SettingsKey.TENANT -> Route.TenantProfile
            SettingsKey.LICENSE -> Route.LicenseAccount
            SettingsKey.THEME -> Route.ThemePicker
            SettingsKey.NOTIFICATIONS -> Route.SettingsNotifications
            SettingsKey.URGENCY -> Route.SettingsUrgency
            SettingsKey.REDACTION -> Route.SettingsRedaction
            SettingsKey.RETENTION -> Route.SettingsRetention
            SettingsKey.MAP -> Route.SettingsMap
            else -> Route.DiagnosticsExport
        }
        onNavigate(target)
    }
    when (route) {
        Route.LockCalculator -> ai.feature.lock.decoy.DecoyRoute(onUnlock = { onNavigate(Route.HomeDeck) })
        Route.PinPad -> PinPadScreen(onBack = onBack, onUnlocked = { onNavigate(Route.HomeDeck) })
        Route.StepUp -> StepUpScreen(onBack = onBack, onConfirm = { onNavigate(Route.HomeDeck) })
        Route.Backoff -> BackoffScreen(onBack = onBack, onBurn = { onNavigate(Route.BurnConfirm) })
        Route.DecoyUnlock -> DecoyUnlockScreen(onBack = onBack, onEnterReal = { onNavigate(Route.HomeDeck) })
        Route.RecoveryPhrase -> RecoveryPhraseScreen(onBack = onBack)
        Route.BurnConfirm -> BurnConfirmScreen(onBack = onBack, onBurn = { onNavigate(Route.LockCalculator) })
        Route.BurnDrill -> BurnDrillScreen(onBack = onBack)
        Route.HomeDeck -> HomeDeckScreen(
            onOpenCard = { onNavigate(Route.DeckCardExpanded) },
            onOpenThread = { onNavigate(Route.ThreadView) },
            onMode = { onNavigate(Route.ModeDial) },
        )
        Route.DeckCardExpanded -> DeckCardExpandedScreen(
            onBack = onBack,
            onAccept = { onNavigate(Route.ArrivalCard) },
            onCounter = { onNavigate(Route.ReplyComposer) },
        )
        Route.ThreadView -> ThreadViewScreen(onBack = onBack, onCompose = { onNavigate(Route.ReplyComposer) })
        Route.ReplyComposer -> ReplyComposerScreen(onBack = onBack, onSend = { onNavigate(Route.ThreadView) })
        Route.Contacts -> ContactsScreen(onBack = onBack, onContact = { onNavigate(Route.ContactDetail) })
        Route.ContactDetail -> ContactDetailScreen(onBack = onBack, onThread = { onNavigate(Route.ThreadView) })
        Route.TierEdit -> TierEditRoute(onBack = onBack)
        Route.VehicleCapture -> VehicleCaptureScreen(onBack = onBack, onSave = onBack)
        Route.ModeDial -> ModeDialScreen(onBack = onBack)
        Route.StatusBanner -> StatusBannerScreen(onBack = onBack)
        Route.LedgerSheet -> LedgerSheetScreen(onBack = onBack, onAdd = { onNavigate(Route.DayStart) })
        Route.DayStart -> DayStartScreen(onBack = onBack, onConfirm = { onNavigate(Route.LedgerSheet) })
        Route.PnlSummary -> PnlSummaryScreen(onBack = onBack, onDone = { onNavigate(Route.HomeDeck) })
        Route.ArrivalBoard -> ArrivalBoardScreen(onBack = onBack, onCard = { onNavigate(Route.ArrivalCard) })
        Route.ArrivalCard -> ArrivalCardScreen(onBack = onBack, onAck = onBack)
        Route.SlotConflict -> SlotConflictScreen(onBack = onBack, onResolve = onBack)
        Route.CorridorSetup -> CorridorSetupScreen(onBack = onBack, onScan = { onNavigate(Route.CorridorBrief) })
        Route.CorridorBrief -> CorridorBriefScreen(onBack = onBack, onStart = { onNavigate(Route.TripHud) })
        Route.TripHud -> TripHudScreen(onBack = onBack)
        Route.TripSummary -> TripSummaryScreen(onBack = onBack, onDone = { onNavigate(Route.PnlSummary) })
        Route.MapWire -> MapWireScreen(onBack = onBack)
        Route.MapAtlas -> MapAtlasScreen(onBack = onBack)
        Route.PlacePicker -> PlacePickerScreen(onBack = onBack, onPick = onBack)
        Route.PlaceRating -> PlaceRatingScreen(onBack = onBack, onSave = onBack)
        Route.LeakReport -> LeakReportScreen(onBack = onBack)
        Route.DriftAlert -> DriftAlertScreen(onBack = onBack)
        Route.AttestationExport -> AttestationExportScreen(onBack = onBack)
        Route.TenantProfile -> TenantProfileScreen(onBack = onBack, onSave = onBack)
        Route.LicenseAccount -> LicenseAccountScreen(onBack = onBack)
        Route.ThemePicker -> ThemePickerScreen(
            currentTheme = currentTheme,
            onSelect = onSelectTheme,
            onBack = onBack,
        )
        Route.SettingsRoot -> SettingsRootScreen(onBack = onBack, onOpen = openSettings)
        Route.SettingsNotifications -> SettingsNotificationsScreen(onBack = onBack)
        Route.SettingsUrgency -> SettingsUrgencyScreen(onBack = onBack)
        Route.SettingsRedaction -> SettingsRedactionScreen(onBack = onBack)
        Route.SettingsRetention -> SettingsRetentionScreen(onBack = onBack)
        Route.SettingsMap -> SettingsMapScreen(onBack = onBack)
        Route.DiagnosticsExport -> DiagnosticsExportScreen(onBack = onBack, onExport = onBack)
        Route.StateEmpty -> StateEmptyScreen(onBack = onBack)
        Route.StateLoading -> StateLoadingScreen(onBack = onBack)
        Route.StateError -> StateErrorScreen(onBack = onBack)
        Route.StateOffline -> StateOfflineScreen(onBack = onBack)
        Route.StatePermissionDenied -> StatePermissionDeniedScreen(onBack = onBack)
        is Route.OnboardingWizard -> OnboardingWizardScreen(
            step = route.step,
            onBack = onBack,
            onNext = { if (route.step < ONBOARDING_LAST) onNavigate(Route.OnboardingWizard(route.step + 1)) },
            onDone = { onNavigate(Route.HomeDeck) },
        )
    }
}

private const val ONBOARDING_LAST = 6

@Composable
private fun TierEditRoute(onBack: () -> Unit) {
    ai.feature.deck.contacts.TierEditScreen(onBack = onBack)
}
