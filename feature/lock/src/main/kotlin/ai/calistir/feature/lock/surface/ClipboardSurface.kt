package ai.calistir.feature.lock.surface

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle

/**
 * Clipboard writes are marked sensitive so the OS preview and the keyboard do
 * not render them, then cleared after 20 s unless something replaced the clip.
 */
object ClipboardSurface {

    const val TTL_MS = 20_000L

    /** The platform constant literal; stable since API 24, named in 33. */
    const val EXTRA_SENSITIVE = "android.content.extra.IS_SENSITIVE"

    fun copy(context: Context, label: String, text: String, handler: Handler = Handler(Looper.getMainLooper())) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(sensitiveClip(label, text))
        val expected = text.hashCode()
        handler.postDelayed({ clearIfOurs(context, clipboard, expected) }, TTL_MS)
    }

    fun sensitiveClip(label: String, text: String): ClipData =
        ClipData.newPlainText(label, text).apply {
            description.extras = PersistableBundle().apply { putBoolean(EXTRA_SENSITIVE, true) }
        }

    fun clearIfOurs(context: Context, clipboard: ClipboardManager, expectedHash: Int) {
        val current = clipboard.primaryClip ?: return
        if (current.itemCount == 0) return
        val text = current.getItemAt(0).coerceToText(context).toString()
        if (text.hashCode() == expectedHash) {
            clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
        }
    }
}
