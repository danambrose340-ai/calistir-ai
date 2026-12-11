package ai.calistir.app

import ai.calistir.app.perm.PermissionRequests
import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class PermissionRequestsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `overlay intent targets this package`() {
        val intent = PermissionRequests.overlaySettings(context)
        assertEquals(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, intent.action)
        assertTrue(intent.dataString!!.endsWith(context.packageName))
    }

    @Test
    fun `battery and full-screen intents are the right actions`() {
        assertEquals(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, PermissionRequests.batteryExemption(context).action)
        assertEquals(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, PermissionRequests.fullScreenIntentSettings(context).action)
    }

    @Test
    fun `overlay is off until granted`() {
        assertFalse(PermissionRequests.canOverlay(context))
        org.robolectric.shadows.ShadowSettings.setCanDrawOverlays(true)
        assertTrue(PermissionRequests.canOverlay(context))
    }
}
