# Architecture

> *ScamLens* is a temporary working name.

## 1. Processing Pipeline

All user-facing analysis follows a local-first, layered pipeline where deterministic evidence and rules govern the final verdict:

```text
inputs
  -> privacy filter
  -> isolated parsers
  -> claim-evidence graph
  -> deterministic rules
  -> behaviour signals
  -> ML support (never overrides structural contradictions)
  -> optional hash-prefix reputation
  -> verdict
```

### Layer Responsibilities

1. **Inputs:** Paste/share text, screenshots (on-device OCR), QR/UPI payloads, URLs, SMS/call metadata, APK files, installed app metadata.
2. **Privacy Filter:** Strips PII and sensitive tokens before any internal logging or optional hash-prefix lookup. Raw user content never leaves the device for storage.
3. **Isolated Parsers:** Untrusted inputs (UPI URIs, URLs, APKs, text/hidden instructions) are parsed in strict, isolated components with property-tested bounds.
4. **Claim-Evidence Graph:** Normalizes extracted *claims* (e.g., "refund incoming", "official bank KYC") alongside *evidence* (e.g., UPI debit direction, sender suffix, domain, permission set) as structured nodes and edges.
5. **Deterministic Rules (`C1`–`C6` + India Invariants):** Evaluates structural contradictions. If a structural contradiction fires, it decides the verdict.
6. **Behaviour Signals:** Correlate related, consented events in temporary local state. Never infer cross-app actions from timing alone.
7. **ML Support:** Provides supporting risk scores for ambiguous cases (e.g., Tier 2 warnings, abstention-first deepfake checks). **ML never overrides structural contradictions**, and **LLMs are never used to decide verdicts**.
8. **Optional Hash-Prefix Reputation:** Privacy-preserving lookup using truncated hashes only when needed; never transmits raw user content.
9. **Verdict:** Maps results strictly to `High Risk Contradiction`, `Caution — Verify`, `Verified Official Match`, or `Insufficient Evidence` (never `"Safe"`).

## 2. India Invariants

Use [the decision specification](RULE-SPECIFICATIONS.md) to check which Indian rules apply to the entity, channel and date.

- **Sender identity:** Check SMS DLT headers separately from 1600-series voice numbering. A prefix or suffix alone cannot authenticate a sender.
- **Official domains:** Check the actual host against current entity-specific records, including verified delegates. Treat unknown hosts as unverified.
- **UPI Direction & Mandate Rules:** Distinguishes incoming credit claims from outgoing pay/collect requests and recurring AutoPay mandates (amount, frequency, payee VPA, intent parameters).
- **`1930` Recovery:** Golden-Hour recovery workflows integrate the national cybercrime helpline `1930` and immediate bank-channel freeze steps.

## 3. Contradiction Rules (`C1`–`C6`)

| Rule ID | Name | Contradiction Pattern |
| :--- | :--- | :--- |
| **C1** | Channel Mismatch | Reliable channel identity conflicts with the claimed official sender under an applicable exclusive assignment. |
| **C2** | Domain Sovereignty Mismatch | The claimed official destination is demonstrably controlled by an unrelated entity without delegation. |
| **C3** | Payment-Direction Inversion | A promised incoming credit requires the user to authorise an outgoing payment or debit authority for that same action. |
| **C4** | Hidden Mandate Escalation | A one-time or no-future-charge promise conflicts with a confirmed recurring debit mandate. |
| **C5** | Process Impossibility | The sender demands an impossible official procedure or disclosure of a secret to another person. |
| **C6** | Artifact-Type Contradiction | A claimed document is confirmed by isolated inspection to be an executable APK. |

## 4. Alert System (Pending Research Task 17)

- The real-time notification/alert delivery mechanism is **gated by Research Task 17** (owned by Kirtan Maniar).
- **Companion-card candidate:** A non-intrusive companion-card UI pattern is a primary candidate to surface claim-vs-evidence warnings without brittle or policy-risky system overlays.
- Final design will be locked only after Tasks 17, 18, and 20 conclude.

## 5. Sandbox Tiers

| Tier | Execution Mode | Scope |
| :--- | :--- | :--- |
| **Default** | On-device static analysis | All text, QR/UPI, URL structure, APK manifest/permissions, and deterministic rules |
| **Opt-in** | Cloud URL detonation | Isolated server-side inspection of suspicious URLs when explicitly opted in by the user |
| **Async** | Novel APK analysis | Asynchronous static/sandboxed analysis for previously unseen APKs |
| **Never** | Prohibited | **Never** on-device WebView detonation, **never** PDF uploads, **never** LLM verdicts |

## 6. Data & Privacy

- **Zero server storage of user content:** Messages, screenshots, QR payloads, call/SMS logs, and analysis histories are never stored on ScamLens servers.
- **Non-critical functional data only:** Only non-critical functional data (such as app configuration, signed rule-bundle versions, or crash/health telemetry if explicitly consented) may be stored.
- **Privacy filter:** Runs before any optional hash-prefix reputation lookup.

## 7. Signed Updates & Release Integrity

- **Per-release verification:** Every APK release publishes its **SHA-256** checksum and **signing certificate fingerprint**.
- **Signed rule bundles:** Deterministic rule updates and India-invariant registries are cryptographically signed and verified on-device before loading.
- **Reproducible builds:** Targeted as a release integrity goal so published binaries can be independently verified against source.
- **SBOM:** Each release generates a Software Bill of Materials with pinned dependencies.

## 8. Distribution Risk Note

> **Play Protect & Sideloading Risk:** Google Play Protect may flag or block sideloaded APKs that request sensitive permissions—particularly **Notification Access**. Because ScamLens currently plans distribution via website + APK (closed source for now), **Research Task 18** (Sideload / Play Protect test) explicitly gates the notification-access and distribution design before Phase 2 implementation.
