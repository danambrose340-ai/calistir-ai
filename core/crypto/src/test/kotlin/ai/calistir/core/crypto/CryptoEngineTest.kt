package ai.calistir.core.crypto

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class CryptoEngineTest {
    private val engine = CryptoEngine()
    private val key = ByteArray(32) { it.toByte() }

    @Test
    fun `kdf is deterministic and salt-sensitive`() {
        val salt = ByteArray(16) { 7 }
        val one = engine.deriveKek("1234".toCharArray(), salt, KdfParams.Test)
        val two = engine.deriveKek("1234".toCharArray(), salt, KdfParams.Test)
        val other = engine.deriveKek("1234".toCharArray(), ByteArray(16) { 8 }, KdfParams.Test)
        assertContentEquals(one, two)
        assertFalse(one.contentEquals(other))
        assertTrue(one.all { it != 0.toByte() })
    }

    @Test
    fun `kdf rejects short salts and bad params`() {
        assertFailsWith<IllegalArgumentException> { engine.deriveKek("x".toCharArray(), ByteArray(4), KdfParams.Test) }
        assertFailsWith<IllegalArgumentException> { KdfParams(1, 1, 1) }
    }

    @Test
    fun `seal hides plaintext and binds aad`() {
        val aad = "rec-1".toByteArray()
        val sealed = engine.seal(key, aad, "2 blues".toByteArray())
        assertFalse(String(sealed, 24, sealed.size - 24).contains("blues"))
        assertContentEquals("2 blues".toByteArray(), engine.open(key, aad, sealed))
        assertFailsWith<CryptoException> { engine.open(key, "rec-2".toByteArray(), sealed) }
    }

    @Test
    fun `record envelopes use distinct keys and reject crossover`() {
        val dek = ByteArray(32) { 3 }
        val one = engine.sealRecord(dek, "rec-1", "one".toByteArray())
        val two = engine.sealRecord(dek, "rec-2", "two".toByteArray())
        assertContentEquals("one".toByteArray(), engine.openRecord(dek, "rec-1", one))
        assertContentEquals("two".toByteArray(), engine.openRecord(dek, "rec-2", two))
        assertFailsWith<CryptoException> { engine.openRecord(dek, "rec-2", one) }
        assertFailsWith<CryptoException> { engine.openRecord(ByteArray(32) { 4 }, "rec-1", one) }
    }

    @Test
    fun `truncated and versionless envelopes fail`() {
        val dek = ByteArray(32) { 3 }
        val sealed = engine.sealRecord(dek, "r", "x".toByteArray())
        assertFailsWith<CryptoException> { engine.openRecord(dek, "r", sealed.copyOfRange(0, 2)) }
        val noVersion = sealed.copyOf().also { it[0] = 9 }
        assertFailsWith<CryptoException> { engine.openRecord(dek, "r", noVersion) }
    }
}

class KeyTreeDrillTest {
    private val engine = CryptoEngine()

    private fun provider() = SoftwareKeyProvider(engine, "1234".toCharArray(), KdfParams.Test)

    @Test
    fun `dek round-trips through the tree and lock wipes it`() = runTest {
        val tree = KeyTree(engine, provider())
        val created = tree.create(KeyConfig())
        val dek = tree.unlock(created.wrappedDek)
        assertContentEquals(dek, tree.requireDek())
        tree.lock()
        assertFalse(tree.isUnlocked)
    }

    @Test
    fun `rotation keeps the wrapped dek recoverable`() = runTest {
        val tree = KeyTree(engine, provider())
        val created = tree.create(KeyConfig())
        val dek = tree.unlock(created.wrappedDek).copyOf()
        val rotated = tree.rotate(created.wrappedDek)
        tree.lock()
        assertContentEquals(dek, tree.unlock(rotated))
    }

    @Test
    fun `key-loss drill reports the old blob unreadable`() = runTest {
        val tree = KeyTree(engine, provider())
        val created = tree.create(KeyConfig())
        assertTrue(tree.drillKeyLoss(created.wrappedDek))
    }

    @Test
    fun `software provider wraps with aad and rotation keeps old blobs`() = runTest {
        val provider = provider()
        provider.provision(KeyConfig())
        val aad = "aad".toByteArray()
        val sealed = provider.wrap("x".toByteArray(), aad)
        provider.rotate()
        assertContentEquals("x".toByteArray(), provider.unwrap(sealed, aad))
        assertFailsWith<CryptoException> { provider.unwrap(sealed, "other".toByteArray()) }
    }
}
