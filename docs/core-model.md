# Core Claim-Evidence Model

Pure-Kotlin domain model under `app/src/main/java/app/scamlens/android/core/` with zero Android framework imports.

## Model Diagram

```text
Claim (summary, claimedEntity?, claimedAction?, claimedChannel?)
  +
List<Evidence> (sender?, domain?, paymentDirection?, amountInr?,
                recipient?, mandate?, artifactType?, signals[])
  |
  v
VerdictEvaluator(rules: List<ContradictionRule>)
  |-- runs C1-C6 deterministic rules -> List<Contradiction>
  |-- inspects explicit EvaluationSignals (OFFICIAL_MATCH / CAUTION)
  v
AnalysisResult(
  verdict: Verdict,
  claim: Claim,
  evidence: List<Evidence>,
  contradictions: List<Contradiction>,
  saferNextStep: String
)
```

## Verdict Derivation Rules

| Condition | Derived Verdict | Invariant |
| :--- | :--- | :--- |
| `contradictions.isNotEmpty()` | `HighRiskContradiction` | Any structural contradiction overrides all other signals |
| Zero contradictions + `CAUTION` signal | `CautionVerify` | Only from explicit caution signals, never default |
| Zero contradictions + no caution + `OFFICIAL_MATCH` signal | `VerifiedOfficialMatch` | Requires explicit official-match signal and zero contradictions |
| Empty evidence or no matching signals | `InsufficientEvidence` | Abstains; `"Safe"` does not exist in `Verdict` |

## Integration Points

- **UPI/QR Parser (Issue #7):** Isolated parser populates `Evidence` fields (`paymentDirection`, `amountInr`, `recipient`, `mandate`, `artifactType = ArtifactType.QR_UPI`) from `upi://pay` and `upi://mandate` URIs without touching UI or rule logic.
- **`C1`–`C6` Rule Specs (Issue #12):** Each contradiction rule implements `ContradictionRule` (`id = RuleId.C1..C6`) and returns `List<Contradiction>` with `claimSide`, `evidenceSide`, and plain-language `explanation`.
