package ai.calistir.feature.map.wire

/**
 * Greedy chip placement with 1 px leaders. A chip that would overlap an
 * already placed box is moved above, then below, then dropped — never
 * stacked. Three labels maximum per frame.
 */
object LabelCollision {

    const val LEADER_PX = 1
    const val MAX_LABELS = 3
    const val CHIP_H = 18
    const val CHIP_W = 52

    data class Rect(val x: Int, val y: Int, val w: Int, val h: Int) {
        fun overlaps(other: Rect): Boolean =
            x < other.x + other.w && other.x < x + w && y < other.y + other.h && other.y < y + h
    }

    data class Placed(val anchorX: Int, val anchorY: Int, val rect: Rect, val leaderY: Int)

    fun place(anchors: List<Pair<Int, Int>>, boundsW: Int, boundsH: Int): List<Placed> {
        val placed = mutableListOf<Placed>()
        for ((x, y) in anchors.take(MAX_LABELS)) {
            val candidates = listOf(
                Rect(x + 4, y - CHIP_H / 2, CHIP_W, CHIP_H),
                Rect(x + 4, y - CHIP_H - 4, CHIP_W, CHIP_H),
                Rect(x + 4, y + 4, CHIP_W, CHIP_H),
            ).filter { it.x + it.w <= boundsW && it.y >= 0 && it.y + it.h <= boundsH }
            val rect = candidates.firstOrNull { candidate -> placed.none { it.rect.overlaps(candidate) } } ?: continue
            placed += Placed(x, y, rect, rect.y + CHIP_H / 2)
        }
        return placed
    }
}
