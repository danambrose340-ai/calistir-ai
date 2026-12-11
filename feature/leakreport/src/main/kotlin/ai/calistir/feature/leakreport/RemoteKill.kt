package ai.calistir.feature.leakreport

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class KillPush(val installId: String, val nonce: String, val issuedAt: Long, val mac: String)

/**
 * Opaque relay kill. The push carries no plaintext; the MAC binds install,
 * nonce and time. Replay window is one hour.
 */
class RemoteKill(private val key: ByteArray, private val clock: () -> Long = System::currentTimeMillis) {

    fun mac(installId: String, nonce: String, issuedAt: Long): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal("$installId|$nonce|$issuedAt".toByteArray()).joinToString("") { "%02x".format(it) }
    }

    fun verify(push: KillPush): Boolean {
        if (kotlin.math.abs(clock() - push.issuedAt) > REPLAY_WINDOW_MS) return false
        val expected = mac(push.installId, push.nonce, push.issuedAt)
        return java.security.MessageDigest.isEqual(expected.toByteArray(), push.mac.toByteArray())
    }

    companion object {
        const val REPLAY_WINDOW_MS = 60 * 60 * 1000L
    }
}
