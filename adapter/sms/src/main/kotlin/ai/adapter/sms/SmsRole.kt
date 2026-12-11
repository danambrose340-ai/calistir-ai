package ai.adapter.sms

import android.app.role.RoleManager
import android.content.Context

/** Native SMS requires the dialer role on API 29+. */
object SmsRole {
    fun isHoldRole(context: Context): Boolean =
        context.getSystemService(RoleManager::class.java)?.isRoleAvailable(RoleManager.ROLE_SMS) == true &&
            context.getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_SMS) == true

    fun requestIntent(context: Context): android.content.Intent? =
        context.getSystemService(RoleManager::class.java)
            ?.createRequestRoleIntent(RoleManager.ROLE_SMS)
}
