package ai.calistir.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class ModelValidationTest {
    private val contact = ContactRef(BlindIndex("0123456789abcdef0123456789abcdef"), "AYSE")

    private fun msg(id: String = "m1") = InboundMessage(
        id = id,
        channel = Channel.WhatsApp,
        threadId = "t1",
        externalMessageId = "x1",
        receivedAtMillis = 1_000,
        contact = contact,
        body = "2 blues",
    )

    @Test
    fun `blind index must be 32 lowercase hex`() {
        assertFailsWith<IllegalArgumentException> { BlindIndex("ABC") }
        assertFailsWith<IllegalArgumentException> { BlindIndex("Z".repeat(32)) }
        assertEquals(32, BlindIndex("0".repeat(32)).hex.length)
    }

    @Test
    fun `message rejects blank identity fields`() {
        assertFailsWith<IllegalArgumentException> { msg().copy(id = " ") }
        assertFailsWith<IllegalArgumentException> { msg().copy(threadId = "") }
    }

    @Test
    fun `sms is the only native channel`() {
        assertTrue(Channel.Sms.isNative)
        assertFalse(Channel.Telegram.isNative)
    }
}

class MessageSourceContractTest {
    @Test
    fun `source starts, delivers, sends and stops`() = runTest {
        val source = SilentMessageSource()
        val seen = mutableListOf<InboundMessage>()
        assertEquals(SourceStatus.STOPPED, source.status)
        source.start { seen += it }
        assertEquals(SourceStatus.RUNNING, source.status)
        val message = InboundMessage(
            id = "m1",
            channel = Channel.Sms,
            threadId = "t1",
            externalMessageId = "e1",
            receivedAtMillis = 1,
            contact = ContactRef(BlindIndex("a".repeat(32))),
            body = "selam",
        )
        source.deliver(message)
        assertEquals(listOf(message), seen)
        val outcome = source.send("t1", "geliyorum")
        assertEquals(SendOutcome.Sent("out-t1"), outcome)
        source.stop()
        assertEquals(SourceStatus.STOPPED, source.status)
    }
}

class ModePolicyTest {
    private val policy = TableModePolicy()

    @Test
    fun `dark promises nothing and auto-send is off`() {
        Mode.all.forEach { mode ->
            val envelope = policy.envelopeFor(mode)
            assertEquals(mode, envelope.mode)
            if (mode == Mode.Dark) {
                assertFalse(envelope.allowQuantity)
                assertFalse(envelope.allowEtaMinutes)
                assertFalse(envelope.autoSendAllowed)
            }
        }
    }

    @Test
    fun `stationary open allows stops up to its cap only`() {
        assertTrue(policy.permits(Mode.StationaryOpen, Promise.NewStop(15)))
        assertFalse(policy.permits(Mode.StationaryOpen, Promise.NewStop(16)))
        assertTrue(policy.permits(Mode.StationaryHold, Promise.Quantity))
        assertFalse(policy.permits(Mode.WindDown, Promise.Quantity))
    }

    private fun Promise.not(): Promise = this

    @Test
    fun `mobile never promises an eta and never offers a stop`() {
        assertFalse(policy.permits(Mode.MobileEnRoute, Promise.Eta))
        assertFalse(policy.permits(Mode.MobileEnRoute, Promise.NewStop(5)))
    }
}

class PlaceScorerTest {
    private val origin = GeoPoint(41.0, 29.0)
    private val destination = GeoPoint(41.1, 29.1)
    private val scorer = BaselinePlaceScorer()

    private fun ctx(tier: Tier = Tier.Unknown, cap: Int = 5, memories: List<PlaceMemory> = emptyList()) =
        ScoreContext(nowMillis = 10, tier = tier, origin = origin, destination = destination, memories = memories, detourCapMinutes = cap)

