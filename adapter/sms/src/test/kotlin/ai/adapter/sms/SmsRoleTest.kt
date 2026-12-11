package ai.adapter.sms

import android.app.role.RoleManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertFalse
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class SmsRoleTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `role is not held by default`() {
        assertFalse(SmsRole.isHoldRole(context))
        val manager = context.getSystemService(RoleManager::class.java)
        org.robolectric.Shadows.shadowOf(manager).addHeldRole(RoleManager.ROLE_SMS)
        org.junit.Assert.assertTrue(SmsRole.isHoldRole(context))
    }
}
