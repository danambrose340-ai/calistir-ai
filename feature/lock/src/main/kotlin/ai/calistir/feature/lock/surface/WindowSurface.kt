package ai.calistir.feature.lock.surface

import android.app.Activity
import android.app.ActivityManager.TaskDescription
import android.os.Build
import android.view.WindowManager

/** Screenshot, recents and task-switcher surfaces. */
object WindowSurface {

    /**
     * FLAG_SECURE blocks screenshots, screen recording AND the recents
     * thumbnail on every version we support. The explicit call covers the
     * Android 13+ synthetic screenshot path.
     */
    fun secure(activity: Activity) {
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setRecentsScreenshotEnabled(false)
        }
    }

    /** Title only, no content-bearing subtitle, no live snapshot. */
    fun neutralRecents(activity: Activity): TaskDescription {
        val description = TaskDescription(LABEL, null)
        activity.setTaskDescription(description)
        return description
    }

    const val LABEL = "CALISTIR AI"
}
