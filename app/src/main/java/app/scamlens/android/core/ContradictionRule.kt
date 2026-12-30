package app.scamlens.android.core

/**
 * Deterministic rule that compares a [Claim] against observed [Evidence]
 * and returns any structural [Contradiction]s found.
 */
interface ContradictionRule {
    val id: RuleId

    fun evaluate(claim: Claim, evidence: List<Evidence>): List<Contradiction>
}
