# Product Requirements Document (PRD)

> *ScamLens* is a temporary working name.

## 1. Problem

Everyday Android users in India face high-velocity scams delivered over SMS, WhatsApp, voice calls, QR codes, links, and sideloaded APKs. Attackers rely on social engineering claims ("refund incoming", "KYC expired", "digital arrest", "pending challan") that directly contradict the underlying technical reality (debit QR codes, fake sender IDs, malicious APKs, or screen-sharing + OTP harvesting). Existing tools either rely on opaque blocklists that miss novel attacks or label unflagged items as "safe" when evidence is simply missing.

## 2. Audience

- **Primary:** General-audience Android users in India.
- **Secondary:** Vulnerable and elderly users supported via simplified voice/elderly mode and family co-verification.

## 3. Goals

1. **Claim-versus-evidence verification:** Detect structural contradictions between what an interaction claims and what its technical/official evidence actually does, before the user pays or grants access.
2. **Local-first privacy:** Keep user content on-device with zero server storage of user content (only non-critical functional data may be stored).
3. **Deterministic, explainable verdicts:** Rules decide verdicts; ML supports without overriding structural contradictions; no LLM verdicts.
4. **Engineering quality:** Build a resume-grade cybersecurity project through disciplined, feature-by-feature PRs. Product/SaaS only if it proves itself. No fixed timeline.

## 4. Non-Goals & Non-Claims

ScamLens explicitly does **not** claim or attempt to provide:

- **No live deepfake certainty:** Deepfake analysis is abstention-first and never presented as definitive proof.
- **No prompt-injection prevention in other AI:** Securing third-party AI assistants or chatbots against prompt injection is out of scope.
- **No on-chain drainer simulation:** Web3/crypto transaction simulation and on-chain drainer analysis are out of scope.
- **No guaranteed recovery:** Golden-Hour workflows assist with rapid reporting (e.g., `1930`), but cannot guarantee fund recovery.
- **No `"Safe"` verdict:** Absence of evidence never produces a `"Safe"` label.

## 5. Verdict Taxonomy

| Verdict | Meaning | When Used |
| :--- | :--- | :--- |
| `High Risk Contradiction` | Hard structural mismatch between claim and evidence | A deterministic rule (e.g., refund claim vs. debit QR, official bank claim vs. non-`.bank.in`/invalid DLT) fires |
| `Caution — Verify` | Suspicious signals or partial mismatch without definitive contradiction | Behavioural/ML risk signals, unverified urgency, or ambiguous metadata requiring manual verification |
| `Verified Official Match` | Claim matches verified official invariants | Sender/domain/entity matches verified official registries (e.g., `.bank.in`, TRAI `1600`-series, valid DLT header) with no contradictions |
| `Insufficient Evidence` | Not enough verifiable data to confirm or refute | Input lacks inspectable evidence; **never** reported as `"Safe"` |

## 6. Scope & Features

### v1 Features (Android)

1. **Paste / Share / Screenshot Analyzer:** Inspect text, shared messages, and screenshots via on-device OCR and isolated parsers.
2. **QR + UPI Analyzer (incl. Mandate):** Parse UPI URIs, direction (pay vs. collect), and AutoPay mandate parameters before payment.
3. **Link Scanner:** Inspect URLs against official domain invariants (e.g., `.bank.in`) and optional opt-in checks.
4. **APK Checker + Installed Audit:** Static inspection of APK files and audit of installed apps for high-risk permissions/sideloads.
5. **Notification Alert System:** Timely warnings on incoming notifications *(pending Research Task 17)*.
6. **Call Screening + Panic Mode:** Screen suspicious calls (e.g., non-`1600` institutional claims) and provide an immediate panic mode to interrupt active coercion.
7. **SMS Guard:** Validate SMS claims against TRAI DLT sender suffixes (`-P`, `-S`, `-T`, `-G`) and official patterns.
8. **Screen-Share Shield:** Detect active screen-sharing during sensitive banking/OTP flows and warn the user.
9. **Family Co-Verification + Safe-Word:** Allow trusted family members to co-verify high-risk actions and use a shared safe-word against impersonation.
10. **Golden-Hour Recovery:** Guided rapid-response workflow centered on `1930` and bank freeze steps.
11. **Elderly / Voice Mode:** Simplified, voice-assisted interface for low-literacy or elderly users.
12. **Device Audit:** Check device posture (e.g., call forwarding/MMI status, accessibility abuse, unknown-sources state).
13. **Hidden-Instruction Inspector:** Detect hidden, zero-width, or obfuscated instructions in shared text/documents.
14. **Deepfake Checker (Abstention-First):** Conservative media check that abstains when signal quality is insufficient.
15. **Community Reporting:** Privacy-preserving submission of scam indicators without storing raw user content.

### Later (Post-v1)

- Browser extension (after v1)
- iOS app (after browser extension)
- International expansion (beyond India invariants)

## 7. Scam Tiers

| Tier | Objective | Covered Scenarios |
| :--- | :--- | :--- |
| **Tier 1 — Prevent** | Block or warn before irreversible action | Refund QR, residual collect, AutoPay mandate, fake bank/KYC SMS, APK trojan, MMI call forwarding, fake challan, WhatsApp GhostPairing |
| **Tier 2 — Warn** | Surface clear caution signals | Deepfake investment, fake customer care, job/task/mule scams, predatory loan apps, tampered QR stickers, fake chatbots, pension impersonation |
| **Tier 3 — Interrupt / Recover** | Break active social-engineering loops & guide recovery | Digital arrest, voice-clone impersonation, screen-share + OTP theft, sextortion, SIM swap, fake courier |
| **Tier 4 — Out of Scope** | Explicitly excluded | Prompt injection in other AI, child safety/gaming/betting, on-chain crypto drainers |

