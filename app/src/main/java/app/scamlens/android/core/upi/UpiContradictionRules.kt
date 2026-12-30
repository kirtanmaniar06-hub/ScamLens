package app.scamlens.android.core.upi

import app.scamlens.android.core.Claim
import app.scamlens.android.core.Contradiction
import app.scamlens.android.core.ContradictionRule
import app.scamlens.android.core.Evidence
import app.scamlens.android.core.PaymentDirection
import app.scamlens.android.core.RuleId

/**
 * C3 — Payment-direction inversion.
 * Fires when the claim promises an incoming credit/refund/prize while the UPI/QR evidence
 * initiates an outgoing debit, collect request, or AutoPay mandate.
 */
class C3PaymentDirectionRule : ContradictionRule {
    override val id: RuleId = RuleId.C3

    override fun evaluate(claim: Claim, evidence: List<Evidence>): List<Contradiction> {
        if (!claimsIncomingMoney(claim)) return emptyList()

        return evidence.mapNotNull { item ->
            val direction = item.paymentDirection ?: return@mapNotNull null
            if (direction == PaymentDirection.INCOMING_CREDIT) return@mapNotNull null

            val directionLabel = when (direction) {
                PaymentDirection.OUTGOING_DEBIT -> "outgoing debit (upi://pay)"
                PaymentDirection.COLLECT_REQUEST -> "collect request (upi://collect)"
                PaymentDirection.MANDATE_AUTOPAY -> "AutoPay mandate registration (upi://mandate)"
                PaymentDirection.INCOMING_CREDIT -> return@mapNotNull null
            }
            val amountDetail = item.amountInr?.let { " of INR $it" }.orEmpty()
            val recipientDetail = item.recipient?.let { " to $it" }.orEmpty()

            Contradiction(
                ruleId = RuleId.C3,
                claimSide = claim.claimedAction ?: claim.summary,
                evidenceSide = "UPI payload initiates $directionLabel$amountDetail$recipientDetail",
                explanation = "Receiving a refund or credit never requires approving a debit QR, collect request, or mandate.",
            )
        }
    }

    private fun claimsIncomingMoney(claim: Claim): Boolean {
        val text = listOfNotNull(claim.summary, claim.claimedAction)
            .joinToString(" ")
            .lowercase()
        return INCOMING_CLAIM_KEYWORDS.any { keyword -> keyword in text }
    }

    private companion object {
        val INCOMING_CLAIM_KEYWORDS = listOf(
            "refund",
            "receive",
            "credit",
            "cashback",
            "prize",
            "reward",
            "reimbursement",
        )
    }
}

/**
 * C4 — Hidden mandate escalation.
 * Fires when the claim implies a one-time, trial, or zero-cost action while the UPI/QR evidence
 * encodes a recurring AutoPay mandate.
 */
class C4HiddenMandateRule : ContradictionRule {
    override val id: RuleId = RuleId.C4

    override fun evaluate(claim: Claim, evidence: List<Evidence>): List<Contradiction> {
        if (!claimsOneTimeOrZeroCost(claim)) return emptyList()

        return evidence.mapNotNull { item ->
            val isMandate = item.paymentDirection == PaymentDirection.MANDATE_AUTOPAY
            val hasRecurringSummary = item.mandate?.let { summary ->
                summary.contains("recur=") && !summary.contains("recur=ONETIME", ignoreCase = true)
            } == true

            if (!isMandate && !hasRecurringSummary) return@mapNotNull null

            val mandateDetail = item.mandate ?: "recurring AutoPay mandate"
            Contradiction(
                ruleId = RuleId.C4,
                claimSide = claim.claimedAction ?: claim.summary,
                evidenceSide = "UPI payload encodes $mandateDetail",
                explanation = "The claim describes a one-time or zero-cost step, but the UPI payload authorizes a mandate/recurring debit.",
            )
        }
    }

    private fun claimsOneTimeOrZeroCost(claim: Claim): Boolean {
        val text = listOfNotNull(claim.summary, claim.claimedAction)
            .joinToString(" ")
            .lowercase()
        return ONE_TIME_CLAIM_KEYWORDS.any { keyword -> keyword in text }
    }

    private companion object {
        val ONE_TIME_CLAIM_KEYWORDS = listOf(
            "one-time",
            "one time",
            "onetime",
            "single",
            "trial",
            "zero-cost",
            "zero cost",
            "free verification",
            "no charge",
        )
    }
}
