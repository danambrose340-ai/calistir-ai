package ai.calistir.core.storage

import ai.calistir.core.crypto.CryptoEngine
import android.content.SharedPreferences
import android.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * SharedPreferences where the key is an HMAC of the logical name and the value
 * is sealed. A prefs dump shows opaque keys and ciphertext only.
 */
class HashedPrefs(
    private val prefs: SharedPreferences,
    private val hmacKey: ByteArray,
    private val engine: CryptoEngine,
) {
    fun put(logical: String, value: String) {
        val sealed = engine.seal(hmacKey, aad(logical), value.toByteArray(Charsets.UTF_8))
        prefs.edit().putString(hashed(logical), Base64.encodeToString(sealed, Base64.NO_WRAP)).apply()
    }

    fun get(logical: String): String? {
        val raw = prefs.getString(hashed(logical), null) ?: return null
        val sealed = Base64.decode(raw, Base64.NO_WRAP)
        return String(engine.open(hmacKey, aad(logical), sealed), Charsets.UTF_8)
    }

    fun remove(logical: String) {
        prefs.edit().remove(hashed(logical)).apply()
    }

    /** Raw on-disk value, for the leak report and tests. */
    fun raw(logical: String): String? = prefs.getString(hashed(logical), null)

    fun clear() {
        prefs.edit().clear().apply()
    }

    /** Exposed for the leak report: the on-disk key for a logical name. */
    fun hashed(logical: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(hmacKey, "HmacSHA256"))
        return mac.doFinal(logical.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }

    private fun aad(logical: String) = "pref:$logical".toByteArray(Charsets.UTF_8)
}
