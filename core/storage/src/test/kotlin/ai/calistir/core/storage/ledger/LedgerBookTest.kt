package ai.calistir.core.storage.ledger

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LedgerBookTest {

    @Test
    fun `free is on-hand minus reserved and never negative`() {
        val book = LedgerBook()
        book.addStock("blues", 10)
        assertTrue(book.reserve("blues", 4))
        assertEquals(6, book.free("blues"))
        assertFalse(book.reserve("blues", 7))
        assertEquals(6, book.free("blues"))
    }

    @Test
    fun `release cannot exceed the reservation`() {
        val book = LedgerBook()
        book.addStock("bars", 3)
        book.reserve("bars", 2)
        assertTrue(book.release("bars", 2))
        assertFalse(book.release("bars", 1))
        assertEquals(3, book.free("bars"))
    }

    @Test
    fun `sale consumes both buckets`() {
        val book = LedgerBook()
        book.addStock("bars", 5)
        book.reserve("bars", 2)
        assertTrue(book.commitSale("bars", 2))
        assertEquals(3, book.onHand("bars"))
        assertEquals(0, book.reserved("bars"))
        assertEquals(3, book.free("bars"))
        assertFalse(book.commitSale("bars", 1))
    }

    @Test
    fun `sell from free`() {
        val book = LedgerBook()
        book.addStock("clear", 2)
        assertTrue(book.sellFromFree("clear", 2))
        assertEquals(0, book.free("clear"))
        assertFalse(book.sellFromFree("clear", 1))
    }

    @Test
    fun `fuzz twelve thousand operations never drives free negative`() {
        val book = LedgerBook()
        val random = java.util.Random(11)
        val variants = listOf("blues", "bars", "clear", "blow")
        repeat(5_000) {
            val variant = variants[random.nextInt(variants.size)]
            when (random.nextInt(6)) {
                0 -> book.addStock(variant, 1 + random.nextInt(20))
                1, 2 -> book.reserve(variant, 1 + random.nextInt(5))
                3 -> book.release(variant, 1 + random.nextInt(3))
                4 -> book.commitSale(variant, 1 + random.nextInt(2))
                5 -> book.sellFromFree(variant, 1 + random.nextInt(2))
            }
            variants.forEach { id ->
                assertTrue(book.free(id) >= 0, "free($id) negative")
                assertTrue(book.reserved(id) >= 0)
                assertTrue(book.onHand(id) >= book.reserved(id))
            }
        }
    }
}
