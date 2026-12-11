package ai.calistir.core.model

/** Channel routing with an automatic SMS fallback when another channel dies. */
class SourceRegistry(private val sources: List<MessageSource>) {

    fun source(channel: Channel): MessageSource? = sources.firstOrNull { it.channel == channel }

    fun alive(channel: Channel): Boolean = source(channel)?.status in
        setOf(SourceStatus.RUNNING, SourceStatus.STARTING, SourceStatus.DEGRADED)

    suspend fun send(threadId: String, body: String, channel: Channel): SendOutcome {
        val primary = source(channel)
        val first = primary?.send(threadId, body)
        if (first is SendOutcome.Sent) return first
        val sms = source(Channel.Sms) ?: return first ?: SendOutcome.Failed("no source", retryable = false)
        if (channel == Channel.Sms) return first ?: SendOutcome.Failed("no source", retryable = false)
        val fallback = sms.send(threadId, body)
        return if (fallback is SendOutcome.Sent) {
            SendOutcome.Sent(fallback.externalMessageId)
        } else {
            SendOutcome.Failed("primary and sms failed", retryable = false)
        }
    }

    /** Channels currently usable, in capability order. */
    fun usable(): List<Channel> = sources.filter { alive(it.channel) }.map { it.channel }
}
