package ai.calistir.core.model

/** What a channel can actually do; capabilities are data, not assumptions. */
data class SourceCapabilities(
    val canSend: Boolean,
    val canBackfillHistory: Boolean,
    val canAttachMedia: Boolean,
    val requiresCompanionApp: Boolean,
) {
    companion object {
        val READ_ONLY = SourceCapabilities(false, false, false, false)
    }
}

/** Channels are transport, never a domain concept. Sealed: adding one is a
 *  compile error at every exhaustive site. */
sealed interface Channel {
    val id: String
    val capabilities: SourceCapabilities
    val isNative: Boolean get() = false

    data object Sms : Channel {
        override val id = "sms"
        override val isNative = true
        override val capabilities = SourceCapabilities(true, true, false, false)
    }

    data object WhatsApp : Channel {
        override val id = "whatsapp"
        override val capabilities = SourceCapabilities(true, false, true, true)
    }

    data object Messenger : Channel {
        override val id = "messenger"
        override val capabilities = SourceCapabilities(true, false, true, true)
    }

    data object Signal : Channel {
        override val id = "signal"
        override val capabilities = SourceCapabilities(true, false, true, true)
    }

    data object Telegram : Channel {
        override val id = "telegram"
        override val capabilities = SourceCapabilities(true, false, true, true)
    }

    companion object {
        val all: List<Channel> by lazy { listOf(Sms, WhatsApp, Messenger, Signal, Telegram) }
        fun fromId(id: String): Channel? = all.firstOrNull { it.id == id }
    }
}

/**
 * One normalised entry point for every channel. Implementations live in
 * :adapter:* and must never throw out of [start]/[stop]; failures surface as
 * [SourceStatus].
 */
interface MessageSource {
    val channel: Channel
    val status: SourceStatus

    suspend fun start(onMessage: suspend (InboundMessage) -> Unit)
    suspend fun stop()
    suspend fun send(threadId: String, body: String): SendOutcome
}

enum class SourceStatus { STOPPED, STARTING, RUNNING, DEGRADED, FAILED }

sealed interface SendOutcome {
    data class Sent(val externalMessageId: String) : SendOutcome
    data class Failed(val reason: String, val retryable: Boolean) : SendOutcome
}

/** Adapter failure that must reach the operator, not the crash reporter. */
sealed class SourceFailure(message: String) : Exception(message) {
    class Auth(message: String) : SourceFailure(message)
    class BridgeDown(message: String) : SourceFailure(message)
    class RateLimited(message: String) : SourceFailure(message)
}
