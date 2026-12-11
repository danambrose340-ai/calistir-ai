package ai.calistir.core.crypto

import ai.calistir.core.common.zeroize
import ai.calistir.core.crypto.jni.NativeCrypto
import ai.calistir.core.crypto.jni.RustCrypto
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class CryptoException(message: String, cause: Throwable? = null) : Exception(message, cause)

data class KdfParams(val memoryKib: Int, val iterations: Int, val parallelism: Int) {
    init {
        require(memoryKib >= 8) { "memoryKib" }
        require(iterations >= 1) { "iterations" }
        require(parallelism >= 1) { "parallelism" }
    }

    companion object {
        val Production = KdfParams(memoryKib = 256 * 1024, iterations = 4, parallelism = 4)
        val Test = KdfParams(memoryKib = 8 * 1024, iterations = 1, parallelism = 1)
    }
}

/**
 * XChaCha20-Poly1305 + Argon2id over the Rust core, plus per-record key
 * wrapping. Envelope v1: [0x01][wrappedKeyLength:2][wrappedKey][payload].
 */
class CryptoEngine(private val random: SecureRandom = SecureRandom()) {
    init {
        NativeCrypto.ensureLoaded()
    }

    fun deriveKek(passphrase: CharArray, salt: ByteArray, params: KdfParams = KdfParams.Production): ByteArray {
        require(salt.size >= SALT_LEN) { "salt must be >= $SALT_LEN bytes" }
        val utf8 = String(passphrase).toByteArray(Charsets.UTF_8)
        return try {
            RustCrypto.deriveKey(utf8, salt, params.memoryKib, params.iterations, params.parallelism)
                ?: throw CryptoException("kdf failed")
        } finally {
            utf8.zeroize()
        }
    }

    fun seal(key: ByteArray, aad: ByteArray, plaintext: ByteArray): ByteArray =
        RustCrypto.seal(key, aad, plaintext) ?: throw CryptoException("seal failed")

    fun open(key: ByteArray, aad: ByteArray, envelope: ByteArray): ByteArray =
        RustCrypto.open(key, aad, envelope) ?: throw CryptoException("open failed")

    /** Derives a record key from the DEK; deterministic per recordId. */
    fun recordKey(dek: ByteArray, recordId: String): ByteArray {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(dek, "HmacSHA256"))
        return mac.doFinal(recordId.toByteArray(Charsets.UTF_8))
    }

    /**
     * Seals a record under its own random key, then wraps that key under the
     * DEK with the record id as AAD. Rewrapping one record never touches the
     * others.
     */
    fun sealRecord(dek: ByteArray, recordId: String, plaintext: ByteArray): ByteArray {
        val recordKey = ByteArray(KEY_LEN).also(random::nextBytes)
        return try {
            val aad = recordId.toByteArray(Charsets.UTF_8)
            val wrapped = seal(dek, aad, recordKey)
            require(wrapped.size <= MAX_WRAPPED) { "wrapped key too long" }
            val payload = seal(recordKey, aad, plaintext)
            ByteArray(3 + wrapped.size + payload.size).also { out ->
                out[0] = ENVELOPE_V1
                out[1] = (wrapped.size ushr 8).toByte()
                out[2] = wrapped.size.toByte()
                wrapped.copyInto(out, 3)
                payload.copyInto(out, 3 + wrapped.size)
            }
        } finally {
            recordKey.zeroize()
        }
    }

    fun openRecord(dek: ByteArray, recordId: String, envelope: ByteArray): ByteArray {
        if (envelope.size < 4 || envelope[0] != ENVELOPE_V1) throw CryptoException("bad envelope")
        val aad = recordId.toByteArray(Charsets.UTF_8)
        val length = ((envelope[1].toInt() and 0xFF) shl 8) or (envelope[2].toInt() and 0xFF)
        val end = 3 + length
        if (end >= envelope.size) throw CryptoException("truncated envelope")
        val recordKey = open(dek, aad, envelope.copyOfRange(3, end))
        return try {
            open(recordKey, aad, envelope.copyOfRange(end, envelope.size))
        } finally {
            recordKey.zeroize()
        }
    }

    fun salt(): ByteArray = ByteArray(SALT_LEN).also(random::nextBytes)

    fun nonce(): ByteArray = ByteArray(NONCE_LEN).also(random::nextBytes)

    companion object {
        const val KEY_LEN = 32
        const val SALT_LEN = 16
        const val NONCE_LEN = 24
        private const val MAX_WRAPPED = 0xFFFF
        private const val ENVELOPE_V1: Byte = 1
    }
}
