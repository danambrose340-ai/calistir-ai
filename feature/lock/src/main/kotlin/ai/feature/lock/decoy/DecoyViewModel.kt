package ai.feature.lock.decoy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.math.BigDecimal
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Calculator state machine. Entry rules are deliberately boring so a curious
 * thumb never finds a seam: every key does exactly what it says.
 */
class DecoyViewModel : ViewModel() {

    private val mutable = MutableStateFlow(DecoyState())
    val state: StateFlow<DecoyState> = mutable.asStateFlow()

    private val effects = Channel<DecoyEffect>(Channel.BUFFERED)
    val effectFlow = effects.receiveAsFlow()

    fun onKey(key: DecoyKey) {
        mutable.update { current ->
            val next = when (key) {
                in digits -> entry(current, key)
                DecoyKey.DOT -> dot(current)
                DecoyKey.ADD -> operator(current, "+")
                DecoyKey.SUB -> operator(current, "−")
                DecoyKey.MUL -> operator(current, "×")
                DecoyKey.DIV -> operator(current, "÷")
                DecoyKey.EQUALS -> equals(current)
                DecoyKey.CLEAR -> DecoyState(
                    memory = current.memory,
                    history = current.history,
                )
                DecoyKey.SIGN -> sign(current)
                DecoyKey.PERCENT -> current.copy(entry = DecoyMath.percent(current.entry), error = null)
                DecoyKey.MEMORY_CLEAR -> current.copy(memory = null)
                DecoyKey.MEMORY_RECALL -> current.copy(entry = current.memory ?: current.entry)
                DecoyKey.MEMORY_ADD -> memory(current, add = true)
                DecoyKey.MEMORY_SUB -> memory(current, add = false)
                else -> current
            }
            if (key == DecoyKey.EQUALS) next else next.copy(announcement = null)
        }
        mutable.value.error?.let { message ->
            viewModelScope.launch { effects.send(DecoyEffect.Error(message)) }
        }
    }

    /** Long-press on percent: the only hidden affordance. */
    fun onUnlock() {
        viewModelScope.launch { effects.send(DecoyEffect.Unlock) }
    }

    private fun entry(state: DecoyState, key: DecoyKey): DecoyState {
        val digit = key.ordinal
        val next = when {
            state.entry == "0" -> digit.toString()
            state.entry.replace("-", "").replace(".", "").length >= MAX_DIGITS -> return state
            else -> state.entry + digit
        }
        return state.copy(entry = next, error = null)
    }

    private fun dot(state: DecoyState): DecoyState =
        if (state.entry.contains(".")) state else state.copy(entry = state.entry + ".", error = null)

    private fun operator(state: DecoyState, symbol: String): DecoyState {
        if (state.entry == "0" && state.tokens.isEmpty()) return state.copy(tokens = listOf("0", symbol))
        val tokenList = if (state.tokens.lastOrNull() in OPERATORS) {
            state.tokens.dropLast(1) + symbol
        } else {
            state.tokens + state.entry + symbol
        }
        return state.copy(tokens = tokenList, entry = "0", error = null)
    }

    private fun equals(state: DecoyState): DecoyState {
        val tokens = state.tokens + state.entry
        if (tokens.size < 2) return state
        return when (val result = DecoyMath.evaluate(tokens)) {
            is MathResult.Value -> {
                val shown = DecoyMath.format(result.value)
                state.copy(
                    entry = shown,
                    tokens = emptyList(),
                    history = (listOf(tokens.joinToString(" ") + " = " + shown) + state.history).take(HISTORY_MAX),
                    error = null,
                    announcement = shown,
                    equalsPulse = state.equalsPulse + 1,
                )
            }
            MathResult.DivByZero -> state.copy(
                entry = "0",
                tokens = emptyList(),
                error = DIV_ZERO,
                announcement = DIV_ZERO,
                equalsPulse = state.equalsPulse + 1,
            )
            MathResult.Overflow -> state.copy(
                entry = "0",
                tokens = emptyList(),
                error = OVERFLOW,
                announcement = OVERFLOW,
                equalsPulse = state.equalsPulse + 1,
            )
        }
    }

    private fun sign(state: DecoyState): DecoyState =
        state.copy(entry = if (state.entry.startsWith("-")) state.entry.drop(1) else "-" + state.entry)

    private fun memory(state: DecoyState, add: Boolean): DecoyState {
        val value = BigDecimal(state.entry)
        val base = state.memory?.let(::BigDecimal) ?: BigDecimal.ZERO
        val combined = if (add) base.add(value) else base.subtract(value)
        return state.copy(memory = DecoyMath.format(combined))
    }

    private companion object {
        val digits = DecoyKey.entries.filter { it.ordinal <= DecoyKey.NINE.ordinal }
        val OPERATORS = setOf("+", "−", "×", "÷")
        const val MAX_DIGITS = 12
        const val HISTORY_MAX = 5
        const val DIV_ZERO = "Cannot divide by zero"
        const val OVERFLOW = "Value too large"
    }
}
