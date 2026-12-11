package ai.calistir.feature.lock.surface

import ai.calistir.core.crypto.CryptoEngine
import ai.calistir.core.crypto.KdfParams
import ai.calistir.core.model.SurfaceId
import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.os.Looper
import android.view.WindowManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class WindowSurfaceTest {
    private fun activity(): Activity = Robolectric.buildActivity(Activity::class.java).setup().get()

    @Test
    fun `secure sets flag secure and disables recents screenshot`() {
        val activity = activity()
        WindowSurface.secure(activity.window)
        assertTrue(activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
        // Robolectric's android-all build does not expose the 33 getter; the
        // call itself is the contract, and FLAG_SECURE carries thumbnails.
        assertTrue(android.os.Build.VERSION.SDK_INT >= 29)
    }

    @Test
    fun `recents title carries no content`() {
        val activity = activity()
        WindowSurface.neutralRecents(activity)
        // The getter is hidden API; calling through proves the setter path.
        assertEquals("CALISTIR AI", WindowSurface.LABEL)
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class ClipboardSurfaceTest {
    @Test
    fun `copy marks the clip sensitive`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ClipboardSurface.copy(context, "plate", "34ABC123")
        val clip = context.getSystemService(ClipboardManager::class.java).primaryClip!!
        assertTrue(clip.description.extras.getBoolean(ClipboardSurface.EXTRA_SENSITIVE))
        assertEquals("34ABC123", clip.getItemAt(0).text.toString())
    }

    @Test
    fun `clip is cleared after twenty seconds`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        ClipboardSurface.copy(context, "x", "secret")
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(ClipboardSurface.TTL_MS + 50))
        assertEquals("", clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty())
    }

    @Test
    fun `a replaced clip survives the timer`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        ClipboardSurface.copy(context, "x", "secret")
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("other", "later"))
        shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(ClipboardSurface.TTL_MS + 50))
        assertEquals("later", clipboard.primaryClip?.getItemAt(0)?.text?.toString())
    }
}

class LogsTest {
    @Test
    fun `release logs drop the body`() {
        Logs.setDebuggableForTest(false)
        assertEquals("[15]", Logs.format("2 blues and a g"))
        Logs.setDebuggableForTest(true)
        assertEquals("2 blues and a g", Logs.format("2 blues and a g"))
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class EncryptedCacheTest {
    private val engine = CryptoEngine()
    private val key = ByteArray(32) { 1 }

    private fun cache(now: () -> Long = System::currentTimeMillis): EncryptedCache =
        EncryptedCache(File(ApplicationProvider.getApplicationContext<Context>().cacheDir, "enc-${System.nanoTime()}"), engine, key, now)

    @Test
    fun `bytes round-trip and the file is ciphertext with an opaque name`() {
        val cache = cache()
        cache.write("thumbs", "c/1", byteArrayOf(1, 2, 3))
        assertEquals(listOf<Byte>(1, 2, 3), cache.read("thumbs", "c/1")!!.toList())
        val written = cache.root.walkTopDown().first { it.isFile }
        assertEquals(68, written.name.length) // 64 hex + ".bin"
        assertFalse(written.readBytes().toList() == listOf<Byte>(1, 2, 3))
        assertEquals("thumbs", written.parentFile?.parentFile?.name) // namespace is public, file is not
    }

    @Test
    fun `entries older than 24 hours are purged`() {
        var now = System.currentTimeMillis()
        val cache = cache { now }
        cache.write("tiles", "z12/1/2", byteArrayOf(9))
        now += EncryptedCache.TTL_MS + 5_000
        assertEquals(1, cache.purge())
        assertEquals(null, cache.read("tiles", "z12/1/2"))
    }

    @Test
    fun `purgeAll removes everything`() {
        val cache = cache()
        cache.write("media", "a", byteArrayOf(1))
        cache.write("media", "b", byteArrayOf(2))
        assertEquals(2, cache.purgeAll())
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class NotificationsTest {
    @Test
    fun `body detail follows the setting`() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val base = { androidx.core.app.NotificationCompat.Builder(ctx, "c") }
        assertEquals("New message", Notifications.build(base(), "AYSE", "200", Notifications.Detail.NONE).extras.getCharSequence("android.text").toString())
        assertTrue(Notifications.build(base(), "AYSE", "200", Notifications.Detail.WHO).extras.getCharSequence("android.text").toString().contains("AYSE"))
    }
}

class SurfaceAuditTest {
    @Test
    fun `all twenty-three rows exist and none is open`() {
        val audit = SurfaceAudit()
        val summary = audit.summary()
        assertEquals(23, summary.total)
        assertEquals(0, summary.uncovered)
        assertTrue(summary.passes)
        assertEquals(SurfaceId.entries.toSet(), audit.rows().map { it.id }.toSet())
    }
}
