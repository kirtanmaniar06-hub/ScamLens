package app.scamlens.android.ui.verdict

import app.scamlens.android.core.AnalysisResult
import app.scamlens.android.core.ArtifactType
import app.scamlens.android.core.Claim
import app.scamlens.android.core.VerdictEvaluator
import app.scamlens.android.core.upi.C3PaymentDirectionRule
import app.scamlens.android.core.upi.C4HiddenMandateRule
import app.scamlens.android.core.upi.UpiParseResult
import app.scamlens.android.core.upi.UpiUriParser

/**
 * Sample demo helper for previews, tests, and the clearly labelled Check-tab demo.
 * Runs the real pure-Kotlin evaluator and UPI parser on static sample input.
 */
object SampleAnalysisProvider {
    private val evaluator = VerdictEvaluator(
        rules = listOf(C3PaymentDirectionRule(), C4HiddenMandateRule()),
    )

    fun sampleRefundQrResult(): AnalysisResult {
        val claim = Claim(
            summary = "Message claims: scan QR code to receive a refund of Rs 2,000",
            claimedEntity = "Example Support",
            claimedAction = "Receive refund",
            claimedChannel = ArtifactType.QR_UPI,
        )
        val parsed = UpiUriParser.parse("upi://pay?pa=sample-payee@okaxis&am=2000&cu=INR&tn=Refund")
        val evidence = when (parsed) {
            is UpiParseResult.Success -> listOf(parsed.evidence)
            is UpiParseResult.Failure -> emptyList()
        }
        return evaluator.evaluate(claim, evidence)
    }
}
