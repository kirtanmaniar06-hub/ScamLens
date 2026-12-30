package app.scamlens.android.core

/**
 * Four-state verdict taxonomy for ScamLens claim-versus-evidence analysis.
 * Absence of evidence never produces a "Safe" state.
 */
enum class Verdict {
    HighRiskContradiction,
    CautionVerify,
    VerifiedOfficialMatch,
    InsufficientEvidence,
}
