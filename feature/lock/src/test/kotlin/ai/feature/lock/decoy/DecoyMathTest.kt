package ai.feature.lock.decoy

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DecoyMathTest {

    private fun value(result: MathResult): String =
        DecoyMath.format((result as MathResult.Value).value)

    @Test
    fun `multiplication binds tighter than addition`() {
        assertEquals("14", value(DecoyMath.evaluate(listOf("2", "+", "3", "×", "4"))))
    }

    @Test
    fun `division binds tighter than subtraction`() {
        assertEquals("7", value(DecoyMath.evaluate(listOf("10", "−", "6", "÷", "2"))))
    }

    @Test
    fun `left to right within a precedence level`() {
        assertEquals("4", value(DecoyMath.evaluate(listOf("8", "÷", "2", "÷", "1"))))
        assertEquals("1", value(DecoyMath.evaluate(listOf("5", "−", "2", "−", "2"))))
    }

    @Test
    fun `decimals are exact`() {
        assertEquals("0.3", value(DecoyMath.evaluate(listOf("0.1", "+", "0.2"))))
    }

    @Test
    fun `division by zero is an error state`() {
        assertEquals(MathResult.DivByZero, DecoyMath.evaluate(listOf("5", "÷", "0")))
    }

    @Test
    fun `percent divides by one hundred`() {
        assertEquals("0.5", DecoyMath.percent("50"))
        assertEquals("0.125", DecoyMath.percent("12.5"))
    }

    @Test
    fun `negative entries parse`() {
        assertEquals("-3", value(DecoyMath.evaluate(listOf("-5", "+", "2"))))
    }

    @Test
    fun `long results overflow`() {
        val big = "999999999999"
        val result = DecoyMath.evaluate(listOf(big, "×", big))
        assertEquals(MathResult.Overflow, result)
    }

    @Test
    fun `format strips trailing zeros`() {
        assertEquals("5", DecoyMath.format(BigDecimal("5.000")))
        assertEquals("5.25", DecoyMath.format(BigDecimal("5.250")))
    }

    @Test
    fun `single value evaluates to itself`() {
        assertEquals("42", value(DecoyMath.evaluate(listOf("42"))))
        assertTrue(DecoyMath.evaluate(listOf("42")) is MathResult.Value)
    }
}
