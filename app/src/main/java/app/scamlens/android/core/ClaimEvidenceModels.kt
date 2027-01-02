package app.scamlens.android.core

enum class RuleId {
    C1, // Channel mismatch
    C2, // Domain sovereignty mismatch
    C3, // Payment-direction inversion
    C4, // Hidden mandate escalation
    C5, // Process impossibility
    C6, // Artifact-type contradiction
}

enum class PaymentDirection {
    INCOMING_CREDIT,
    OUTGOING_DEBIT,
    COLLECT_REQUEST,
    MANDATE_AUTOPAY,
}

enum class ArtifactType {
    TEXT,
    URL,
    QR_UPI,
    APK,
    PDF,
    IMAGE,
    CALL,
    SMS,
}

enum class SignalKind {
    OFFICIAL_MATCH,
    CAUTION,
}

data class EvaluationSignal(
    val kind: SignalKind,
    val reason: String,
)

/**
 * What the message, call, link, or QR code claims to be or do.
 */
data class Claim(
    val summary: String,
    val claimedEntity: String? = null,
    val claimedAction: String? = null,
    val claimedChannel: ArtifactType? = null,
)

/**
 * Technical or official evidence observed by isolated parsers.
 * All fields are optional/nullable because real-world evidence is often partial.
 */
data class Evidence(
    val sender: String? = null,
    val domain: String? = null,
    val paymentDirection: PaymentDirection? = null,
    val amountInr: String? = null,
    val recipient: String? = null,
    val mandate: String? = null,
    val artifactType: ArtifactType? = null,
    val signals: List<EvaluationSignal> = emptyList(),
    // Null when recurrence is absent or the action cannot establish a mandate.
    val recurringMandate: Boolean? = null,
)

/**
 * Structural mismatch between [claimSide] and [evidenceSide] triggered by a deterministic rule.
 */
data class Contradiction(
    val ruleId: RuleId,
    val claimSide: String,
    val evidenceSide: String,
    val explanation: String,
)

/**
 * Complete output of evaluating a [claim] against collected [evidence].
 */
data class AnalysisResult(
    val verdict: Verdict,
    val claim: Claim,
    val evidence: List<Evidence>,
    val contradictions: List<Contradiction>,
    val saferNextStep: String,
)
