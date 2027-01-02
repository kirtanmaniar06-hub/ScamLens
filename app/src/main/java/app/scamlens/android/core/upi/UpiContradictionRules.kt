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
        if (!PaymentClaims.incoming(claim)) return emptyList()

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
}

/**
 * C4 — Hidden mandate escalation.
 * Fires when the claim implies a one-time or permanently free action while the UPI/QR evidence
 * encodes a recurring AutoPay mandate.
 */
class C4HiddenMandateRule : ContradictionRule {
    override val id: RuleId = RuleId.C4

    override fun evaluate(claim: Claim, evidence: List<Evidence>): List<Contradiction> {
        if (!PaymentClaims.singleCharge(claim)) return emptyList()

        return evidence.mapNotNull { item ->
            if (item.paymentDirection != PaymentDirection.MANDATE_AUTOPAY ||
                item.recurringMandate != true) return@mapNotNull null

            val mandateDetail = item.mandate ?: "recurring AutoPay mandate"
            Contradiction(
                ruleId = RuleId.C4,
                claimSide = claim.claimedAction ?: claim.summary,
                evidenceSide = "UPI payload encodes $mandateDetail",
                explanation = "The claim describes a one-time or zero-cost step, but the UPI payload authorizes a mandate/recurring debit.",
            )
        }
    }
}

/** Look for a payment instruction and its purpose, rather than isolated topic words. */
private object PaymentClaims {
    private fun text(claim: Claim) = listOfNotNull(claim.summary, claim.claimedAction)
        .joinToString(" ").lowercase().replace(Regex("""\s+"""), " ")

    private val advice = Regex(
        """\b(?:never|do not|don't|avoid|beware|scam warning|mat karo)\b|(?:^|\s)(?:न|मत) करें|सावधान""",
    )
    private val action = Regex(
        """\b(?:scan|approve|accept|confirm|authorize|authorise|tap|click)\b|स्कैन|स्वीकार|मंजूर|अनुमति दें""",
    )
    private val excluded = Regex(
        """\b(?:no refund|not a refund|refund nahi|own qr|already received|yesterday|cashback later|baad mein|""" +
            """credit card|refund policy|refund status|cashback offer)\b|रिफंड नहीं|अपना क्यूआर|बाद में""",
    )
    private val benefit = Regex(
        """\bto (?:receive|claim|collect|get)\s+(?:(?:a|your|the)\s+)?""" +
            """(?:(?:₹|rs\.?|inr)\s*\d[\d,.]*(?![\d,.]|\s+(?:discount|off|voucher|coupon|invoice|bill|receipt)\b)""" +
            """|(?:money|payment|cash|funds|refund|credit|cashback|prize|reward|reimbursement)\b)""" +
            """|\bfor (?:your |a )?(?:₹\s*[\d,.]+ )?(?:refund|reward|prize|cashback)\b""" +
            """|(?:₹\s*\d[\d,.]*|पैसे|राशि|इनाम|भुगतान|रिफंड)(?: वापस)? पाने के लिए""" +
            """|(?:₹\s*\d[\d,.]*|paise|inaam|prize|ref[au]nd)(?: wapas)? (?:paane|pane|lene) ke liye\b""",
    )
    private val commitment = Regex(
        """\b(?:one[ -]?time(?! password| code| pin| otp)|once only|pay once|one (?:charge|payment)|""" +
            """single (?:charge|payment)|no (?:renewal|later charges|future charges)|free forever|""" +
            """ek (?:baar|bar)|ek hi payment|renewal nahi|hamesha free)\b""" +
            """|एक बार|सिर्फ एक भुगतान|हमेशा मुफ़?्त|नवीनीकरण नहीं|आगे कोई शुल्क नहीं""",
    )
    private val disclosure = Regex(
        """\b(?:every (?:day|week|month|year)|daily|weekly|monthly|yearly|renews|auto-renews|har (?:mahine|saal)|trial ke baad)\b""" +
            """|हर महीने|हर साल|प्रति माह|परीक्षण के बाद""",
    )

    private val clauseBoundary = Regex("""[!?;।]|\.\s""")

    fun incoming(claim: Claim): Boolean {
        val value = text(claim)
        return !advice.containsMatchIn(value) && !excluded.containsMatchIn(value) &&
            value.split(clauseBoundary).any {
                action.containsMatchIn(it) && benefit.containsMatchIn(it)
            }
    }

    fun singleCharge(claim: Claim): Boolean {
        val value = text(claim)
        return commitment.containsMatchIn(value) && !advice.containsMatchIn(value) &&
            !disclosure.containsMatchIn(value)
    }
}
