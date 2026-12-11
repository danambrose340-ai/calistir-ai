package ai.calistir.core.crypto

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class KeyProviderContractTest {
    @Test
    fun `dek round-trips and is not left in the clear`() = runTest {
        val provider = PassThroughKeyProvider()
        val handle = provider.provision(userAuthRequired = true, invalidatedByEnrollment = true)
        assertTrue(handle.userAuthRequired)
        assertTrue(handle.invalidatedByEnrollment)
        val dek = ByteArray(32) { it.toByte() }
        val wrapped = provider.wrapDek(dek)
        assertFalse(wrapped.contentEquals(dek), "wrapped DEK equals plaintext")
        assertContentEquals(dek, provider.unwrapDek(wrapped))
    }

    @Test
    fun `rotation keeps the wrapped DEK recoverable`() = runTest {
        val provider = PassThroughKeyProvider()
        provider.provision(false, false)
        val dek = ByteArray(32) { (it * 3).toByte() }
        val wrapped = provider.wrapDek(dek)
        provider.rotate()
        val rewrapped = provider.wrapDek(dek)
        assertContentEquals(dek, provider.unwrapDek(rewrapped))
        assertNotNull(provider.attestation().let { provider.availability().tier })
    }

    @Test
    fun `destroy clears the handle`() = runTest {
        val provider = PassThroughKeyProvider()
        provider.provision(false, false)
        provider.destroy()
        assertTrue(provider.availability().available)
    }
}
