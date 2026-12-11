package ai.calistir.feature.lock.surface

import android.app.Notification
import androidx.core.app.NotificationCompat

/**
 * Notification bodies are redacted by default: the operator chooses per
 * channel whether a name or an amount is allowed on the lock screen.
 */
object Notifications {

    enum class Detail { NONE, WHO, WHO_AND_AMOUNT }

    fun build(
        builder: NotificationCompat.Builder,
        contact: String?,
        amount: String?,
        detail: Detail,
    ): Notification {
        val body = when (detail) {
            Detail.NONE -> "New message"
            Detail.WHO -> contact ?: "New message"
            Detail.WHO_AND_AMOUNT -> listOfNotNull(contact, amount).joinToString(" / ")
        }
        return builder
            .setContentText(body)
            .setSubText(null)
            .build()
    }
}
