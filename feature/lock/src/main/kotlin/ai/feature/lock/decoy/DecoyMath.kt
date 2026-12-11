package ai.feature.lock.decoy

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Result of one expression evaluation. */
sealed interface MathResult {
    data class Value(val value: BigDecimal) : MathResult
    data object DivByZero : MathResult
    data object Overflow : MathResult
}

/**
 * Calculator precedence without a stack machine: multiply/divide pass, then
 * add/subtract pass. Values are BigDecimal so 0.1 + 0.2 is 0.3, not 0.30004.
 */
object DecoyMath {

    private val context = MathContext(16, RoundingMode.HALF_UP)
    private val maxDigits = 12

    fun evaluate(tokens: List<String>): MathResult {
        if (tokens.isEmpty()) return MathResult.Value(BigDecimal.ZERO)
        val pass = mutableListOf<String>()
        var index = 0
        while (index < tokens.size) {
            val token = tokens[index]
            if ((token == "×" || token == "÷") && pass.isNotEmpty() && index + 1 < tokens.size) {
                val left = pass.removeAt(pass.lastIndex).toDecimal() ?: return MathResult.Overflow
                val right = tokens[index + 1].toDecimal() ?: return MathResult.Overflow
                if (token == "÷" && right.compareTo(BigDecimal.ZERO) == 0) return MathResult.DivByZero
                val folded = if (token == "×") left.multiply(right, context) else left.divide(right, context)
                pass += folded.stripTrailingZeros().toPlainString()
                index += 2
            } else {
                pass += token
                index++
            }
        }
        var acc = pass.firstOrNull()?.toDecimal() ?: return MathResult.Overflow
        var i = 1
        while (i + 1 < pass.size) {
            val op = pass[i]
            val rhs = pass.getOrNull(i + 1)?.toDecimal() ?: return MathResult.Overflow
            acc = if (op == "+") acc.add(rhs, context) else acc.subtract(rhs, context)
            i += 2
        }
        return if (acc.precision() > maxDigits) MathResult.Overflow else MathResult.Value(acc)
    }

    /** Percent applies immediately to the entry. */
    fun percent(entry: String): String = (
        entry.toDecimal()?.divide(BigDecimal(100), context) ?: BigDecimal.ZERO
        ).stripTrailingZeros().toPlainString()

    fun format(value: BigDecimal): String {
        val stripped = value.stripTrailingZeros()
        return if (stripped.scale() <= 0) stripped.toBigInteger().toString() else stripped.toPlainString()
    }

    private fun String.toDecimal(): BigDecimal? =
        runCatching { BigDecimal(this) }.getOrNull()
}
