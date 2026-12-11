package ai.calistir.feature.settings.hardening

/**
 * Budget math from battery samples. Navigation budget is 4 %/hour; exceeding
 * it raises the thermal guard recommendation instead of silently draining.
 */
class BatteryBudget {

    private val samples = mutableListOf<Pair<Long, Int>>()

    fun sample(atMillis: Long, percent: Int) {
        samples += atMillis to percent
    }

    fun percentPerHour(): Double {
        if (samples.size < 2) return 0.0
        val (firstAt, firstPct) = samples.first()
        val (lastAt, lastPct) = samples.last()
        val hours = (lastAt - firstAt) / 3_600_000.0
        if (hours <= 0) return 0.0
        return (firstPct - lastPct) / hours
    }

    fun withinBudget(): Boolean = percentPerHour() <= BUDGET_PCT_PER_HOUR

    fun suggestThermalGuard(): Boolean = percentPerHour() > BUDGET_PCT_PER_HOUR * 1.5

    companion object {
        const val BUDGET_PCT_PER_HOUR = 4.0
    }
}
