package ai.calistir.app.nav

import kotlinx.serialization.Serializable

/** All 56 inventory routes. Compile-checked; no string literal at a call site. */
@Serializable
sealed interface Route {
    @Serializable data object LockCalculator : Route {
        override val path get() = "lock-calculator"
    }

    @Serializable data object PinPad : Route {
        override val path get() = "pin-pad"
    }

    @Serializable data object StepUp : Route {
        override val path get() = "step-up"
    }

    @Serializable data object Backoff : Route {
        override val path get() = "backoff"
    }

    @Serializable data object DecoyUnlock : Route {
        override val path get() = "decoy-unlock"
    }

    @Serializable data object RecoveryPhrase : Route {
        override val path get() = "recovery-phrase"
    }

    @Serializable data object BurnConfirm : Route {
        override val path get() = "burn-confirm"
    }

    @Serializable data object BurnDrill : Route {
        override val path get() = "burn-drill"
    }

    @Serializable data object HomeDeck : Route {
        override val path get() = "home-deck"
    }

    @Serializable data object DeckCardExpanded : Route {
        override val path get() = "deck-card-expanded"
    }

    @Serializable data object ThreadView : Route {
        override val path get() = "thread-view"
    }

    @Serializable data object ReplyComposer : Route {
        override val path get() = "reply-composer"
    }

    @Serializable data object Contacts : Route {
        override val path get() = "contacts"
    }

    @Serializable data object ContactDetail : Route {
        override val path get() = "contact-detail"
    }

    @Serializable data object TierEdit : Route {
        override val path get() = "tier-edit"
    }

    @Serializable data object VehicleCapture : Route {
        override val path get() = "vehicle-capture"
    }

    @Serializable data object ModeDial : Route {
        override val path get() = "mode-dial"
    }

    @Serializable data object StatusBanner : Route {
        override val path get() = "status-banner"
    }

    @Serializable data object LedgerSheet : Route {
        override val path get() = "ledger-sheet"
    }

    @Serializable data object DayStart : Route {
        override val path get() = "day-start"
    }

    @Serializable data object PnlSummary : Route {
        override val path get() = "pnl-summary"
    }

    @Serializable data object ArrivalBoard : Route {
        override val path get() = "arrival-board"
    }

    @Serializable data object ArrivalCard : Route {
        override val path get() = "arrival-card"
    }

    @Serializable data object SlotConflict : Route {
        override val path get() = "slot-conflict"
    }

    @Serializable data object CorridorSetup : Route {
        override val path get() = "corridor-setup"
    }

    @Serializable data object CorridorBrief : Route {
        override val path get() = "corridor-brief"
    }

    @Serializable data object TripHud : Route {
        override val path get() = "trip-hud"
    }

    @Serializable data object TripSummary : Route {
        override val path get() = "trip-summary"
    }

    @Serializable data object MapWire : Route {
        override val path get() = "map-wire"
    }

    @Serializable data object MapAtlas : Route {
        override val path get() = "map-atlas"
    }

    @Serializable data object PlacePicker : Route {
        override val path get() = "place-picker"
    }

    @Serializable data object PlaceRating : Route {
        override val path get() = "place-rating"
    }

    @Serializable data object LeakReport : Route {
        override val path get() = "leak-report"
    }

    @Serializable data object DriftAlert : Route {
        override val path get() = "drift-alert"
    }

    @Serializable data object AttestationExport : Route {
        override val path get() = "attestation-export"
    }

    @Serializable data object TenantProfile : Route {
        override val path get() = "tenant-profile"
    }

    @Serializable data object LicenseAccount : Route {
        override val path get() = "license-account"
    }

    @Serializable data object ThemePicker : Route {
        override val path get() = "theme-picker"
    }

    @Serializable data object SettingsRoot : Route {
        override val path get() = "settings-root"
    }

    @Serializable data object SettingsNotifications : Route {
        override val path get() = "settings-notifications"
    }

    @Serializable data object SettingsUrgency : Route {
        override val path get() = "settings-urgency"
    }

    @Serializable data object SettingsRedaction : Route {
        override val path get() = "settings-redaction"
    }

    @Serializable data object SettingsRetention : Route {
        override val path get() = "settings-retention"
    }

    @Serializable data object SettingsMap : Route {
        override val path get() = "settings-map"
    }

    @Serializable data object DiagnosticsExport : Route {
        override val path get() = "diagnostics-export"
    }

    @Serializable data object StateEmpty : Route {
        override val path get() = "state-empty"
    }

    @Serializable data object StateLoading : Route {
        override val path get() = "state-loading"
    }

    @Serializable data object StateError : Route {
        override val path get() = "state-error"
    }

    @Serializable data object StateOffline : Route {
        override val path get() = "state-offline"
    }

    @Serializable data object StatePermissionDenied : Route {
        override val path get() = "state-permission-denied"
    }

    @Serializable data class OnboardingWizard(val step: Int) : Route {
        override val path get() = "onboarding-wizard/$step"
    }

    val path: String
}

/** Every route in inventory order; the stub table and tests walk this. */
val allRoutes: List<Route> = listOf(
    Route.LockCalculator,
    Route.PinPad,
    Route.StepUp,
    Route.Backoff,
    Route.DecoyUnlock,
    Route.RecoveryPhrase,
    Route.BurnConfirm,
    Route.BurnDrill,
    Route.HomeDeck,
    Route.DeckCardExpanded,
    Route.ThreadView,
    Route.ReplyComposer,
    Route.Contacts,
    Route.ContactDetail,
    Route.TierEdit,
    Route.VehicleCapture,
    Route.ModeDial,
    Route.StatusBanner,
    Route.LedgerSheet,
    Route.DayStart,
    Route.PnlSummary,
    Route.ArrivalBoard,
    Route.ArrivalCard,
    Route.SlotConflict,
    Route.CorridorSetup,
    Route.CorridorBrief,
    Route.TripHud,
    Route.TripSummary,
    Route.MapWire,
    Route.MapAtlas,
    Route.PlacePicker,
    Route.PlaceRating,
    Route.LeakReport,
    Route.DriftAlert,
    Route.AttestationExport,
    Route.TenantProfile,
    Route.LicenseAccount,
    Route.ThemePicker,
    Route.SettingsRoot,
    Route.SettingsNotifications,
    Route.SettingsUrgency,
    Route.SettingsRedaction,
    Route.SettingsRetention,
    Route.SettingsMap,
    Route.DiagnosticsExport,
    Route.StateEmpty,
    Route.StateLoading,
    Route.StateError,
    Route.StateOffline,
    Route.StatePermissionDenied,
    Route.OnboardingWizard(1),
    Route.OnboardingWizard(2),
    Route.OnboardingWizard(3),
    Route.OnboardingWizard(4),
    Route.OnboardingWizard(5),
    Route.OnboardingWizard(6),
)
