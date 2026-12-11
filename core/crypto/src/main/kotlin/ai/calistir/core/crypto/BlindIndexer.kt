package ai.calistir.core.crypto

import ai.calistir.core.common.zeroize
import java.text.Normalizer
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * HMAC blind index for phone numbers. The number is normalised to E.164-ish
 * digits, HMACed with a per-install key, and truncated to 16 bytes so the
 * stored form is 32 hex chars and never reversible by an offline dictionary
 * without the key.
 */
class BlindIndexer(private val key: ByteArray) {
    init {
        require(key.size >= 16) { "blind index key too short" }
    }

    fun index(rawNumber: String): String {
        val normalised = normalise(rawNumber).toByteArray(Charsets.UTF_8)
        try {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(key, "HmacSHA256"))
            val digest = mac.doFinal(normalised)
            return digest.copyOf(TRUNCATED).joinToString("") { "%02x".format(it) }
        } finally {
            normalised.zeroize()
        }
    }

    /** Digits only, single leading +, unicode digits folded. */
    fun normalise(rawNumber: String): String {
        val folded = Normalizer.normalize(rawNumber, Normalizer.Form.NFKC)
        val digits = folded.filter { it in '0'..'9' }
        return if (folded.trimStart().startsWith("+")) "+$digits" else digits
    }

    companion object {
        const val TRUNCATED = 16
    }
}
