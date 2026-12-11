package ai.calistir.app.perm

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/**
 * Permission intents with a rationale, each with a Settings fallback. The
 * onboarding wizard calls these; nothing requests at first frame.
 */
object PermissionRequests {

    val notifications: String = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.POST_NOTIFICATIONS else ""

    fun overlaySettings(context: Context): Intent =
        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))

    fun batteryExemption(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}"))

    fun fullScreenIntentAllowed(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            context.getSystemService(android.app.NotificationManager::class.java)
                ?.canUseFullScreenIntent() ?: true
        } else {
            true
        }

    fun fullScreenIntentSettings(context: Context): Intent =
        Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:${context.packageName}"))

    fun canOverlay(context: Context): Boolean = Settings.canDrawOverlays(context)
}
