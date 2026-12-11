package ai.calistir.app

import ai.calistir.app.nav.CalistirNavHost
import ai.calistir.app.theme.ThemeStore
import ai.calistir.core.model.Theme
import ai.calistir.design.themes.CalistirTheme
import ai.calistir.design.themes.LocalCalistirTokens
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val store = ThemeStore(applicationContext)
        setContent {
            val scope = rememberCoroutineScope()
            val theme by store.theme.collectAsStateWithLifecycle(initialValue = Theme.default)
            CalistirTheme(theme = theme, reduceMotion = reduceMotion()) {
                SystemBars()
                CalistirNavHost(currentTheme = theme) { picked ->
                    scope.launch { store.select(picked) }
                }
            }
        }
    }
}

/** Animator scale 0 counts as reduce-motion. */
@Composable
private fun reduceMotion(): Boolean {
    val context = LocalContext.current
    val scale = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }
    return scale == 0f
}

/** System bars follow the theme ground, never a fixed colour. */
@Composable
private fun SystemBars() {
    val view = LocalView.current
    val tokens = LocalCalistirTokens.current
    val light = tokens.colors.bg.luminance() > LIGHT_GROUND
    SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = light
        controller.isAppearanceLightNavigationBars = light
    }
}

private const val LIGHT_GROUND = 0.5f
