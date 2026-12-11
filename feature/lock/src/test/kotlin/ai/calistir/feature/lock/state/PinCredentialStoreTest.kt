package ai.calistir.feature.lock.state

import ai.calistir.core.crypto.CryptoEngine
import ai.calistir.core.crypto.KdfParams
import ai.calistir.feature.lock.credential.PinCredentialStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PinCredentialStoreTest {
    private val backing = mutableMapOf<String, String>()
    private val store = PinCredentialStore(
        CryptoEngine(),
        KdfParams.Test,
        load = { backing[it] },
        save = { key, value -> backing[key] = value },
    )

    @Test
    fun `each role verifies to itself and nothing else`() {
        store.set(PinRole.Real, "1111")
        store.set(PinRole.Decoy, "2222")
        store.set(PinRole.Duress, "9999")
        val verifier = store.verifier()
        assertEquals(PinVerdict.Matched(PinRole.Real), verifier.verify("1111"))
        assertEquals(PinVerdict.Matched(PinRole.Decoy), verifier.verify("2222"))
        assertEquals(PinVerdict.Matched(PinRole.Duress), verifier.verify("9999"))
        assertEquals(PinVerdict.Wrong, verifier.verify("0000"))
    }

    @Test
    fun `stored value is not the pin and differs per role`() {
        store.set(PinRole.Real, "1111")
        store.set(PinRole.Decoy, "1111")
        assertEquals(2, backing.size)
        backing.values.forEach { assert(!it.contains("1111")) }
        assertEquals(2, backing.values.toSet().size, "same pin must not produce the same hash")
    }

    @Test
    fun `real wins a collision`() {
        store.set(PinRole.Real, "1234")
        store.set(PinRole.Decoy, "1234")
        assertEquals(PinVerdict.Matched(PinRole.Real), store.verifier().verify("1234"))
    }

    @Test
    fun `missing role is simply wrong`() {
        store.set(PinRole.Real, "1111")
        assertEquals(PinVerdict.Wrong, store.verifier().verify("2222"))
    }

    @Test
    fun `length limits`() {
        assertFailsWith<IllegalArgumentException> { store.set(PinRole.Real, "123") }
        assertFailsWith<IllegalArgumentException> { store.set(PinRole.Real, "1234567890123") }
    }
}
