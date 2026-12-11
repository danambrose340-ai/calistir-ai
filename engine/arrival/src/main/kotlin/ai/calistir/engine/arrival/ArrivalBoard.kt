package ai.calistir.engine.arrival

data class BoardEntry(val contactId: String, val slot: Int, val at: Long)

sealed interface PlaceResult {
    data class Placed(val entry: BoardEntry, val collision: Boolean) : PlaceResult
    data object Full : PlaceResult
}

/** Queue board: slotting, collision warning, hard cap, auto-clear on done. */
class ArrivalBoard(private val cap: Int = 6, private val autoClearMillis: Long = 15 * 60_000L) {

    private val entries = mutableListOf<BoardEntry>()

    fun size(): Int = entries.size

    fun list(): List<BoardEntry> = entries.toList()

    fun place(contactId: String, slot: Int, now: Long): PlaceResult {
        if (entries.size >= cap) return PlaceResult.Full
        val collision = entries.any { it.slot == slot }
        val entry = BoardEntry(contactId, slot, now)
        entries += entry
        return PlaceResult.Placed(entry, collision)
    }

    fun done(contactId: String): Boolean = entries.removeIf { it.contactId == contactId }

    fun autoClear(now: Long): Int {
        val before = entries.size
        entries.removeIf { now - it.at > autoClearMillis }
        return before - entries.size
    }
}
