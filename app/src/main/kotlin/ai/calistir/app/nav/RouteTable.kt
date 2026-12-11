package ai.calistir.app.nav

import ai.calistir.core.model.Theme
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute

/**
 * One destination per route, each with a deep link. All content comes from
 * [RouteContent]; navigation callbacks are the only responsibility here.
 */
fun NavGraphBuilder.routeTable(
    nav: NavHostController,
    currentTheme: Theme,
    onSelectTheme: (Theme) -> Unit,
) {
    route(Route.LockCalculator, nav, currentTheme, onSelectTheme)
    route(Route.PinPad, nav, currentTheme, onSelectTheme)
    route(Route.StepUp, nav, currentTheme, onSelectTheme)
    route(Route.Backoff, nav, currentTheme, onSelectTheme)
    route(Route.DecoyUnlock, nav, currentTheme, onSelectTheme)
    route(Route.RecoveryPhrase, nav, currentTheme, onSelectTheme)
    route(Route.BurnConfirm, nav, currentTheme, onSelectTheme)
    route(Route.BurnDrill, nav, currentTheme, onSelectTheme)
    route(Route.HomeDeck, nav, currentTheme, onSelectTheme)
    route(Route.DeckCardExpanded, nav, currentTheme, onSelectTheme)
    route(Route.ThreadView, nav, currentTheme, onSelectTheme)
    route(Route.ReplyComposer, nav, currentTheme, onSelectTheme)
    route(Route.Contacts, nav, currentTheme, onSelectTheme)
    route(Route.ContactDetail, nav, currentTheme, onSelectTheme)
    route(Route.TierEdit, nav, currentTheme, onSelectTheme)
    route(Route.VehicleCapture, nav, currentTheme, onSelectTheme)
    route(Route.ModeDial, nav, currentTheme, onSelectTheme)
    route(Route.StatusBanner, nav, currentTheme, onSelectTheme)
    route(Route.LedgerSheet, nav, currentTheme, onSelectTheme)
    route(Route.DayStart, nav, currentTheme, onSelectTheme)
    route(Route.PnlSummary, nav, currentTheme, onSelectTheme)
    route(Route.ArrivalBoard, nav, currentTheme, onSelectTheme)
    route(Route.ArrivalCard, nav, currentTheme, onSelectTheme)
    route(Route.SlotConflict, nav, currentTheme, onSelectTheme)
    route(Route.CorridorSetup, nav, currentTheme, onSelectTheme)
    route(Route.CorridorBrief, nav, currentTheme, onSelectTheme)
    route(Route.TripHud, nav, currentTheme, onSelectTheme)
    route(Route.TripSummary, nav, currentTheme, onSelectTheme)
    route(Route.MapWire, nav, currentTheme, onSelectTheme)
    route(Route.MapAtlas, nav, currentTheme, onSelectTheme)
    route(Route.PlacePicker, nav, currentTheme, onSelectTheme)
    route(Route.PlaceRating, nav, currentTheme, onSelectTheme)
    route(Route.LeakReport, nav, currentTheme, onSelectTheme)
    route(Route.DriftAlert, nav, currentTheme, onSelectTheme)
    route(Route.AttestationExport, nav, currentTheme, onSelectTheme)
    route(Route.TenantProfile, nav, currentTheme, onSelectTheme)
    route(Route.LicenseAccount, nav, currentTheme, onSelectTheme)
    route(Route.ThemePicker, nav, currentTheme, onSelectTheme)
    route(Route.SettingsRoot, nav, currentTheme, onSelectTheme)
    route(Route.SettingsNotifications, nav, currentTheme, onSelectTheme)
    route(Route.SettingsUrgency, nav, currentTheme, onSelectTheme)
    route(Route.SettingsRedaction, nav, currentTheme, onSelectTheme)
    route(Route.SettingsRetention, nav, currentTheme, onSelectTheme)
    route(Route.SettingsMap, nav, currentTheme, onSelectTheme)
    route(Route.DiagnosticsExport, nav, currentTheme, onSelectTheme)
    route(Route.StateEmpty, nav, currentTheme, onSelectTheme)
    route(Route.StateLoading, nav, currentTheme, onSelectTheme)
    route(Route.StateError, nav, currentTheme, onSelectTheme)
    route(Route.StateOffline, nav, currentTheme, onSelectTheme)
    route(Route.StatePermissionDenied, nav, currentTheme, onSelectTheme)
    composable<Route.OnboardingWizard>(
        deepLinks = listOf(navDeepLink<Route.OnboardingWizard>(basePath = "calistir://onboarding-wizard")),
    ) { entry ->
        val step = entry.toRoute<Route.OnboardingWizard>().step
        RouteContent(
            route = Route.OnboardingWizard(step),
            currentTheme = currentTheme,
            onNavigate = { next -> nav.navigate(next) },
            onBack = { nav.popBackStack() },
            onSelectTheme = onSelectTheme,
        )
    }
}

private inline fun <reified T : Route> NavGraphBuilder.route(
    route: T,
    nav: NavHostController,
    currentTheme: Theme,
    noinline onSelectTheme: (Theme) -> Unit,
) {
    composable<T>(deepLinks = listOf(navDeepLink<T>(basePath = "calistir://${route.path}"))) {
        RouteContent(
            route = route,
            currentTheme = currentTheme,
            onNavigate = { next -> nav.navigate(next) },
            onBack = { nav.popBackStack() },
            onSelectTheme = onSelectTheme,
        )
    }
}

