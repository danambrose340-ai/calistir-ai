package ai.calistir.feature.corridor.overlay

import ai.calistir.design.themes.CalistirTheme
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner

/**
 * SYSTEM_ALERT_WINDOW pill. Draggable, redacted by default, never grabs focus.
 * Runs alongside the location foreground service during navigation.
 */
class OverlayService : Service(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private lateinit var registry: LifecycleRegistry
    private val store = ViewModelStore()
    private var view: ComposeView? = null
    private lateinit var windowManager: WindowManager
    private lateinit var savedState: SavedStateRegistryController

    private val controller by lazy {
        val metrics = resources.displayMetrics
        OverlayController(metrics.widthPixels, metrics.heightPixels)
    }

    override val lifecycle: Lifecycle get() = registry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedState.savedStateRegistry

    override fun onCreate() {
        registry = LifecycleRegistry(this)
        savedState = SavedStateRegistryController.create(this)
        savedState.performRestore(null)
        super.onCreate()
        registry.currentState = Lifecycle.State.CREATED
        windowManager = getSystemService(WindowManager::class.java)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (view == null) show()
        return START_STICKY
    }

    override fun onStart(intent: Intent?, startId: Int) {
        super.onStart(intent, startId)
        if (view == null) show()
    }

    private fun show() {
        registry.currentState = Lifecycle.State.RESUMED
        val compose = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@OverlayService)
            setViewTreeSavedStateRegistryOwner(this@OverlayService)
            setViewTreeViewModelStoreOwner(this@OverlayService)
            setContent {
                CalistirTheme {
                    OverlayContent(
                        controller = controller,
                        onAccept = { stopSelf() },
                        onCounter = { stopSelf() },
                        onDone = { stopSelf() },
                    )
                }
            }
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = controller.x
            y = controller.y
        }
        windowManager.addView(compose, params)
        view = compose
    }

    override fun onDestroy() {
        view?.let { runCatching { windowManager.removeView(it) } }
        view = null
        registry.currentState = Lifecycle.State.DESTROYED
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun intent(context: Context): Intent = Intent(context, OverlayService::class.java)
    }
}
