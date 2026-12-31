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

## 6. Data & Privacy

- **Zero server storage of user content:** Messages, screenshots, QR payloads, call/SMS logs, and analysis histories are never stored on ScamLens servers.
- **Non-critical functional data only:** Only non-critical functional data (such as app configuration, signed rule-bundle versions, or crash/health telemetry if explicitly consented) may be stored.
- **Privacy filter:** Runs before any optional hash-prefix reputation lookup.

## 7. Signed Updates & Release Integrity

- **Per-release verification:** Every APK release publishes its **SHA-256** checksum and **signing certificate fingerprint**.
- **Signed rule bundles:** Deterministic rule updates and India-invariant registries are cryptographically signed and verified on-device before loading.
- **Reproducible builds:** Targeted as a release integrity goal so published binaries can be independently verified against source.
- **SBOM:** Each release generates a Software Bill of Materials with pinned dependencies.

### Rule bundle protocol for issue #20

**Design status.** Agreed for implementation. This is a limited design inspired by [The Update Framework](https://theupdateframework.github.io/specification/latest/). Full TUF conformance is outside this decision. Rule semantics and adversarial fixtures depend on #12. The APK retains the evaluator and permitted operations. Bundles contain only bounded, schema-validated data for existing operations, such as sender registries, official domains, UPI and mandate conditions or attachment indicators.

1. **Prepare and sign offline.** A Python release tool using `cryptography` produces UTF-8 JSON files, a `manifest.json` and a detached Ed25519 signature over the exact manifest bytes. Include a schema version, strictly increasing integer bundle version, UTC issue and expiry times, compatible engine version range, signer key ID and a list of allowed filenames with byte lengths and SHA-256 digests. Reject duplicate keys, duplicate paths, traversal and unrecognized files. Keep private keys out of Git, CI, release assets and the APK. Use a dedicated rule signing key separate from APK signing.
2. **Distribute.** Initially target GitHub Releases over HTTPS. Use a release location readable by intended clients without embedding private repository credentials. Keep private source separate from any public distribution assets. Publishing assets requires separate release approval. Kotlin WorkManager schedules bounded downloads with retry backoff. Send no messages, payment artefacts, identifiers from cases or scan histories. Detection remains usable when the network is unavailable.
3. **Anchor trust.** Ship trusted public keys and a minimum bundle version with the APK. Treat a key ID only as a lookup hint. Never accept a key supplied by the candidate bundle. For v1, distribute trusted key additions, revocations and revised minimum versions through a signed APK update. Overlap old and new keys during planned rotation. A disconnected installation cannot learn a revocation until it receives that update.
4. **Verify on Android.** Limit input sizes before parsing. Use a maintained Ed25519 verifier tested on the minimum Android API. Verify the signature against an authorized key before trusting manifest fields. Reject invalid time windows, incompatible formats or engines, and versions below the APK floor or the highest accepted version. An identical version and manifest is a no-op. Reject different content at the same version. Validate all payload sizes, digests, schemas and references before activation. Never load scripts or executable code.
5. **Activate and recover.** Stage immutable files in app-private storage excluded from backups. Serialize updates and recheck version at commit time. Commit the active pointer, manifest digest and highest accepted version in one durable transaction after staging. On failure retain the prior verified state. Revalidate on load. If freshness cannot be established, withhold registry-based official matches and continue built-in structural checks. Recover bad rule content by publishing a corrected higher version. Clearing app data or reinstalling loses the local high-water mark, leaving only the APK floor until a fresh update.

**Acceptance tests.** Use disposable test keys and a Python-signed fixture verified by Kotlin. Cover valid activation, altered manifest or payload, unknown and revoked keys, planned rotation, expired metadata, unsupported engine, oversized or missing files, replay, downgrade, concurrent updates, interruption before commit, restart and offline use. Assert failed updates preserve the last accepted version and that stale registries cannot produce an official match.

## 8. Distribution Risk Note

> **Play Protect & Sideloading Risk:** Google Play Protect may flag or block sideloaded APKs that request sensitive permissions—particularly **Notification Access**. Because ScamLens currently plans distribution via website + APK (closed source for now), **Research Task 18** (Sideload / Play Protect test) explicitly gates the notification-access and distribution design before Phase 2 implementation.
