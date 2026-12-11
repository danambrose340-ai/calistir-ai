package ai.calistir.feature.lock.surface

import android.app.Activity
import android.app.ActivityManager.TaskDescription
import android.os.Build
import android.view.Window
import android.view.WindowManager

/** Screenshot, recents and task-switcher surfaces. */
object WindowSurface {

    /**
     * FLAG_SECURE blocks screenshots, screen recording AND the recents
     * thumbnail on every version we support.
     */
    fun secure(window: Window) {
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    /**
     * Title only, no content-bearing subtitle, no live snapshot. The explicit
     * call covers the Android 13+ synthetic screenshot path.
     */
    fun neutralRecents(activity: Activity): TaskDescription {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setRecentsScreenshotEnabled(false)
        }
        val description = TaskDescription(LABEL, null)
        activity.setTaskDescription(description)
        return description
    }

    const val LABEL = "CALISTIR AI"
}
