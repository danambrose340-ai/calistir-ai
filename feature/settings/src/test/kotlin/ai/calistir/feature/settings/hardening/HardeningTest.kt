package ai.calistir.feature.settings.hardening

import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

class FailureModesTest {
    @Test
    fun `every failure has a readable line`() {
        assertEquals(Failure.entries.size, FailureModes.all().size)
        FailureModes.all().forEach {
            assertTrue(it.message.isNotBlank())
            assertTrue(it.message.length <= 70)
        }
    }
}

class BatteryBudgetTest {
    @Test
    fun `budget and thermal guard`() {
        val budget = BatteryBudget()
        budget.sample(0, 100)
        budget.sample(3_600_000, 96)
        assertTrue(budget.withinBudget())
        val heavy = BatteryBudget()
        heavy.sample(0, 100)
        heavy.sample(3_600_000, 90)
        assertTrue(heavy.suggestThermalGuard())
    }
}

class CertPinsTest {
    private val pins = CertPins(mapOf("relay.example" to setOf("abc")))

    @Test
    fun `unknown host is unpinned`() {
        assertTrue(pins.matches("other", ByteArray(1)))
        assertFalse(pins.matches("relay.example", ByteArray(1)))
    }

    @Test
    fun `matching spki passes`() {
        val key = "k".toByteArray()
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(key)
        val pin = java.util.Base64.getEncoder().encodeToString(digest)
        assertTrue(CertPins(mapOf("relay" to setOf(pin))).matches("relay", key))
    }
}

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class ExifStripperTest {
    @Test
    fun `re-encode drops exif block`() {
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(0xFF112233.toInt())
        assertTrue(ExifStripper.strippedOf(bitmap))
        assertTrue(ExifStripper.strip(bitmap).isNotEmpty())
        bitmap.recycle()
        ApplicationProvider.getApplicationContext<android.content.Context>()
    }
}
