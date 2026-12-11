package ai.calistir.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat

/** Typed foreground services; both start only while the vault is unlocked. */
class LocationService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(ID, notification(this, "Location", "Corridor follow active"))
        return START_STICKY
    }

    companion object {
        const val CHANNEL_LOCATION = "svc.location"
        private const val ID = 41
        fun intent(context: Context): Intent = Intent(context, LocationService::class.java)
    }
}

class DataSyncService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(ID, notification(this, "Sync", "Relay queued"))
        return START_STICKY
    }

    companion object {
        const val CHANNEL_SYNC = "svc.sync"
        private const val ID = 42
        fun intent(context: Context): Intent = Intent(context, DataSyncService::class.java)
    }
}

fun createChannels(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    listOf(
        NotificationChannel(LocationService.CHANNEL_LOCATION, "Navigation", NotificationManager.IMPORTANCE_LOW),
        NotificationChannel(DataSyncService.CHANNEL_SYNC, "Sync", NotificationManager.IMPORTANCE_MIN),
    ).forEach { manager.createNotificationChannel(it) }
}

private fun notification(context: Context, title: String, body: String) =
    NotificationCompat.Builder(context, LocationService.CHANNEL_LOCATION)
        .setSmallIcon(android.R.drawable.ic_menu_mylocation)
        .setContentTitle(title)
        .setContentText(body)
        .setOngoing(true)
        .build()
