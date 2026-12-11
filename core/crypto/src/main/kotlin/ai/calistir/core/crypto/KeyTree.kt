package ai.calistir.core.crypto

import ai.calistir.core.common.zeroize

/**
 * DEK lifecycle. The DEK crosses this boundary only wrapped; [unlock] hands
 * it to the session and [lock] zeroes it.
 */
class KeyTree(private val engine: CryptoEngine, private val provider: KeyProvider) {

    data class Created(val wrappedDek: ByteArray, val handle: KeyHandle)

    private var dek: ByteArray? = null

    val isUnlocked: Boolean get() = dek != null

    suspend fun create(config: KeyConfig): Created {
        val handle = provider.provision(config)
        val fresh = ByteArray(CryptoEngine.KEY_LEN).also { java.security.SecureRandom().nextBytes(it) }
        try {
            return Created(provider.wrap(fresh, DEK_AAD), handle)
        } finally {
            fresh.zeroize()
        }
    }

    /** Wrapped DEK is re-wrapped on every rotation; the DEK itself is stable. */
    suspend fun rotate(wrappedDek: ByteArray): ByteArray {
        provider.rotate()
        val plain = provider.unwrap(wrappedDek, DEK_AAD)
        try {
            return provider.wrap(plain, DEK_AAD)
        } finally {
            plain.zeroize()
        }
    }

    suspend fun unlock(wrappedDek: ByteArray): ByteArray {
        val plain = provider.unwrap(wrappedDek, DEK_AAD)
        dek?.zeroize()
        dek = plain
        return plain
    }

    fun lock() {
        dek?.zeroize()
        dek = null
    }

    fun requireDek(): ByteArray = checkNotNull(dek) { "locked" }

    /** Key-loss drill: a new KEK cannot open the old wrapped DEK. */
    suspend fun drillKeyLoss(wrappedDek: ByteArray): Boolean = runCatching {
        provider.destroy()
        provider.provision(KeyConfig())
        provider.unwrap(wrappedDek, DEK_AAD)
    }.isFailure

    companion object {
        private val DEK_AAD = "calistir.dek.v1".toByteArray(Charsets.UTF_8)
    }
}
