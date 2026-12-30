package app.scamlens.android.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VerdictEvaluatorTest {

    private val sampleClaim = Claim(
        summary = "Refund of Rs 500 from customer support",
        claimedEntity = "Example Bank",
        claimedAction = "Receive refund",
        claimedChannel = ArtifactType.QR_UPI,
    )

    private val alwaysContradictC3Rule = object : ContradictionRule {
        override val id: RuleId = RuleId.C3

        override fun evaluate(claim: Claim, evidence: List<Evidence>): List<Contradiction> {
            val hasDebit = evidence.any { it.paymentDirection == PaymentDirection.OUTGOING_DEBIT }
            if (!hasDebit) return emptyList()
            return listOf(
                Contradiction(
                    ruleId = RuleId.C3,
                    claimSide = "Claims incoming refund",
                    evidenceSide = "UPI payload initiates outgoing debit",
                    explanation = "Receiving money never requires scanning a debit QR code.",
                )
            )
        }
    }

    @Test
    fun emptyEvidence_abstainsAsInsufficientEvidence() {
        val evaluator = VerdictEvaluator(rules = listOf(alwaysContradictC3Rule))

        val result = evaluator.evaluate(sampleClaim, emptyList())

        assertEquals(Verdict.InsufficientEvidence, result.verdict)
        assertTrue(result.contradictions.isEmpty())
        assertTrue(result.saferNextStep.isNotBlank())
        assertFalse(Verdict.entries.any { it.name.equals("Safe", ignoreCase = true) })
    }

    @Test
    fun partialEvidenceWithNoSignalsAndNoContradiction_abstainsAsInsufficientEvidence() {
        val evaluator = VerdictEvaluator(rules = listOf(alwaysContradictC3Rule))
        val partialEvidence = Evidence(
            domain = "example.com",
            artifactType = ArtifactType.URL,
        )

        val result = evaluator.evaluate(sampleClaim, listOf(partialEvidence))

        assertEquals(Verdict.InsufficientEvidence, result.verdict)
        assertTrue(result.contradictions.isEmpty())
    }

    @Test
    fun contradictionBlocksVerifiedOfficialMatch() {
        val evaluator = VerdictEvaluator(rules = listOf(alwaysContradictC3Rule))
        val conflictingEvidence = Evidence(
            domain = "official.bank.in",
            paymentDirection = PaymentDirection.OUTGOING_DEBIT,
            amountInr = "500",
            recipient = "scammer@upi",
            signals = listOf(
                EvaluationSignal(
                    kind = SignalKind.OFFICIAL_MATCH,
                    reason = "Matched .bank.in domain",
                )
            ),
        )

        val result = evaluator.evaluate(sampleClaim, listOf(conflictingEvidence))

        assertEquals(Verdict.HighRiskContradiction, result.verdict)
        assertEquals(1, result.contradictions.size)
        assertEquals(RuleId.C3, result.contradictions.first().ruleId)
        assertTrue(result.saferNextStep.contains("1930"))
    }

    @Test
    fun cautionVerifyRequiresExplicitCautionSignal() {
        val evaluator = VerdictEvaluator(rules = listOf(alwaysContradictC3Rule))
        val cautionEvidence = Evidence(
            sender = "VM-EXMPL-P",
            signals = listOf(
                EvaluationSignal(
                    kind = SignalKind.CAUTION,
                    reason = "Urgency language detected without official match",
                )
            ),
        )

        val result = evaluator.evaluate(sampleClaim, listOf(cautionEvidence))

        assertEquals(Verdict.CautionVerify, result.verdict)
        assertTrue(result.contradictions.isEmpty())
    }

    @Test
    fun verifiedOfficialMatchRequiresExplicitSignalAndZeroContradictions() {
        val evaluator = VerdictEvaluator(rules = listOf(alwaysContradictC3Rule))
        val verifiedEvidence = Evidence(
            domain = "support.example.bank.in",
            signals = listOf(
                EvaluationSignal(
                    kind = SignalKind.OFFICIAL_MATCH,
                    reason = "Verified .bank.in domain",
                )
            ),
        )

        val result = evaluator.evaluate(sampleClaim, listOf(verifiedEvidence))

        assertEquals(Verdict.VerifiedOfficialMatch, result.verdict)
        assertTrue(result.contradictions.isEmpty())
        assertEquals(sampleClaim, result.claim)
        assertEquals(listOf(verifiedEvidence), result.evidence)
        assertTrue(result.saferNextStep.isNotBlank())
    }

    @Test
    fun analysisResultCarriesClaimEvidenceMismatchAndNextStep() {
        val evaluator = VerdictEvaluator(rules = listOf(alwaysContradictC3Rule))
        val debitEvidence = Evidence(
            paymentDirection = PaymentDirection.OUTGOING_DEBIT,
            amountInr = "1500",
            recipient = "unknown@upi",
            artifactType = ArtifactType.QR_UPI,
        )

        val result = evaluator.evaluate(sampleClaim, listOf(debitEvidence))

        assertEquals(Verdict.HighRiskContradiction, result.verdict)
        assertEquals(sampleClaim.summary, result.claim.summary)
        assertEquals(1, result.evidence.size)
        assertEquals("Claims incoming refund", result.contradictions.first().claimSide)
        assertEquals("UPI payload initiates outgoing debit", result.contradictions.first().evidenceSide)
        assertTrue(result.contradictions.first().explanation.isNotBlank())
        assertTrue(result.saferNextStep.isNotBlank())
    }
}
