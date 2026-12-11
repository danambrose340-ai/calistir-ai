package ai.calistir.core.crypto

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class BlindIndexerTest {
    private val indexer = BlindIndexer(ByteArray(32) { 3 })

    @Test
    fun `index is 32 lowercase hex and stable`() {
        val index = indexer.index("+90 (532) 111 22 33")
        assertEquals(32, index.length)
        assertEquals(index, indexer.index("+905321112233"))
        assert(index.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `different numbers and keys differ`() {
        assertNotEquals(indexer.index("+905321112233"), indexer.index("+905321112244"))
        assertNotEquals(indexer.index("+905321112233"), BlindIndexer(ByteArray(32) { 4 }).index("+905321112233"))
    }

    @Test
    fun `normalisation folds unicode digits and punctuation`() {
        assertEquals("+905321112233", indexer.normalise("＋90 532-111-22-33"))
        assertEquals("05551112233", indexer.normalise("0555 111 22 33"))
    }

    @Test
    fun `short key rejected`() {
        assertFailsWith<IllegalArgumentException> { BlindIndexer(ByteArray(8)) }
    }

    @Test
    fun `raw number is not recoverable from the index`() {
        val index = indexer.index("+905321112233")
        assertEquals(false, index.contains("5321"))
    }
}
