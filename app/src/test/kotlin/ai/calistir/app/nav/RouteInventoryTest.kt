package ai.calistir.app.nav

import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import androidx.navigation.testing.TestNavHostController
import androidx.compose.ui.platform.LocalContext
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** The inventory is law: 56 entries, unique paths, every one navigable. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class RouteInventoryTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `inventory has 56 unique routes`() {
        assertEquals(56, allRoutes.size)
        assertEquals(56, allRoutes.map { it.path }.toSet().size)
    }

    @Test
    fun `every route is a distinct serializable type`() {
        val types = allRoutes.map { it::class }.toSet()
        assertEquals(51, types.size) // 55 objects, wizard shared by six steps
    }

    @Test
    fun `all routes navigate`() {
        lateinit var nav: TestNavHostController
        compose.setContent {
            nav = TestNavHostController(LocalContext.current)
            nav.navigatorProvider.addNavigator(androidx.navigation.compose.ComposeNavigator())
            CalistirTheme(Theme.Wire) {
                androidx.navigation.compose.NavHost(
                    navController = nav,
                    startDestination = Route.LockCalculator,
                ) { routeTable(nav, Theme.Wire) {} }
            }
        }
        compose.waitForIdle()
        val base = nav.currentBackStack.value.size
        allRoutes.forEachIndexed { index, route ->
            compose.runOnUiThread { nav.navigate(route) }
            compose.waitForIdle()
            assertEquals(base + index + 1, nav.currentBackStack.value.size, "after ${route.path}")
        }
    }

    @Test
    fun `start destination renders the decoy`() {
        compose.setContent {
            CalistirTheme(Theme.Wire) { CalistirNavHost(Theme.Wire) {} }
        }
        compose.onNodeWithText("MC").assertExists()
    }
}
