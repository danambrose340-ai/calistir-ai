package ai.calistir.billing

/** Sideload self-update plus Play internal track; semver compare only. */
enum class UpdateChannel { SIDELOAD, PLAY_INTERNAL, PLAY_PRODUCTION }

data class UpdateCandidate(val version: String, val channel: UpdateChannel, val url: String?)

object UpdatePolicy {
    fun isNewer(candidate: String, current: String): Boolean {
        val a = candidate.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val b = current.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val size = maxOf(a.size, b.size)
        for (i in 0 until size) {
            val left = a.getOrElse(i) { 0 }
            val right = b.getOrElse(i) { 0 }
            if (left != right) return left > right
        }
        return false
    }

    fun accepts(candidate: UpdateCandidate, current: String, allowed: Set<UpdateChannel>): Boolean =
        candidate.channel in allowed && isNewer(candidate.version, current)
}
