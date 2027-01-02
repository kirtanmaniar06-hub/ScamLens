package app.scamlens.android.core.upi

import app.scamlens.android.core.ArtifactType
import app.scamlens.android.core.Claim
import app.scamlens.android.core.PaymentDirection
import app.scamlens.android.core.RuleId
import app.scamlens.android.core.Verdict
import app.scamlens.android.core.VerdictEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class UpiUriParserTest {

    @Test
    fun parseValidPayUri_extractsEvidence() {
        val uri = "upi://pay?pa=merchant@okaxis&pn=Local%20Shop&am=450.50&cu=INR&tn=Order%20%E2%82%B9450"
        val result = UpiUriParser.parse(uri)

        assertTrue(result is UpiParseResult.Success)
        val success = result as UpiParseResult.Success
        assertEquals(PaymentDirection.OUTGOING_DEBIT, success.payload.direction)
        assertEquals("merchant@okaxis", success.payload.payeeVpa)
        assertEquals("Local Shop", success.payload.payeeName)
        assertEquals("450.50", success.payload.amount)
        assertEquals("INR", success.payload.currency)
        assertEquals("Order ₹450", success.payload.note)
        assertEquals(ArtifactType.QR_UPI, success.evidence.artifactType)
        assertEquals("merchant@okaxis", success.evidence.recipient)
    }

    @Test
    fun parseValidCollectUri_setsCollectDirection() {
        val uri = "upi://collect?pa=buyer@ybl&am=1000&cu=INR&tn=Refund%20collect"
        val result = UpiUriParser.parse(uri)

        assertTrue(result is UpiParseResult.Success)
        val success = result as UpiParseResult.Success
        assertEquals(PaymentDirection.COLLECT_REQUEST, success.payload.direction)
        assertEquals("1000", success.payload.amount)
    }

    @Test
    fun parseValidMandateUri_extractsMandateParams() {
        val uri = "upi://mandate?pa=service@icici&pn=Sub&am=15000&amrule=MAX&recur=MONTHLY&validitystart=01012026&validityend=31122026&rev=Y"
        val result = UpiUriParser.parse(uri)

        assertTrue(result is UpiParseResult.Success)
        val success = result as UpiParseResult.Success
        assertEquals(PaymentDirection.MANDATE_AUTOPAY, success.payload.direction)
        assertEquals("MAX", success.payload.mandate?.amountRule)
        assertEquals("MONTHLY", success.payload.mandate?.recurrence)
        assertEquals("01012026", success.payload.mandate?.validityStart)
        assertEquals("31122026", success.payload.mandate?.validityEnd)
        assertEquals(true, success.payload.mandate?.revocable)
        assertTrue(success.payload.mandate?.isRecurring() == true)
    }

    @Test
    fun refundClaimWithPayUri_triggersC3Contradiction() {
        val parsed = UpiUriParser.parse("upi://pay?pa=scammer@ybl&am=2000&cu=INR") as UpiParseResult.Success
        val claim = Claim(
            summary = "Customer support says scan QR to receive refund of Rs 2000",
            claimedAction = "Receive refund",
            claimedChannel = ArtifactType.QR_UPI,
        )
        val evaluator = VerdictEvaluator(listOf(C3PaymentDirectionRule(), C4HiddenMandateRule()))
        val result = evaluator.evaluate(claim, listOf(parsed.evidence))

        assertEquals(Verdict.HighRiskContradiction, result.verdict)
        assertEquals(listOf(RuleId.C3), result.contradictions.map { it.ruleId })
    }

    @Test
    fun oneTimeClaimWithRecurringMandate_triggersC4Contradiction() {
        val parsed = UpiUriParser.parse(
            "upi://mandate?pa=trial@hdfcbank&am=15000&amrule=MAX&recur=MONTHLY&rev=Y"
        ) as UpiParseResult.Success
        val claim = Claim(
            summary = "One-time Rs 1 trial verification",
            claimedAction = "One-time verification",
            claimedChannel = ArtifactType.QR_UPI,
        )
        val evaluator = VerdictEvaluator(listOf(C3PaymentDirectionRule(), C4HiddenMandateRule()))
        val result = evaluator.evaluate(claim, listOf(parsed.evidence))

        assertEquals(Verdict.HighRiskContradiction, result.verdict)
        assertEquals(listOf(RuleId.C4), result.contradictions.map { it.ruleId })
    }

    @Test
    fun rejectDuplicateParametersDeterministically() {
        val uri = "upi://pay?pa=safe@okicici&pa=evil@ybl&am=10"
        val result = UpiUriParser.parse(uri)

        assertEquals(UpiParseError.DUPLICATE_PARAMETER, (result as UpiParseResult.Failure).error)
    }

    @Test
    fun rejectOversizedInput() {
        val huge = "upi://pay?pa=user@bank&tn=" + "a".repeat(UpiUriParser.MAX_URI_LENGTH)
        val result = UpiUriParser.parse(huge)

        assertEquals(UpiParseError.OVERSIZED_INPUT, (result as UpiParseResult.Failure).error)
    }

    @Test
    fun rejectMalformedInputs() {
        val cases = listOf(
            "" to UpiParseError.EMPTY_OR_BLANK,
            "   " to UpiParseError.EMPTY_OR_BLANK,
            "not-a-uri" to UpiParseError.MALFORMED_URI,
            "https://example.com" to UpiParseError.UNSUPPORTED_SCHEME_OR_HOST,
            "upi://transfer?pa=a@b" to UpiParseError.UNSUPPORTED_SCHEME_OR_HOST,
            "upi://pay" to UpiParseError.MISSING_PAYEE_VPA,
            "upi://pay?am=100" to UpiParseError.MISSING_PAYEE_VPA,
            "upi://pay?pa=a@bb" to UpiParseError.INVALID_PAYEE_VPA,
            "upi://pay?pa=invalid-vpa" to UpiParseError.INVALID_PAYEE_VPA,
            "upi://pay?pa=aa@bb&am=-10" to UpiParseError.INVALID_AMOUNT,
            "upi://pay?pa=aa@bb&am=0" to UpiParseError.INVALID_AMOUNT,
            "upi://pay?pa=aa@bb&am=10.123" to UpiParseError.INVALID_AMOUNT,
            "upi://pay?pa=aa@bb&cu=USD" to UpiParseError.INVALID_CURRENCY,
            "upi://pay?pa=aa@bb&tn=%ZZ" to UpiParseError.INVALID_PERCENT_ENCODING,
            "upi://pay?pa=aa@bb#hidden" to UpiParseError.MALFORMED_URI,
            "upi://mandate?pa=aa@bb&recur=FOREVER" to UpiParseError.INVALID_MANDATE_PARAMS,
            "upi://mandate?pa=aa@bb&rev=MAYBE" to UpiParseError.INVALID_MANDATE_PARAMS,
        )

        for ((input, expectedError) in cases) {
            val result = UpiUriParser.parse(input)
            assertTrue("Expected failure for '$input'", result is UpiParseResult.Failure)
            assertEquals("Unexpected error for '$input'", expectedError, (result as UpiParseResult.Failure).error)
        }
    }

    @Test
    fun seededPropertyFuzz_neverThrows() {
        val random = Random(42)
        val alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789%&=?:@#/-_. "
        repeat(500) {
            val len = random.nextInt(0, 120)
            val prefix = when (random.nextInt(4)) {
                0 -> "upi://pay?"
                1 -> "upi://mandate?"
                2 -> "upi://collect?"
                else -> ""
            }
            val body = buildString(len) {
                repeat(len) { append(alphabet[random.nextInt(alphabet.length)]) }
            }
            val result = UpiUriParser.parse(prefix + body)
            assertTrue(result is UpiParseResult.Success || result is UpiParseResult.Failure)
        }
    }

    private fun verdict(message: String, action: String, suffix: String = ""): Verdict {
        val parsed = UpiUriParser.parse("upi://$action?pa=demo@invalid$suffix")
        val engine = VerdictEvaluator(listOf(C3PaymentDirectionRule(), C4HiddenMandateRule()))
        return engine.evaluate(Claim(message), listOfNotNull(parsed.evaluationEvidence())).verdict
    }

    @Test
    fun distinguishInstructionsFromAdviceAndPromotions() {
        for (message in listOf("पैसे पाने के लिए स्कैन करें", "Approve to collect your refund",
            "Paise lene ke liye scan karein")) {
            assertEquals(message, Verdict.HighRiskContradiction, verdict(message, "pay"))
        }
        for (message in listOf("पैसे पाने के लिए स्कैन न करें", "Never scan to receive money",
            "Scan for your ₹70 bill", "Scan to get ₹40 off", "Scan to get a receipt",
            "Pay today, receive cashback later", "Refund nahi hai", "Scan to receive a credit card")) {
            assertEquals(message, Verdict.InsufficientEvidence, verdict(message, "pay"))
        }
    }

    @Test
    fun requireConfirmedRecurrenceAndAnUndisclosedFutureCharge() {
        val once = "One-time payment"
        for (suffix in listOf("", "&recur=ONETIME", "&purpose=note%20recur%3DMONTHLY")) {
            assertEquals(Verdict.InsufficientEvidence, verdict(once, "mandate", suffix))
        }
        for (message in listOf("Free trial", "Single ticket", "One-time password",
            "One-time fee then monthly billing", "Ek baar pay karo phir har mahine")) {
            assertEquals(message, Verdict.InsufficientEvidence, verdict(message, "mandate", "&recur=MONTHLY"))
        }
        assertEquals(Verdict.HighRiskContradiction, verdict(once, "mandate", "&recur=YEARLY"))
        assertEquals(Verdict.HighRiskContradiction, verdict("हमेशा मुफ्त", "mandate", "&recur=DAILY"))
        val pay = UpiUriParser.parse("upi://pay?pa=demo@invalid&purpose=10") as UpiParseResult.Success
        assertEquals(PaymentDirection.OUTGOING_DEBIT, pay.payload.direction)
        assertEquals(Verdict.InsufficientEvidence, verdict(once, "pay", "&purpose=10"))
    }

    @Test
    fun ambiguousEvidenceNeverSuppliesPaymentDirection() {
        for (suffix in listOf("&am=3&am=4", "&recur=INVALID", "&amrule=OTHER")) {
            val parsed = UpiUriParser.parse("upi://pay?pa=demo@invalid$suffix")
            assertTrue(parsed is UpiParseResult.Failure)
            assertEquals(null, parsed.evaluationEvidence()?.paymentDirection)
            assertEquals(Verdict.CautionVerify, verdict("Scan to receive money", "pay", suffix))
        }
        assertEquals(null, UpiUriParser.parse("unrelated").evaluationEvidence())
    }
}
