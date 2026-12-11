package ai.calistir.core.model

import kotlinx.coroutines.flow.MutableSharedFlow

/** Test double: emits only what it is told to emit. */
class SilentMessageSource(
    override val channel: Channel = Channel.Sms,
) : MessageSource {
    override var status: SourceStatus = SourceStatus.STOPPED
        private set
    val outbound = MutableSharedFlow<Pair<String, String>>(extraBufferCapacity = 64)
    private var consumer: (suspend (InboundMessage) -> Unit)? = null

    override suspend fun start(onMessage: suspend (InboundMessage) -> Unit) {
        consumer = onMessage
        status = SourceStatus.RUNNING
    }

    override suspend fun stop() {
        status = SourceStatus.STOPPED
        consumer = null
    }

    suspend fun deliver(message: InboundMessage) {
        consumer?.invoke(message)
    }

    override suspend fun send(threadId: String, body: String): SendOutcome {
        outbound.emit(threadId to body)
        return SendOutcome.Sent("out-$threadId")
    }
}

/**
 * Weighted scorer sketch: hard gates first, then tier/familiarity/lighting.
 * Deterministic so it can be fuzzed.
 */
class BaselinePlaceScorer : PlaceScorer {
    override fun score(candidates: List<Place>, context: ScoreContext): List<ScoredPlace> =
        candidates.map { place ->
            val gates = buildList {
                if (place.expectsClosure) add(HardGate.CLOSED)
                if (context.detourCapMinutes <= 0 && place.tags.contains(PlaceTag.RESIDENTIAL)) {
                    add(HardGate.DETOUR_OVER_CAP)
                }
            }
            val familiarity = context.memories
                .filter { it.placeId == place.id }
                .sumOf { it.weight }
            val tierBoost = when (context.tier) {
                Tier.AList -> 0.05
                Tier.BList -> 0.0
                Tier.Unknown -> -0.1
            }
            val light = if (place.tags.contains(PlaceTag.LIT)) 0.2 else 0.0
            val quiet = if (place.tags.contains(PlaceTag.QUIET)) 0.15 else 0.0
            ScoredPlace(place, familiarity + tierBoost + light + quiet, gates)
        }
}
