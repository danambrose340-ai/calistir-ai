package ai.calistir.engine.reply

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class OrderParserTest {
    private val aliases = mapOf(
        "blues" to listOf("pills-unit"),
        "bar" to listOf("xans-bar"),
        "bars" to listOf("xans-bar"),
        "clear" to listOf("meth-g"),
        "g" to listOf("fetty-g", "coke-g", "meth-g"),
        "white girl" to listOf("coke-g"),
        "clear g" to listOf("meth-g"),
    )
    private val parser = OrderParser { aliases[it].orEmpty() }

    @Test
    fun `multi item order parses`() {
        val result = assertIs<ParseResult.Parsed>(parser.parse("2 blues and a g of clear"))
        assertEquals(listOf("pills-unit" to 2.0, "meth-g" to 1.0), result.lines.map { it.variantId to it.quantity })
    }

    @Test
    fun `two word alias prefers the longest match`() {
        val result = assertIs<ParseResult.Parsed>(parser.parse("1 white girl"))
        assertEquals("coke-g", result.lines.single().variantId)
    }

    @Test
    fun `half is a quantity`() {
        val result = assertIs<ParseResult.Parsed>(parser.parse("half a bar"))
        assertEquals(0.5, result.lines.single().quantity)
    }

    @Test
    fun `alias collision goes to the deck with a reason`() {
        val result = assertIs<ParseResult.NeedsDeck>(parser.parse("3 g"))
        assertTrue(result.reasons.single().startsWith("ambiguous"))
        assertTrue(result.lines.isEmpty())
    }

    @Test
    fun `unknown product goes to the deck`() {
        val result = assertIs<ParseResult.NeedsDeck>(parser.parse("2 unicorns"))
        assertTrue(result.reasons.single().startsWith("unknown"))
    }

    @Test
    fun `empty text needs the deck`() {
        assertIs<ParseResult.NeedsDeck>(parser.parse("  "))
    }

    @Test
    fun `valid lines survive next to a bad one`() {
        val result = assertIs<ParseResult.NeedsDeck>(parser.parse("2 blues and 1 unicorn"))
        assertEquals(1, result.lines.size)
        assertEquals(1, result.reasons.size)
    }

    @Test
    fun `x prefix and commas work`() {
        val result = assertIs<ParseResult.Parsed>(parser.parse("x2 blues, 1 bar"))
        assertEquals(2.0, result.lines[0].quantity)
        assertEquals(2, result.lines.size)
    }
}
