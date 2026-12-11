package ai.calistir.feature.lock.credential

import ai.calistir.core.crypto.CryptoEngine
import ai.calistir.core.crypto.KdfParams
import ai.calistir.feature.lock.state.PinRole
import ai.calistir.feature.lock.state.PinVerdict
import java.security.MessageDigest
import java.util.Base64

fun interface PinVerifier {
    fun verify(pin: String): PinVerdict
}

/**
 * Three credentials, each an Argon2id hash over its own salt. Stored as
 * salt+hash base64 outside the vault, because the vault needs the PIN.
 * Comparison is constant-time.
 */
class PinCredentialStore(
    private val engine: CryptoEngine,
    private val params: KdfParams = KdfParams.Production,
    private val load: (String) -> String? = { null },
    private val save: (String, String) -> Unit = { _, _ -> },
) {
    fun set(role: PinRole, pin: String) {
        require(pin.length in MIN_LEN..MAX_LEN) { "pin length" }
        val salt = engine.salt()
        val hash = engine.deriveKek(pin.toCharArray(), salt, params)
        save(key(role), Base64.getEncoder().encodeToString(salt + hash))
    }

    fun verifier(): PinVerifier = PinVerifier { pin ->
        val match = ORDER.firstNotNullOfOrNull { role ->
            role.takeIf { matches(key(role), pin) }
        }
        if (match == null) PinVerdict.Wrong else PinVerdict.Matched(match)
    }

    private fun matches(storageKey: String, pin: String): Boolean {
        val raw = load(storageKey) ?: return false
        val bytes = Base64.getDecoder().decode(raw)
        if (bytes.size <= CryptoEngine.SALT_LEN) return false
        val salt = bytes.copyOfRange(0, CryptoEngine.SALT_LEN)
        val expected = bytes.copyOfRange(CryptoEngine.SALT_LEN, bytes.size)
        val actual = engine.deriveKek(pin.toCharArray(), salt, params)
        return MessageDigest.isEqual(expected, actual)
    }

    private fun key(role: PinRole) = when (role) {
        PinRole.Real -> "pin.real"
        PinRole.Decoy -> "pin.decoy"
        PinRole.Duress -> "pin.duress"
    }

    companion object {
        const val MIN_LEN = 4
        const val MAX_LEN = 12

        /** Real first: a collision opens the real volume, never the decoy. */
        val ORDER: List<PinRole> = listOf(PinRole.Real, PinRole.Duress, PinRole.Decoy)
    }
}
