# Roadmap

> *ScamLens* is a temporary working name. There is **no fixed timeline**; progress is tracked by completed phases and feature-by-feature PRs.

## Phase 0: Research Gates (Tasks 17–21)

Owner: **Kirtan Maniar** (`@kirtanmaniar06-hub`)

- [ ] **Task 17:** Alert alternatives (evaluate notification/alert options, including companion-card candidate)
- [ ] **Task 18:** Sideload / Play Protect test (verify Play Protect behaviour on sideloaded notification-access APKs)
- [ ] **Task 19:** Dataset existence / build (survey existing datasets and plan dataset construction)
- [ ] **Task 20:** Play policy audit (review permission and policy constraints)
- [ ] **Task 21:** Dataset ethics (define PII scrubbing, consent, and ethical boundaries)

## Phase 1: Foundations

- [ ] Configure branch protection and repository governance
- [ ] Set up CI pipeline (build, lint, unit & property tests)
- [ ] Create Android skeleton (Kotlin + Jetpack Compose)
- [ ] Implement Claim-Evidence Graph core
- [ ] Implement isolated UPI/QR and URL parsers with property-based tests
- [ ] Implement deterministic rule engine (`C1`–`C6` + India invariants)

## Phase 2: v1 Features (Feature-by-Feature PRs)

- [ ] Paste / share / screenshot analyzer
- [ ] QR + UPI analyzer (including AutoPay mandate checks)
- [ ] Link scanner
- [ ] APK checker + installed app audit
- [ ] Notification alert system *(gated by Task 17 & Task 18)*
- [ ] Call screening + panic mode
- [ ] SMS guard
- [ ] Screen-share shield
- [ ] Family co-verification + safe-word
- [ ] Golden-Hour recovery (`1930`)
- [ ] Elderly / voice mode
- [ ] Device audit
- [ ] Hidden-instruction inspector
- [ ] Deepfake checker (abstention-first)
- [ ] Community reporting

## Phase 3: Hardening & Evaluation

- [ ] Hard-negative benchmark evaluation
- [ ] OEM matrix testing (major Indian Android OEMs)
- [ ] Fuzzing for parsers and claim-evidence graph
- [ ] Signed updates & signed rule bundles (with SHA-256, cert fingerprint, SBOM, reproducible builds goal)
- [ ] OWASP MASVS security review

## Later

- [ ] Browser extension (post-v1)
- [ ] iOS app (post-extension)
- [ ] Open-source decision
- [ ] Product / SaaS decision (only if the project proves itself)
