# Roadmap

> *ScamLens* is a temporary working name. There is **no fixed timeline**; progress is tracked by completed phases and feature-by-feature PRs.

## Phase 0: Research Gates & Core Prototypes (Parallel)

- [ ] **Roles & ownership docs PR** — Owner: **Dev**
- [ ] **Android skeleton + CI** — Owner: **Dev**
- [ ] **Claim-evidence core + verdict model** — Owner: **Dev**
- [ ] **UPI/QR parser prototype (`C3`/`C4`)** — Owner: **Dev**
- [ ] **Task 18:** Sideload / Play Protect test (verify Play Protect behaviour on sideloaded notification-access APKs) — Owner: **Kirtan**
- [ ] **Task 17:** Alert alternatives (evaluate notification/alert options, including companion-card candidate) — Owner: **Kirtan**
- [ ] **Tasks 19 + 21:** Dataset existence/build + dataset ethics (PII scrubbing, consent, ethical boundaries) — Owner: **Kirtan**
- [ ] **Task 20:** Play policy audit (review permission and policy constraints) — Owner: **Kirtan**
- [ ] **`C1`–`C6` rule specs + adversarial test cases** — Owner: **Kirtan**

## Phase 1: Foundations

- [ ] **App shell, navigation, and design system** — Owner: **Dev**
- [ ] **Verdict + Deep View UI** — Owner: **Dev**
- [ ] **Encrypted local case cache** — Owner: **Dev**
- [ ] **Website + APK download page** — Owner: **Dev**
- [ ] **Isolated-process parser sandbox** — Owner: **Kirtan**
- [ ] **Signed rule-bundle format + verification** — Owner: **Kirtan**
- [ ] **Permission / privacy audit checks in CI** — Owner: **Kirtan**
- [ ] **Dataset v0 + benchmark harness** — Owner: **Kirtan**

## Phase 2: v1 Features (Interleaved in Pairs)

- [ ] **Paste / share / screenshot analyzer** — Owner: **Dev**
- [ ] **APK pre-install check + installed-app audit** — Owner: **Kirtan**
- [ ] **QR + UPI scanner (including AutoPay mandate)** — Owner: **Dev**
- [ ] **SMS / message guard** — Owner: **Kirtan**
- [ ] **Link / URL scanner** — Owner: **Dev**
- [ ] **Call screening + digital-arrest panic mode** — Owner: **Kirtan**
- [ ] **Notification alert UI** *(design from Task 17; gated by Tasks 17 + 18)* — Owner: **Dev**
- [ ] **Screen-share / remote-access shield** — Owner: **Kirtan**
- [ ] **Family co-verification + safe-word** — Owner: **Dev**
- [ ] **Device security audit** — Owner: **Kirtan**
- [ ] **Golden-Hour recovery packet (`1930`)** — Owner: **Dev**
- [ ] **Hidden-instruction / prompt-injection inspector** — Owner: **Kirtan**
- [ ] **Elderly / low-literacy + voice mode** — Owner: **Dev**
- [ ] **Deepfake media checker (abstention-first)** — Owner: **Kirtan**
- [ ] **Community reporting + abuse resistance** — Owner: **Kirtan**

## Phase 3: Hardening & Sign-off

- [ ] **OEM performance / battery testing** — Owner: **Dev**
- [ ] **Release pipeline + reproducible builds** — Owner: **Dev**
- [ ] **Website hardening implementation** — Owner: **Dev**
- [ ] **Demo + resume documentation** — Owner: **Dev**
- [ ] **Parser fuzzing + red-team evasion tests** — Owner: **Kirtan**
- [ ] **OWASP MASVS + privacy / network audit** — Owner: **Kirtan**
- [ ] **Final benchmark + false-alarm sign-off** — Owner: **Kirtan**
- [ ] **Incident response / `security.txt`** — Owner: **Kirtan**
- [ ] **Final name, repo visibility, open-source decision, and launch checklist** — Owner: **Both**

## Later

- [ ] **Browser extension (post-v1)** — Owner: **Both**
- [ ] **iOS app (post-extension)** — Owner: **Both**
- [ ] **Open-source decision** — Owner: **Both**
- [ ] **Product / SaaS decision (only if the project proves itself)** — Owner: **Both**
