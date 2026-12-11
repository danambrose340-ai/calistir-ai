package ai.calistir.core.crypto

import ai.calistir.core.common.zeroize

/** Where the key-encryption key physically lives. SOFTWARE is the fallback. */
enum class KeyTier { STRONGBOX, TEE, SOFTWARE }

data class KeyAvailability(val available: Boolean, val tier: KeyTier?, val reason: String? = null)

data class KeyConfig(
    val userAuthRequired: Boolean = true,
    val invalidatedByEnrollment: Boolean = true,
    val preferStrongBox: Boolean = true,
)

data class KeyHandle(
    val alias: String,
    val tier: KeyTier,
    val userAuthRequired: Boolean,
    val invalidatedByEnrollment: Boolean,
)

data class KeyAttestation(val chainPem: List<String>, val verifiedAtMillis: Long)

/**
 * Owns the KEK. Contracts:
 * - [provision] is idempotent per alias; a StrongBox request that cannot be
 *   met downgrades to TEE and says so through the returned handle tier.
 * - wrap/unwrap are authenticated (AES-GCM or XChaCha20-Poly1305) and bind
 *   the caller's AAD.
 * - [rotate] keeps the old key importable until the caller re-wraps.
 */
interface KeyProvider {
    suspend fun availability(): KeyAvailability
    suspend fun provision(config: KeyConfig): KeyHandle
    suspend fun wrap(plain: ByteArray, aad: ByteArray): ByteArray
    suspend fun unwrap(wrapped: ByteArray, aad: ByteArray): ByteArray
    suspend fun rotate(): KeyHandle
    suspend fun attestation(): KeyAttestation?
    suspend fun destroy()
}

/**
 * Software KEK: Argon2id over the passphrase. Used on devices without a
 * keystore and in JVM tests.
 */
class SoftwareKeyProvider(
    private val engine: CryptoEngine,
    private val passphrase: CharArray,
    private val params: KdfParams = KdfParams.Production,
) : KeyProvider {
    private var kek: ByteArray? = null
    private val previous = mutableListOf<ByteArray>()
    private var salt: ByteArray? = null
    private var handle: KeyHandle? = null

    override suspend fun availability(): KeyAvailability =
        KeyAvailability(available = true, tier = KeyTier.SOFTWARE, reason = "software KEK")

    override suspend fun provision(config: KeyConfig): KeyHandle {
        if (kek == null) {
            val freshSalt = engine.salt()
            salt = freshSalt
            kek = engine.deriveKek(passphrase, freshSalt, params)
        }
        return KeyHandle(ALIAS, KeyTier.SOFTWARE, config.userAuthRequired, config.invalidatedByEnrollment)
            .also { handle = it }
    }

    override suspend fun wrap(plain: ByteArray, aad: ByteArray): ByteArray =
        engine.seal(key(), aad, plain)

    override suspend fun unwrap(wrapped: ByteArray, aad: ByteArray): ByteArray {
        val candidates = listOfNotNull(kek) + previous
        var last: Exception? = null
        candidates.forEach { candidate ->
            try {
                return engine.open(candidate, aad, wrapped)
            } catch (failure: CryptoException) {
                last = failure
            }
        }
        throw CryptoException("unwrap failed", last)
    }

    override suspend fun rotate(): KeyHandle {
        kek?.let { previous += it }
        val freshSalt = engine.salt()
        salt = freshSalt
        kek = engine.deriveKek(passphrase, freshSalt, params)
        return checkNotNull(handle) { "provision() first" }
    }

    override suspend fun attestation(): KeyAttestation? = null

    override suspend fun destroy() {
        kek?.zeroize()
        previous.forEach { it.zeroize() }
        previous.clear()
        kek = null
        salt?.zeroize()
        salt = null
        handle = null
    }

    private fun key(): ByteArray = checkNotNull(kek) { "provision() first" }

    companion object {
        const val ALIAS = "calistir.kek.software.v1"
    }
}
