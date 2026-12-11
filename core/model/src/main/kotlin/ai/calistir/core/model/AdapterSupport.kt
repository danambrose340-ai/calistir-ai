package ai.calistir.core.model

/**
 * Watchdog base for every adapter. Heartbeats keep it alive; a gap longer than
 * [thresholdMillis] degrades the source and raises one loud alert. Adapter
 * crashes are contained here so the core never sees an exception.
 */
open class WatchdogAdapter(
    override val channel: Channel,
    private val thresholdMillis: Long = 60_000,
    private val clock: () -> Long = System::currentTimeMillis,
    private val send: suspend (String, String) -> SendOutcome,
) : MessageSource {

    final override var status: SourceStatus = SourceStatus.STOPPED
        private set

    var lastHeartbeat = -1L
        private set
    var lastAlert = ""
        private set

    private var consumer: (suspend (InboundMessage) -> Unit)? = null

    override suspend fun start(onMessage: suspend (InboundMessage) -> Unit) {
        consumer = onMessage
        status = SourceStatus.STARTING
        beat()
    }

    override suspend fun stop() {
        status = SourceStatus.STOPPED
        consumer = null
    }

    fun beat() {
        lastHeartbeat = clock()
        if (status != SourceStatus.RUNNING) status = SourceStatus.RUNNING
    }

    /** Called by the shell on a timer; returns true when an alert was raised. */
    fun check(): Boolean {
        if (status != SourceStatus.RUNNING) return false
        if (lastHeartbeat >= 0 && clock() - lastHeartbeat > thresholdMillis) {
            status = SourceStatus.FAILED
            lastAlert = "${channel.id} down for ${(clock() - lastHeartbeat) / 1000}s"
            return true
        }
        return false
    }

    suspend fun deliver(message: InboundMessage) {
        if (message.channel != channel) return
        consumer?.invoke(message)
    }

    /** Adapter must swallow its own errors; this is the backstop. */
    suspend fun guardedDeliver(message: InboundMessage) {
        runCatching { deliver(message) }.onFailure {
            status = SourceStatus.DEGRADED
            lastAlert = "${channel.id}: ${it.message}"
        }
    }

    override suspend fun send(threadId: String, body: String): SendOutcome =
        runCatching { send(threadId, body) }
            .getOrElse { SendOutcome.Failed(it.message ?: "adapter error", retryable = true) }
}