## 8. Requirements

### Functional Requirements

- Parse untrusted inputs (text, screenshots, QR/UPI, URLs, APKs) in isolated parsers.
- Construct a local claim-evidence graph linking extracted claims to technical/official evidence.
- Evaluate deterministic contradiction rules (`C1`–`C6`) and India invariants before any ML scoring.
- Render clear, actionable verdicts from the four-state taxonomy with plain-language explanations.
- Provide Golden-Hour `1930` recovery guidance when a user reports an active or recent loss.

### Non-Functional Requirements

- **Privacy:** Local-first; zero server storage of user content; only non-critical functional data may be stored.
- **Determinism:** Deterministic rules decide verdicts; ML supports and never overrides structural contradictions; no LLM verdicts.
- **Safety:** Isolated parsing for all untrusted inputs; no on-device WebView detonation; no PDF uploads.
- **Reliability:** Low false-positive rate validated against hard-negative benchmarks and real OEM Android devices.
- **Cadence:** No fixed timeline; quality and verification take precedence over speed.

### Distribution and permission requirements

- **Distribution.** Distribute the signed Android APK through the official ScamLens website for the India launch. Publish the APK checksum and signing certificate fingerprint. Google Play distribution is outside the current plan.
- **Play Protect.** Keep device protections enabled. If a block appears incorrect after checking the exact build against Google's guidance and fixing any policy issues, use the official developer appeal process. Obtain clearance before sharing a binary externally. An appeal alone does not clear a blocked release.
- **User choice.** Keep paste, share and manual file checks available when monitoring is disabled. Explain each sensitive capability before requesting it and respect refusal or revocation. Notification access and permission to post warnings are separate.
- **Minimum access.** Justify each permission in its feature PR. Use targeted package queries for installed-app checks and the user-selected call screening role for eligible calls. Keep direct SMS and call-log permissions, broad package visibility, accessibility services and system overlays out of the v1 core. Never reconstruct an inbox or call history through another API.
- **Private alerts.** Keep sensitive details off the lock screen and out of logs. Preserve the original notification by default. Never hide another app's notification without prior user consent.

References: [Decision log](DECISIONS.md) · [Play Protect appeal process](https://github.com/kirtanmaniar06-hub/ScamLens/pull/30) · [Permission audit](https://github.com/kirtanmaniar06-hub/ScamLens/pull/31)

## 9. Open Research Tasks (Tasks 17–21)

Owned by **Kirtan Maniar** (`@kirtanmaniar06-hub`):

| ID | Task | Purpose |
| :--- | :--- | :--- |
| **17** | Alert alternatives | Evaluate notification/overlay alert mechanisms (including companion-card candidate) |
| **18** | Sideload / Play Protect test | Test Google Play Protect behaviour on sideloaded APKs, especially notification-access APKs |
| **19** | Dataset existence / build | Survey existing scam/legitimate datasets and plan dataset construction |
| **20** | Play policy audit | Audit Google Play policy constraints for SMS, call, accessibility, and notification permissions |
| **21** | Dataset ethics | Define ethical collection, consent, PII scrubbing, and retention boundaries for datasets |

## 10. Roles & Ownership (50-50 Split)

**Principle:** Kirtan leads cybersecurity, Dev leads building/platform — these are decision rights, not sole workload. Feature ownership is split half-half end-to-end. Owner builds, the other reviews, no self-merges. Kirtan has final say on security-sensitive changes; Dev has final say on platform/UX.

### Phase 0 (Parallel)
- **Dev Jaiswal (`@cynox-66`):** Roles/docs PR; Android skeleton + CI; claim-evidence core + verdict model; UPI/QR parser prototype (`C3`/`C4`).
- **Kirtan Maniar (`@kirtanmaniar06-hub`):** Task 18 sideload/Play Protect test; Task 17 alert alternatives; Tasks 19+21 dataset + ethics; Task 20 Play policy audit; `C1`–`C6` rule specs + adversarial test cases.

### Phase 1 Foundations
- **Dev:** App shell/navigation/design system; verdict + Deep View UI; encrypted local case cache; website + APK download page.
- **Kirtan:** Isolated-process parser sandbox; signed rule-bundle format + verification; permission/privacy audit checks in CI; dataset v0 + benchmark harness.

### Phase 2 Features (Interleaved in Pairs)
Features are built interleaved in pairs so both founders ship in parallel:
- **Dev builds (7):** Paste/share/screenshot analyzer; QR + UPI scanner incl. AutoPay mandate; link/URL scanner; notification alert UI (design from Task 17); family co-verification + safe-word; Golden-Hour recovery packet; elderly/low-literacy + voice mode.
- **Kirtan builds (8):** APK pre-install check + installed-app audit; SMS/message guard; call screening + digital-arrest panic mode; screen-share/remote-access shield; device security audit; hidden-instruction/prompt-injection inspector; deepfake media checker (abstention-first); community reporting + abuse resistance.

### Phase 3 Hardening
- **Dev:** OEM performance/battery testing; release pipeline + reproducible builds; website hardening implementation; demo + resume documentation.
- **Kirtan:** Parser fuzzing + red-team evasion tests; OWASP MASVS + privacy/network audit; final benchmark + false-alarm sign-off; incident response / `security.txt`.
- **Both sign off:** Final name, repo visibility, open-source decision, launch checklist.

## 11. Success Criteria

- Accurate detection of Tier 1–3 claim-versus-evidence contradictions with zero `"Safe"` false assurances.
- Zero server storage of user content verified across all v1 features.
- Deterministic rule engine and parsers covered by unit and property-based tests.
- Hard-negative benchmark and OEM matrix evaluation completed before release.
- Clean, auditable codebase suitable as a resume-grade cybersecurity project.
