package ai.calistir.engine.reply

import ai.calistir.core.model.CrypticLevel
import ai.calistir.core.model.MessageIntent
import ai.calistir.core.model.Mode
import ai.calistir.core.model.Promise
import ai.calistir.core.model.Tier
import ai.calistir.engine.mode.GateResult
import ai.calistir.engine.mode.PromiseGate

data class Customer(
    val id: String,
    val tier: Tier,
    val level: CrypticLevel,
    val codebook: Codebook = Codebook(),
    val floorPerUnit: Long = 0,
    val pricePerUnit: Long = 0,
)

data class ReplyRequest(
    val text: String,
    val customer: Customer,
    val mode: Mode,
    val offeredUnitPrice: Long? = null,
)

sealed interface ReplyDecision {
    val text: String

    data class AutoSend(override val text: String) : ReplyDecision
    data class Draft(override val text: String, val clamped: Boolean, val reasons: List<String>) : ReplyDecision
    data class Hold(override val text: String, val reason: String) : ReplyDecision
}

/**
 * Generates in the operator's voice, then clamps: codebook level, envelope,
 * floor, tier routing. Unknown intents and unknown customers always hold.
 */
class ReplyEngine(
    private val gate: PromiseGate,
    private val voice: VoiceProfile,
    private val classifier: IntentClassifier = IntentClassifier(),
) {

    fun reply(request: ReplyRequest): ReplyDecision {
        val guess = classifier.classify(request.text)
        if (guess.intent == MessageIntent.Unknown) {
            return ReplyDecision.Hold("", "unknown intent")
        }
        val (base, promises) = draft(guess.intent, request)
        val shaped = request.customer.codebook.apply(request.customer.level, voice.shape(base))

        val gated = gate.clamp(request.mode, promises)
        val clamped = gated !is GateResult.Allowed
        val reasons = when (gated) {
            GateResult.Allowed -> emptyList()
            is GateResult.Clamped -> listOf("clamped: ${gated.removed.joinToString { it.toString() }}")
            is GateResult.Refused -> listOf("refused: ${gated.reason}")
        }
        val text = if (gated is GateResult.Refused) MINIMAL else shaped

        return when (request.customer.tier) {
            Tier.AList -> ReplyDecision.AutoSend(text)
            Tier.BList -> ReplyDecision.Draft(text, clamped, reasons)
            Tier.Unknown -> ReplyDecision.Hold(text, "unknown tier")
        }
    }

    /** Below-floor haggling escalates to the A/B drafting path with a reason. */
    fun haggleDecision(request: ReplyRequest): ReplyDecision {
        val decision = reply(request)
        val offered = request.offeredUnitPrice ?: return decision
        if (offered >= request.customer.floorPerUnit) return decision
        val base = decision.text.ifBlank { MINIMAL }
        return ReplyDecision.Draft("$base floor ${request.customer.floorPerUnit}", true, listOf("below floor"))
    }

    private fun draft(intent: MessageIntent, request: ReplyRequest): Pair<String, List<Promise>> = when (intent) {
        MessageIntent.Greeting -> "yes boss, what do you need" to emptyList()
        MessageIntent.Price -> "it is ${request.customer.pricePerUnit} per unit" to listOf(Promise.Quantity)
        MessageIntent.Quantity -> "yes, ${extractQuantity(request.text)} left" to listOf(Promise.Quantity)
        MessageIntent.Proximity -> "close, coming now" to listOf(Promise.Eta)
        MessageIntent.Distance -> "not far" to listOf(Promise.Eta)
        MessageIntent.Haggling -> "best I can do" to emptyList()
        MessageIntent.Flake -> "no problem, let me know" to emptyList()
        MessageIntent.Confirm -> "on my way" to listOf(Promise.Eta)
        MessageIntent.Unknown -> "" to emptyList()
    }

    private fun extractQuantity(text: String): String =
        Regex("(\\d+(?:[.,]\\d+)?)\\s*(g|gram|blues?|bars?|pills?|adet)?").find(text.lowercase())
            ?.groupValues?.getOrNull(1) ?: "some"

    private companion object {
        /** Nothing in PAradigm may be promised, so a short safe line is used. */
        const val MINIMAL = "ok"
    }
}