    @Test
    fun `hard gates disqualify regardless of weight`() {
        val place = Place("p1", origin, "CORNER", tags = setOf(PlaceTag.QUIET, PlaceTag.LIT), expectsClosure = true)
        val scored = scorer.score(listOf(place), ctx()).single()
        assertFalse(scored.eligible)
        assertEquals("CORNER", scored.place.label)
        assertTrue(scored.hardGateFailures.contains(HardGate.CLOSED))
    }

    @Test
    fun `familiar quiet lit places beat unknown ones and memory raises score`() {
        val known = Place("p1", origin, "USUAL", tags = setOf(PlaceTag.QUIET, PlaceTag.LIT))
        val other = Place("p2", origin, "OTHER")
        val ranked = scorer.score(
            listOf(other, known),
            ctx(memories = listOf(PlaceMemory("p1", PlaceTag.PAST_SUCCESS, 0.9, 5))),
        ).sortedByDescending { it.score }
        assertEquals("p1", ranked.first().place.id)
        assertTrue(ranked.all { it.eligible })
    }
}

class VocabularyTest {
    @Test
    fun `theme ids and token keys are unique and complete`() {
        assertEquals(6, Theme.all.size)
        assertEquals(6, Theme.all.map { it.id }.toSet().size)
        assertEquals(6, Theme.all.map { it.tokenKey }.toSet().size)
        assertEquals(1, Theme.all.count { it.isDefault })
        assertEquals(Theme.Wire, Theme.fromId("wire"))
        assertEquals(null, Theme.fromId("nope"))
    }

    @Test
    fun `paranoid forbids quantity and time, clear allows both`() {
        assertFalse(CrypticLevel.Paranoid.allowsQuantity)
        assertFalse(CrypticLevel.Paranoid.allowsTime)
        assertTrue(CrypticLevel.Clear.allowsQuantity)
        assertTrue(CrypticLevel.Clear.allowsTime)
        assertEquals(3, CrypticLevel.all.size)
    }

    @Test
    fun `only accepted declined expired are terminal offers`() {
        println("OFFERS=" + OfferState.all.joinToString { "${it.id}:${it.isTerminal}" })
        assertEquals(
            setOf("accepted", "declined", "expired"),
            OfferState.all.filter { it.isTerminal }.map { it.id }.toSet(),
        )
    }

    @Test
    fun `only strong ack stops escalation`() {
        assertEquals(listOf(AckGrade.Strong), AckGrade.all.filter { it.stopsEscalation })
    }

    @Test
    fun `unknown intent never auto-sends`() {
        assertFalse(MessageIntent.Unknown.autoSendable)
        assertTrue(AckGrade.None.stopsEscalation.not())
        assertTrue(MessageIntent.Confirm.autoSendable)
    }

    @Test
    fun `ledger entry needs a non-zero delta`() {
        assertFailsWith<IllegalArgumentException> {
            LedgerEntry("e", "v", LedgerBucket.Free, 0, 1, "x")
        }
        assertEquals(3, LedgerBucket.all.size)
    }

    @Test
    fun `product variant carries its own floor`() {
        val variant = ProductVariant("xans-bar", "xans", "bars", 2.0, 500, setOf("bars"))
        assertEquals(2.0, variant.unitsPerPack)
        assertFailsWith<IllegalArgumentException> { variant.copy(unitsPerPack = 0.0) }
    }

    @Test
    fun `open audit has every surface and passes only when all are covered`() {
        val audit = OpenPlaintextAudit()
        val summary = audit.summary()
        assertEquals(SurfaceId.entries.size, summary.total)
        assertEquals(SurfaceId.entries.size, summary.uncovered)
        assertFalse(summary.passes)
        assertEquals(23, SurfaceId.entries.size)
    }

    @Test
    fun `urgency profiles escalate no later than standard`() {
        assertTrue(UrgencyProfile.Pushy.firstEscalationMillis < UrgencyProfile.Standard.firstEscalationMillis)
        assertTrue(UrgencyProfile.Standard.firstEscalationMillis < UrgencyProfile.Chill.firstEscalationMillis)
        assertEquals(3, UrgencyProfile.all.size)
    }
}
