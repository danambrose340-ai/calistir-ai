package ai.calistir.core.crypto

/** Where the key-encryption key physically lives. */
enum class KeyTier { STRONGBOX, TEE, SOFTWARE }

data class KeyAvailability(val available: Boolean, val tier: KeyTier?, val reason: String? = null)

/**
 * Alias-based handle. The alias is not secret; the key never leaves the
 * keystore.
 */
data class KeyHandle(
    val alias: String,
    val tier: KeyTier,
    val userAuthRequired: Boolean,
    val invalidatedByEnrollment: Boolean,
)

/** DER/PEM attestation chain, unparsed. */
data class KeyAttestation(val chainPem: List<String>, val verifiedAtMillis: Long)

/**
 * Owns the KEK. Contracts:
 * - provision() is idempotent per alias and never returns a SOFTWARE key
 *   silently when [KeyTier.STRONGBOX] was asked for unless told.
 * - wrap/unwrap use AES-GCM; the IV prepends the ciphertext.
 * - rotate() re-wraps the DEK and keeps the previous key importable until
 *   the caller confirms.
 */
interface KeyProvider {
    val tier: KeyTier
    suspend fun availability(): KeyAvailability
    suspend fun provision(userAuthRequired: Boolean, invalidatedByEnrollment: Boolean): KeyHandle
    suspend fun wrapDek(dek: ByteArray): ByteArray
    suspend fun unwrapDek(wrapped: ByteArray): ByteArray
    suspend fun rotate(): KeyHandle
    suspend fun attestation(): KeyAttestation?
    suspend fun destroy()
}

/**
 * Phase-0 placeholder: XOR with a fixed pad, NOT authenticated. Replaced by
 * the Rust/keystore implementation in phase 1; the interface is what matters
 * here.
 */
class PassThroughKeyProvider : KeyProvider {
    override var tier: KeyTier = KeyTier.SOFTWARE
        private set
    private var handle: KeyHandle? = null
    private var pad = ByteArray(32) { (it * 7 + 13).toByte() }

    override suspend fun availability(): KeyAvailability =
        KeyAvailability(available = true, tier = tier, reason = "phase-0 placeholder")

    override suspend fun provision(userAuthRequired: Boolean, invalidatedByEnrollment: Boolean): KeyHandle {
        val created = KeyHandle("kek_phase0", tier, userAuthRequired, invalidatedByEnrollment)
        handle = created
        return created
    }

    override suspend fun wrapDek(dek: ByteArray): ByteArray =
        ByteArray(dek.size) { i -> (dek[i].toInt() xor pad[i % pad.size].toInt()).toByte() }

    override suspend fun unwrapDek(wrapped: ByteArray): ByteArray =
        ByteArray(wrapped.size) { i -> (wrapped[i].toInt() xor pad[i % pad.size].toInt()).toByte() }

    override suspend fun rotate(): KeyHandle {
        pad = pad.reversedArray()
        return checkNotNull(handle) { "provision() first" }
    }

    override suspend fun attestation(): KeyAttestation? = null

    override suspend fun destroy() {
        fill(0)
        handle = null
    }

    private fun fill(value: Byte) {
        java.util.Arrays.fill(pad, value)
    }
}
