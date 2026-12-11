package ai.calistir.core.model

import ai.calistir.core.model.MapRendererId

/** The six locked themes. A seventh is an ADR. */
sealed interface Theme {
    val id: String
    val tokenKey: String
    val mapRenderer: MapRendererId
    val isDefault: Boolean get() = false

    data object Wire : Theme {
        override val id = "wire"
        override val tokenKey = "wire"
        override val mapRenderer = MapRendererId.WIRE
        override val isDefault = true
    }

    data object Atlas : Theme {
        override val id = "atlas"
        override val tokenKey = "atlas"
        override val mapRenderer = MapRendererId.ATLAS
    }

    data object HighContrast : Theme {
        override val id = "high_contrast"
        override val tokenKey = "high-contrast"
        override val mapRenderer = MapRendererId.WIRE
    }

    data object Dim : Theme {
        override val id = "dim"
        override val tokenKey = "dim"
        override val mapRenderer = MapRendererId.WIRE
    }

    data object Miami : Theme {
        override val id = "miami"
        override val tokenKey = "miami"
        override val mapRenderer = MapRendererId.WIRE
    }

    data object Mono : Theme {
        override val id = "mono"
        override val tokenKey = "mono"
        override val mapRenderer = MapRendererId.WIRE
    }

    companion object {
        val all: List<Theme> by lazy {
            listOf(Wire, Atlas, HighContrast, Dim, Miami, Mono)
        }

        val default: Theme get() = Wire
        fun fromId(id: String): Theme? = all.firstOrNull { it.id == id }
    }
}

/** Customer tier drives detour cap and auto-send. */
sealed interface Tier {
    val id: String
    data object AList : Tier { override val id = "a_list" }
    data object BList : Tier { override val id = "b_list" }
    data object Unknown : Tier { override val id = "unknown" }
    companion object {
        val all: List<Tier> by lazy { listOf(AList, BList, Unknown) }
    }
}

/** Escalation personality for arrival alerts. */
sealed interface UrgencyProfile {
    val id: String
    val firstEscalationMillis: Long
    val repeatMillis: Long
    val fullScreenAllowed: Boolean
    data object Chill : UrgencyProfile {
        override val id = "chill"
        override val firstEscalationMillis = 180_000L
        override val repeatMillis = 300_000L
        override val fullScreenAllowed = false
    }
    data object Standard : UrgencyProfile {
        override val id = "standard"
        override val firstEscalationMillis = 75_000L
        override val repeatMillis = 150_000L
        override val fullScreenAllowed = true
    }
    data object Pushy : UrgencyProfile {
        override val id = "pushy"
        override val firstEscalationMillis = 30_000L
        override val repeatMillis = 90_000L
        override val fullScreenAllowed = true
    }
    companion object {
        val all: List<UrgencyProfile> by lazy { listOf(Chill, Standard, Pushy) }
    }
}

/** Per-customer codebook level. PARANOID never emits quantity or time. */
sealed interface CrypticLevel {
    val id: String
    val allowsQuantity: Boolean
    val allowsTime: Boolean
    data object Clear : CrypticLevel {
        override val id = "clear"
        override val allowsQuantity = true
        override val allowsTime = true
    }
    data object Street : CrypticLevel {
        override val id = "street"
        override val allowsQuantity = true
        override val allowsTime = false
    }
    data object Paranoid : CrypticLevel {
        override val id = "paranoid"
        override val allowsQuantity = false
        override val allowsTime = false
    }
    companion object {
        val all: List<CrypticLevel> by lazy { listOf(Clear, Street, Paranoid) }
    }
}

/** The ledger's three buckets. Free can never go negative. */
sealed interface LedgerBucket {
    val id: String
    data object OnHand : LedgerBucket { override val id = "on_hand" }
    data object Reserved : LedgerBucket { override val id = "reserved" }
    data object Free : LedgerBucket { override val id = "free" }
    companion object {
        val all: List<LedgerBucket> by lazy { listOf(OnHand, Reserved, Free) }
    }
}

data class LedgerEntry(
    val id: String,
    val variantId: String,
    val bucket: LedgerBucket,
    val deltaUnits: Int,
    val atMillis: Long,
    val reason: String,
) {
    init {
        require(id.isNotBlank()) { "id" }
        require(variantId.isNotBlank()) { "variantId" }
        require(deltaUnits != 0) { "zero delta entry" }
        require(atMillis >= 0) { "atMillis" }
        require(reason.isNotBlank()) { "reason" }
    }
}

/** An offer's life; terminal states never move again. */
sealed interface OfferState {
    val id: String
    val isTerminal: Boolean get() = false
    data object Draft : OfferState { override val id = "draft" }
    data object Sent : OfferState { override val id = "sent" }
    data object Countered : OfferState { override val id = "countered" }
    data object Accepted : OfferState {
        override val id = "accepted"
        override val isTerminal = true
    }
    data object Declined : OfferState {
        override val id = "declined"
        override val isTerminal = true
    }
    data object Expired : OfferState {
        override val id = "expired"
        override val isTerminal = true
    }
    companion object {
        val all: List<OfferState> by lazy { listOf(Draft, Sent, Countered, Accepted, Declined, Expired) }
    }
}

/** How strongly the operator acknowledged an arrival alert. */
sealed interface AckGrade {
    val id: String
    val stopsEscalation: Boolean
    data object Strong : AckGrade {
        override val id = "strong"
        override val stopsEscalation = true
    }
    data object Soft : AckGrade {
        override val id = "soft"
        override val stopsEscalation = false
    }
    data object None : AckGrade {
        override val id = "none"
        override val stopsEscalation = false
    }
    companion object {
        val all: List<AckGrade> by lazy { listOf(Strong, Soft, None) }
    }
}

/** Classifier output; UNKNOWN always routes to the deck, never auto-sends. */
sealed interface MessageIntent {
    val id: String
    val autoSendable: Boolean get() = false
    data object Greeting : MessageIntent { override val id = "greeting" }
    data object Price : MessageIntent { override val id = "price" }
    data object Quantity : MessageIntent { override val id = "quantity" }
    data object Proximity : MessageIntent { override val id = "proximity" }
    data object Distance : MessageIntent { override val id = "distance" }
    data object Haggling : MessageIntent {
        override val id = "haggling"
        override val autoSendable = true
    }
    data object Flake : MessageIntent {
        override val id = "flake"
        override val autoSendable = true
    }
    data object Confirm : MessageIntent {
        override val id = "confirm"
        override val autoSendable = true
    }
    data object Unknown : MessageIntent { override val id = "unknown" }
    companion object {
        val all: List<MessageIntent> by lazy {
            listOf(
                Greeting, Price, Quantity, Proximity, Distance, Haggling, Flake, Confirm, Unknown,
            )
        }
    }
}

/** A product variant carries its own floor; aliases are tenant data. */
data class ProductVariant(
    val id: String,
    val productId: String,
    val label: String,
    val unitsPerPack: Double,
    val floorPrice: Long,
    val aliases: Set<String> = emptySet(),
) {
    init {
        require(id.isNotBlank()) { "id" }
        require(productId.isNotBlank()) { "productId" }
        require(label.isNotBlank()) { "label" }
        require(unitsPerPack > 0) { "unitsPerPack" }
        require(floorPrice >= 0) { "floorPrice" }
    }
}

/** Injected time source; engines never call System.currentTimeMillis. */
fun interface Clock {
    fun nowMillis(): Long
}

object SystemClock : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}

class FixedClock(private var now: Long = 0L) : Clock {
    override fun nowMillis(): Long = now
    fun advanceBy(millis: Long) { now += millis }
}
