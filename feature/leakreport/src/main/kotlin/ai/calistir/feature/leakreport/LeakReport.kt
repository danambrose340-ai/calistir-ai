package ai.calistir.feature.leakreport

import ai.calistir.core.model.Coverage
import ai.calistir.core.model.PlaintextAudit
import ai.calistir.core.model.SurfaceArea

data class LeakFinding(val area: SurfaceArea, val row: String, val covered: Boolean, val note: String)

data class LeakCard(
    val keyTier: String,
    val attestation: String,
    val findings: List<LeakFinding>,
    val uncovered: Int,
) {
    val grade: String get() = when {
        uncovered == 0 && attestation == "verified" -> "A"
        uncovered == 0 -> "B"
        uncovered <= 2 -> "C"
        else -> "D"
    }
}

/** Builds the leak report card from the live audit and key posture. */
class LeakReport(private val audit: PlaintextAudit) {
    fun build(keyTier: String, attestation: String): LeakCard {
        val findings = audit.rows().map { row ->
            val covered = row.coverage is Coverage.Covered
            val note = when (val coverage = row.coverage) {
                is Coverage.Covered -> coverage.evidence
                is Coverage.Exempt -> "exempt: ${coverage.reason}"
                Coverage.Uncovered -> "open"
            }
            LeakFinding(row.area, row.id.name, covered, note)
        }
        return LeakCard(keyTier, attestation, findings, findings.count { it.note == "open" })
    }
}
