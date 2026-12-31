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
6. **Behaviour Signals:** Captures contextual risk indicators (e.g., active screen-share during OTP/banking, call forwarding/MMI state, urgency patterns).
7. **ML Support:** Provides supporting risk scores for ambiguous cases (e.g., Tier 2 warnings, abstention-first deepfake checks). **ML never overrides structural contradictions**, and **LLMs are never used to decide verdicts**.
8. **Optional Hash-Prefix Reputation:** Privacy-preserving lookup using truncated hashes only when needed; never transmits raw user content.
9. **Verdict:** Maps results strictly to `High Risk Contradiction`, `Caution — Verify`, `Verified Official Match`, or `Insufficient Evidence` (never `"Safe"`).

## 2. India Invariants

ScamLens encodes India-specific telecom, banking, and payment invariants as first-class deterministic checks:

- **TRAI DLT Sender Suffixes:** Commercial/institutional SMS headers must align with valid DLT suffixes (`-P` Promotional, `-S` Service, `-T` Transactional, `-G` Government).
- **RBI `.bank.in`:** Official Indian banking web domains migrating to `.bank.in` are treated as authoritative anchors; mismatched domains claiming to be a bank trigger scrutiny or contradiction.
- **TRAI `1600`-Series:** Service and transactional voice calls from regulated financial entities use the `1600`-series numbering plan.
- **UPI Direction & Mandate Rules:** Distinguishes incoming credit claims from outgoing pay/collect requests and recurring AutoPay mandates (amount, frequency, payee VPA, intent parameters).
- **`1930` Recovery:** Golden-Hour recovery workflows integrate the national cybercrime helpline `1930` and immediate bank-channel freeze steps.

## 3. Contradiction Rules (`C1`–`C6`)

| Rule ID | Name | Contradiction Pattern |
| :--- | :--- | :--- |
| **C1** | Channel Mismatch | Claim asserts an official bank, government, or regulated entity, while SMS/call evidence violates TRAI DLT (`-P`/`-S`/`-T`/`-G`) or `1600`-series invariants (e.g., bank message from a 10-digit personal number). |
| **C2** | Domain Sovereignty Mismatch | Claim references an official banking or government portal, while link evidence does not match `.bank.in`, `.gov.in`/`.nic.in`, or verified official domains. |
| **C3** | Payment-Direction Inversion | Claim promises an incoming credit/refund/prize, while UPI/QR evidence initiates an outgoing debit or collect request. |
| **C4** | Hidden Mandate Escalation | Claim implies a one-time or zero-cost action, while UPI parameters encode a recurring AutoPay mandate. |
| **C5** | Process Impossibility | Claim demands impossible or prohibited official workflows (e.g., "digital arrest", OTP/PIN entry, or screen-sharing for support/verification). |
| **C6** | Artifact-Type Contradiction | Surface claim presents an artifact as a document/invoice/challan/invite, while the payload is an executable APK or malicious action trigger. |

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

### Phase 1 execution boundary (issue #19)

The default tier runs entirely on Android. Bind explicitly to a non-exported isolated service. Send one bounded input per job using asynchronous Binder/AIDL. For streams, pass only a read-only descriptor to bounded bytes. Keep URI grants, content resolution, application state, rule evaluation and network access outside the service. The app must not decode or expand untrusted containers before isolation.

Validate the returned schema, size and request ID before constructing evidence. Use independent client and worker deadlines, close descriptors on all paths and ignore stale callbacks. Release the binding on completion or failure. A client timeout alone does not prove the worker stopped. Verify worker termination and successful rebinding in instrumentation tests.

The first adapter wraps `UpiUriParser.parse`. APK, PDF, URL and QR image adapters remain separate work. Other analysis tiers require their own decisions and cannot be invoked automatically on a local failure.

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
