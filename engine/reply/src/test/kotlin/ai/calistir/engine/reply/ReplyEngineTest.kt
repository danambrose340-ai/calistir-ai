package ai.calistir.engine.reply

import ai.calistir.core.model.CrypticLevel
import ai.calistir.core.model.MessageIntent
import ai.calistir.core.model.Mode
import ai.calistir.core.model.TableModePolicy
import ai.calistir.core.model.Tier
import ai.calistir.engine.mode.PromiseGate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ReplyEngineTest {
    private val engine = ReplyEngine(PromiseGate(TableModePolicy()), VoiceProfile(listOf("yes boss coming now", "ok boss on my way")))

    private fun customer(
        tier: Tier = Tier.BList,
        level: CrypticLevel = CrypticLevel.Clear,
        floor: Long = 300,
    ) = Customer("c1", tier, level, floorPerUnit = floor, pricePerUnit = 400)

    private fun req(text: String, mode: Mode = Mode.StationaryOpen, tier: Tier = Tier.BList, level: CrypticLevel = CrypticLevel.Clear) =
        ReplyRequest(text, customer(tier, level), mode)

    @Test
    fun `classifier separates the eight intents`() {
        val classifier = IntentClassifier()
        assertEquals(MessageIntent.Price, classifier.classify("how much").intent)
        assertEquals(MessageIntent.Quantity, classifier.classify("2 g").intent)
        assertEquals(MessageIntent.Proximity, classifier.classify("wya").intent)
        assertEquals(MessageIntent.Distance, classifier.classify("how far").intent)
        assertEquals(MessageIntent.Haggling, classifier.classify("too much, discount").intent)
        assertEquals(MessageIntent.Flake, classifier.classify("maybe later").intent)
        assertEquals(MessageIntent.Confirm, classifier.classify("ok coming").intent)
        assertEquals(MessageIntent.Greeting, classifier.classify("selam").intent)
        assertEquals(MessageIntent.Unknown, classifier.classify("asdf qwer").intent)
        assertTrue(classifier.classify("unknown").confidence <= 0.2)
    }

    @Test
    fun `A list auto sends, B list drafts, unknown holds`() {
        assertIs<ReplyDecision.AutoSend>(engine.reply(req("how much", tier = Tier.AList)))
        assertIs<ReplyDecision.Draft>(engine.reply(req("how much", tier = Tier.BList)))
        assertIs<ReplyDecision.Hold>(engine.reply(req("how much", tier = Tier.Unknown)))
    }

    @Test
    fun `unknown intent holds even for A list`() {
        val decision = engine.reply(req("asdf", tier = Tier.AList))
        assertIs<ReplyDecision.Hold>(decision)
        assertEquals("unknown intent", decision.reason)
    }

    @Test
    fun `dark clamps quantity out and marks the draft`() {
        val decision = assertIs<ReplyDecision.Draft>(engine.reply(req("how much", mode = Mode.Dark)))
        assertTrue(decision.clamped)
        assertTrue(decision.text.isNotBlank())
    }

    @Test
    fun `paranoid clamps quantity and time tokens`() {
        val codebook = Codebook(mapOf("yes" to "y", "boss" to "b"))
        val paranoid = Customer("c2", Tier.BList, CrypticLevel.Paranoid, codebook, 300, 400)
        val decision = engine.reply(ReplyRequest("how much", paranoid, Mode.StationaryOpen))
        assertFalse(Regex("\\d").containsMatchIn(decision.text))
        assertTrue(decision.text.none { it.isUpperCase() })
    }

    @Test
    fun `street keeps quantity but drops time`() {
        val result = Codebook().apply(CrypticLevel.Street, "20 at 14:30")
        assertEquals("20 at", result)
    }

    @Test
    fun `below floor escalates with reason`() {
        val decision = engine.haggleDecision(req("discount").copy(offeredUnitPrice = 250))
        assertIs<ReplyDecision.Draft>(decision)
        assertTrue(decision.reasons.any { it == "below floor" })
    }

    @Test
    fun `voice profile shapes length and case`() {
        assertEquals("on my way", engine.reply(req("ok boss on my way")).text)
        val long = engine.reply(req("this is a very long answer that should be trimmed"))
        assertTrue(long.text.split(' ').size <= 5)
    }

    @Test
    fun `voice learns bigrams`() {
        assertTrue(VoiceProfile(listOf("coming now")).has("coming now"))
        assertFalse(VoiceProfile(emptyList()).has("coming now"))
    }
}

class BlindAbTest {
    private val history = listOf("yes boss coming now", "ok boss on my way", "yes boss 5 min", "ok boss coming")
    private val engine = ReplyEngine(PromiseGate(TableModePolicy()), VoiceProfile(history))
    private val customer = Customer("c", Tier.BList, CrypticLevel.Clear, floorPerUnit = 300, pricePerUnit = 400)

    private val samples = listOf("ok coming", "yes coming now", "ok boss coming now", "yes on my way", "ok boss")

    @Test
    fun `shaped output beats raw template on learned bigrams`() {
        val shapedHits = samples.count { sample ->
            val text = engine.reply(ReplyRequest(sample, customer, Mode.StationaryOpen)).text
            VoiceProfile(history).bigrams.any { text.contains(it) }
        }
        assertTrue(shapedHits >= 3, "voice match only $shapedHits")
    }
}
