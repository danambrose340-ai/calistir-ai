package ai.calistir.core.storage.db

import ai.calistir.core.model.BlindIndex
import ai.calistir.core.model.Channel
import ai.calistir.core.model.InboundMessage
import ai.calistir.core.model.Tier
import ai.calistir.core.storage.VaultStore
import java.util.UUID

/** Contacts and threads keyed by blind index; no raw number is stored. */
class ThreadRepository(private val store: VaultStore) {

    fun ensureContact(blindIndex: BlindIndex, name: String?, now: Long): String {
        store.execute(
            "INSERT OR IGNORE INTO contacts (blind_index, name, tier, created_at) VALUES (?, ?, ?, ?)",
            arrayOf(blindIndex.hex, name, Tier.Unknown.id, now),
        )
        return blindIndex.hex
    }

    fun setTier(blindIndex: BlindIndex, tier: Tier) {
        store.execute("UPDATE contacts SET tier = ? WHERE blind_index = ?", arrayOf(tier.id, blindIndex.hex))
    }

    fun tierOf(blindIndex: BlindIndex): Tier =
        store.string("SELECT tier FROM contacts WHERE blind_index = ?", arrayOf(blindIndex.hex))
            ?.let { id -> Tier.all.firstOrNull { it.id == id } } ?: Tier.Unknown

    fun threadFor(blindIndex: BlindIndex, channel: Channel, now: Long): String {
        val existing = store.string(
            "SELECT id FROM threads WHERE blind_index = ? AND channel = ? ORDER BY last_at DESC LIMIT 1",
            arrayOf(blindIndex.hex, channel.id),
        )
        if (existing != null) return existing
        val id = UUID.randomUUID().toString()
        store.execute("INSERT INTO threads (id, blind_index, channel, last_at) VALUES (?, ?, ?, ?)", arrayOf(id, blindIndex.hex, channel.id, now))
        return id
    }

    fun store(message: InboundMessage, outgoing: Boolean = false) {
        store.execute(
            "INSERT INTO messages (id, thread_id, channel, external_id, received_at, body, outgoing) VALUES (?, ?, ?, ?, ?, ?, ?)",
            arrayOf(
                message.id, message.threadId, message.channel.id, message.externalMessageId,
                message.receivedAtMillis, message.body, if (outgoing) 1 else 0,
            ),
        )
        store.execute("UPDATE threads SET last_at = ? WHERE id = ?", arrayOf(message.receivedAtMillis, message.threadId))
    }

    fun messages(threadId: String): List<String> =
        store.query("SELECT body FROM messages WHERE thread_id = ? ORDER BY received_at", arrayOf(threadId)) { it.getString(0) }

    fun threadsFor(blindIndex: BlindIndex): List<String> =
        store.query("SELECT id FROM threads WHERE blind_index = ?", arrayOf(blindIndex.hex)) { it.getString(0) }
}
