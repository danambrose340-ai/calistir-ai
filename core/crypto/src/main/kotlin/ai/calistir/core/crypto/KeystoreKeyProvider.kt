package ai.calistir.core.crypto

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Hardware KEK. StrongBox when the device can, TEE otherwise. The KEK is
 * auth-gated and dies when biometric enrollment changes.
 */
class KeystoreKeyProvider(
    private val availabilityOverride: KeyAvailability? = null,
) : KeyProvider {

    private var version = 1
    private var current: KeyHandle? = null

    private val store: KeyStore = KeyStore.getInstance(PROVIDER).apply { load(null) }

    override suspend fun availability(): KeyAvailability {
        if (availabilityOverride != null) return availabilityOverride
        return runCatching {
            val probe = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER).run {
                init(
                    KeyGenParameterSpec.Builder("calistir.probe", KeyProperties.PURPOSE_ENCRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                        .build(),
                )
                generateKey()
            }
            store.deleteEntry("calistir.probe")
            checkNotNull(probe)
            KeyAvailability(true, KeyTier.TEE)
        }.getOrElse { KeyAvailability(false, null, it.message ?: it::class.simpleName) }
    }

    override suspend fun provision(config: KeyConfig): KeyHandle {
        val alias = alias(version)
        if (store.containsAlias(alias)) return KeyHandle(alias, tierOf(alias), config.userAuthRequired, config.invalidatedByEnrollment)
        val wantStrongBox = config.preferStrongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
        val tier = if (wantStrongBox) {
            runCatching { generate(alias, config, strongBox = true) }.fold(
                onSuccess = { KeyTier.STRONGBOX },
                onFailure = { failure ->
                    if (failure is StrongBoxUnavailableException) {
                        generate(alias, config, strongBox = false)
                        KeyTier.TEE
                    } else {
                        throw failure
                    }
                },
            )
        } else {
            generate(alias, config, strongBox = false)
            KeyTier.TEE
        }
        return KeyHandle(alias, tier, config.userAuthRequired, config.invalidatedByEnrollment).also { current = it }
    }

    override suspend fun wrap(plain: ByteArray, aad: ByteArray): ByteArray {
        val key = keyForCurrent()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        cipher.updateAAD(aad)
        val body = cipher.doFinal(plain)
        return cipher.iv + body
    }

    override suspend fun unwrap(wrapped: ByteArray, aad: ByteArray): ByteArray {
        if (wrapped.size <= IV_LEN) throw CryptoException("short wrapped blob")
        val iv = wrapped.copyOfRange(0, IV_LEN)
        val body = wrapped.copyOfRange(IV_LEN, wrapped.size)
        // Try current, then older rotations before failing.
        var last: Exception? = null
        for (candidate in version downTo 1) {
            try {
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, store.getKey(alias(candidate), null), GCMParameterSpec(TAG_BITS, iv))
                cipher.updateAAD(aad)
                return cipher.doFinal(body)
            } catch (failure: Exception) {
                last = failure
            }
        }
        throw CryptoException("unwrap failed", last)
    }

    override suspend fun rotate(): KeyHandle {
        val previous = checkNotNull(current) { "provision() first" }
        version += 1
        current = null
        return provision(KeyConfig(previous.userAuthRequired, previous.invalidatedByEnrollment, true))
    }

    override suspend fun attestation(): KeyAttestation? {
        val alias = current?.alias ?: return null
        val chain = store.getCertificateChain(alias) ?: return null
        val pem = chain.map { cert ->
            "-----BEGIN CERTIFICATE-----\n" +
                Base64.getMimeEncoder(64, "\n".toByteArray()).encodeToString(cert.encoded) +
                "\n-----END CERTIFICATE-----"
        }
        return KeyAttestation(pem, System.currentTimeMillis())
    }

    override suspend fun destroy() {
        for (candidate in 1..version) {
            runCatching { store.deleteEntry(alias(candidate)) }
        }
        current = null
    }

    private fun keyForCurrent(): SecretKey {
        val handle = checkNotNull(current) { "provision() first" }
        return store.getKey(handle.alias, null) as SecretKey
    }

    private fun tierOf(alias: String): KeyTier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) KeyTier.TEE else KeyTier.TEE

    private fun generate(alias: String, config: KeyConfig, strongBox: Boolean) {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setUserAuthenticationRequired(config.userAuthRequired)
            .setInvalidatedByBiometricEnrollment(config.invalidatedByEnrollment)
            .apply {
                if (config.userAuthRequired) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
                    } else {
                        @Suppress("DEPRECATION")
                        setUserAuthenticationValidityDurationSeconds(-1)
                    }
                }
                if (strongBox) setIsStrongBoxBacked(true)
            }
            .build()
        generator.init(spec)
        generator.generateKey()
    }

    private fun alias(version: Int) = "calistir.kek.keystore.v$version"

    companion object {
        private const val PROVIDER = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_LEN = 12
        private const val TAG_BITS = 128
    }
}
