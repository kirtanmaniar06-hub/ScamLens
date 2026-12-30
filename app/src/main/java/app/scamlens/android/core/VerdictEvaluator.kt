package app.scamlens.android.core

/**
 * Evaluates deterministic [ContradictionRule]s against a [Claim] and [Evidence] list
 * and derives a [Verdict] under strict invariants:
 *
 * 1. Any contradiction => [Verdict.HighRiskContradiction]
 * 2. Any explicit caution signal (with zero contradictions) => [Verdict.CautionVerify]
 * 3. Explicit official-match signal AND zero contradictions (and no caution) => [Verdict.VerifiedOfficialMatch]
 * 4. Otherwise (empty evidence or no matching signals) => [Verdict.InsufficientEvidence]
 */
class VerdictEvaluator(
    private val rules: List<ContradictionRule> = emptyList(),
) {
    fun evaluate(claim: Claim, evidence: List<Evidence>): AnalysisResult {
        val contradictions = rules.flatMap { rule -> rule.evaluate(claim, evidence) }
        val signals = evidence.flatMap { it.signals }

        val hasCautionSignal = signals.any { it.kind == SignalKind.CAUTION }
        val hasOfficialMatchSignal = signals.any { it.kind == SignalKind.OFFICIAL_MATCH }

        val verdict = when {
            contradictions.isNotEmpty() -> Verdict.HighRiskContradiction
            hasCautionSignal -> Verdict.CautionVerify
            hasOfficialMatchSignal -> Verdict.VerifiedOfficialMatch
            else -> Verdict.InsufficientEvidence
        }

        val saferNextStep = when (verdict) {
            Verdict.HighRiskContradiction ->
                "Do not pay, share OTP/PIN, or install files. If money was already sent, call 1930 immediately."
            Verdict.CautionVerify ->
                "Verify independently using an official bank/government app or saved number before acting."
            Verdict.VerifiedOfficialMatch ->
                "Official registry indicators matched with no contradictions found. Still confirm details before paying."
            Verdict.InsufficientEvidence ->
                "Not enough evidence to verify this claim. Do not assume it is safe; check via an official channel."
        }

        return AnalysisResult(
            verdict = verdict,
            claim = claim,
            evidence = evidence,
            contradictions = contradictions,
            saferNextStep = saferNextStep,
        )
    }
}
