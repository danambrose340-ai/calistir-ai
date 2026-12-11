package ai.calistir.core.model

/** Blind index of the raw address; the raw number never leaves the vault. */
@JvmInline
value class BlindIndex(val hex: String) {
    init {
        require(hex.length == HEX_LENGTH) { "blind index must be $HEX_LENGTH hex chars" }
        require(hex.all { it in '0'..'9' || it in 'a'..'f' }) { "lowercase hex only" }
    }

    companion object {
        const val HEX_LENGTH = 32
    }
}

data class ContactRef(val blindIndex: BlindIndex, val displayName: String? = null)

data class Attachment(
    val id: String,
    val mimeType: String,
    val byteSize: Long,
    val encryptedPath: String? = null,
)

/** Normalised inbound message. One shape for all channels. */
data class InboundMessage(
    val id: String,
    val channel: Channel,
    val threadId: String,
    val externalMessageId: String,
    val receivedAtMillis: Long,
    val contact: ContactRef,
    val body: String,
    val attachments: List<Attachment> = emptyList(),
) {
    init {
        require(id.isNotBlank()) { "id" }
        require(threadId.isNotBlank()) { "threadId" }
        require(externalMessageId.isNotBlank()) { "externalMessageId" }
        require(receivedAtMillis >= 0) { "receivedAtMillis" }
        require(attachments.size <= MAX_ATTACHMENTS) { "too many attachments" }
    }

    companion object {
        const val MAX_ATTACHMENTS = 10
    }
}

/** Outbound reply, before channel dispatch. */
data class OutboundReply(val threadId: String, val body: String) {
    init {
        require(threadId.isNotBlank()) { "threadId" }
        require(body.isNotBlank()) { "body" }
    }
}
