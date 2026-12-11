package ai.calistir.feature.onboarding

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

data class SignedConfig(val payload: String, val mac: String)

/**
 * Remote config for slang/defaults. Signed payloads only; a bad MAC leaves the
 * current config untouched.
 */
class ConfigPush(private val key: ByteArray) {

    fun sign(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key, "HmacSHA256"))
        return mac.doFinal(payload.toByteArray()).joinToString("") { "%02x".format(it) }
    }

    fun accept(push: SignedConfig, current: Map<String, String>, apply: (Map<String, String>) -> Unit): Boolean {
        if (push.mac != sign(push.payload)) return false
        val patch = push.payload.split(';').mapNotNull { pair ->
            val split = pair.split('=', limit = 2)
            if (split.size == 2) split[0] to split[1] else null
        }.toMap()
        apply(current + patch)
        return true
    }
}
