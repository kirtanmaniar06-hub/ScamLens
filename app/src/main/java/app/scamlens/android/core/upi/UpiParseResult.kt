package app.scamlens.android.core.upi

import app.scamlens.android.core.ArtifactType
import app.scamlens.android.core.EvaluationSignal
import app.scamlens.android.core.SignalKind
import app.scamlens.android.core.Evidence
import app.scamlens.android.core.PaymentDirection

enum class UpiParseError {
    EMPTY_OR_BLANK,
    OVERSIZED_INPUT,
    UNSUPPORTED_SCHEME_OR_HOST,
    MALFORMED_URI,
    INVALID_PERCENT_ENCODING,
    DUPLICATE_PARAMETER,
    MISSING_PAYEE_VPA,
    INVALID_PAYEE_VPA,
    INVALID_AMOUNT,
    INVALID_CURRENCY,
    INVALID_MANDATE_PARAMS,
}

data class UpiMandateParams(
    val mandateName: String? = null,
    val amountRule: String? = null,
    val recurrence: String? = null,
    val recurrenceValue: String? = null,
    val recurrenceType: String? = null,
    val validityStart: String? = null,
    val validityEnd: String? = null,
    val purpose: String? = null,
    val revocable: Boolean? = null,
) {
    fun isRecurring(): Boolean {
        val recur = recurrence?.trim()?.uppercase()
        return recur != null && recur != "ONETIME"
    }

    fun toSummary(): String = buildString {
        append("mandate")
        recurrence?.let { append(" recur=$it") }
        amountRule?.let { append(" amrule=$it") }
        validityStart?.let { append(" start=$it") }
        validityEnd?.let { append(" end=$it") }
        purpose?.let { append(" purpose=$it") }
        revocable?.let { append(" rev=${if (it) "Y" else "N"}") }
    }
}

data class UpiPayload(
    val direction: PaymentDirection,
    val payeeVpa: String,
    val payeeName: String? = null,
    val amount: String? = null,
    val currency: String? = null,
    val note: String? = null,
    val transactionRef: String? = null,
    val merchantCode: String? = null,
    val orgId: String? = null,
    val signature: String? = null,
    val mandate: UpiMandateParams? = null,
)

sealed interface UpiParseResult {
    data class Success(
        val payload: UpiPayload,
        val evidence: Evidence,
    ) : UpiParseResult

    data class Failure(
        val error: UpiParseError,
        val detail: String,
    ) : UpiParseResult
}

/** Keep ambiguous linked UPI requests visible without trusting any partial fields. */
fun UpiParseResult.evaluationEvidence(): Evidence? = when (this) {
    is UpiParseResult.Success -> evidence
    is UpiParseResult.Failure -> when (error) {
        UpiParseError.DUPLICATE_PARAMETER, UpiParseError.INVALID_MANDATE_PARAMS -> Evidence(
            artifactType = ArtifactType.QR_UPI,
            signals = listOf(EvaluationSignal(SignalKind.CAUTION,
                "Payment details are ambiguous or unsupported. Verify the request independently.")),
        )
        else -> null
    }
}
