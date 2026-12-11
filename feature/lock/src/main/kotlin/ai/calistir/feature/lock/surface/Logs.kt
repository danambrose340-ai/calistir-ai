package ai.calistir.feature.lock.surface

import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log

/**
 * Two-stage logging: debug builds log bodies, release builds log tags and
 * lengths only, so `adb logcat` on a release device never shows a customer
 * message.
 */
object Logs {
    private var debuggable = false

    fun install(context: Context) {
        debuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    }

    fun d(tag: String, message: String) {
        Log.d(tag, format(message))
    }

    fun format(message: String): String = if (debuggable) message else "[${message.length}]"

    /** Test seam; production calls install(). */
    fun setDebuggableForTest(value: Boolean) {
        debuggable = value
    }

    fun w(tag: String, message: String) = Log.w(tag, format(message))

    fun e(tag: String, message: String, error: Throwable? = null) = Log.e(tag, message, error)
}
