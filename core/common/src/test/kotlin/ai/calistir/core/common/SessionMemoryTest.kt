package ai.calistir.core.common

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionMemoryTest {
    @Test
    fun `values are stored by reference and wiped in place`() {
        val memory = SessionMemory()
        val value = byteArrayOf(1, 2, 3)
        memory.put("dek", value)
        assertContentEquals(byteArrayOf(1, 2, 3), memory.get("dek"))
        memory.wipe("dek")
        assertNull(memory.get("dek"))
        assertTrue(value.all { it == 0.toByte() }, "caller copy must be zeroed")
    }

    @Test
    fun `replacing a key wipes the previous value`() {
        val memory = SessionMemory()
        val first = byteArrayOf(9, 9)
        memory.put("k", first)
        memory.put("k", byteArrayOf(1))
        assertTrue(first.all { it == 0.toByte() })
        assertEquals(1, memory.size)
    }

    @Test
    fun `wipeAll clears and zeroes everything`() {
        val memory = SessionMemory()
        val first = byteArrayOf(1)
        val second = byteArrayOf(2)
        memory.put("a", first)
        memory.put("b", second)
        memory.wipeAll()
        assertFalse(memory.contains("a"))
        assertEquals(0, memory.size)
        assertTrue(first.all { it == 0.toByte() } && second.all { it == 0.toByte() })
    }
}
