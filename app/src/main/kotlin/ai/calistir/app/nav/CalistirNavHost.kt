package ai.calistir.app.nav

import ai.calistir.core.model.Theme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController

/** One activity, one NavHost, every route from inventory. */
@Composable
fun CalistirNavHost(currentTheme: Theme, onSelectTheme: (Theme) -> Unit) {
    val nav = rememberNavController()
    val table: androidx.navigation.NavGraphBuilder.() -> Unit = remember(nav, currentTheme, onSelectTheme) {
        { routeTable(nav, currentTheme, onSelectTheme) }
    }
    NavHost(navController = nav, startDestination = Route.LockCalculator, builder = table)
}

/** Entry point used by tests and deep links. */
val startRoute: Route get() = Route.LockCalculator
