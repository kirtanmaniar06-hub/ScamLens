# ScamLens

> **Note:** *ScamLens* is a temporary working name. The project is currently **closed source** and in the **research and design phase**, developed feature-by-feature via pull requests.

ScamLens is an **India-first Android cybersecurity project** built for a general audience. Its core idea is **claim-versus-evidence checking**: comparing what a message, call, link, or QR code *claims* against what the underlying technical and official *evidence* actually does—and warning the user before they act or pay.

## Example: Refund Claim vs. QR Evidence

- **Claim:** A message or caller tells the user a refund is being sent and asks them to scan a QR code to receive it.
- **Evidence:** Parsing the UPI QR payload reveals a payment debit/collect or AutoPay mandate request *from* the user's account, not an incoming credit.
- **Outcome:** ScamLens flags a **High Risk Contradiction** and warns the user before payment.

## Core Principles

- **Claim vs. Evidence:** Verdicts are grounded in structural contradictions between surface claims and verifiable technical/official evidence.
- **Verdict Discipline:** Every analysis outputs one of four verdicts:
  - `High Risk Contradiction`
  - `Caution — Verify`
  - `Verified Official Match`
  - `Insufficient Evidence`
  ScamLens **never** outputs `"Safe"` based on the absence of evidence.
- **Local-First & Zero Content Storage:** Processing happens on-device by default with zero server storage of user content. Only non-critical functional data may be stored.
- **Deterministic Rules First:** Deterministic rules decide verdicts. Machine learning supports analysis but never overrides structural contradictions. No LLM verdicts.
- **India Invariants:** Built around Indian telecom and financial rails, including TRAI DLT sender suffixes (`-P`, `-S`, `-T`, `-G`), RBI `.bank.in`, TRAI `1600`-series, UPI direction/mandate rules, and `1930` Golden-Hour recovery.

## Status

- **Current Phase:** Research & design (Phase 0), followed by feature-by-feature PRs.
- **Timeline:** No fixed timeline. Built as a resume-grade cybersecurity engineering project; product/SaaS only if it proves itself.

## Documentation

### Core Docs
- [Product Requirements Document (PRD)](docs/PRD.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Core Claim-Evidence Model](docs/core-model.md)
- [Roadmap](docs/ROADMAP.md)
- [Contributing Guide](CONTRIBUTING.md)
- [Security Policy](SECURITY.md)

### Detailed Research & Specifications
- [Research Index](docs/RESEARCH-INDEX.md)
- [Decisions Log](docs/DECISIONS.md)
- [Exact Feature Specifications](docs/FEATURE-SPECS.md)
- [Scam Catalogue & Case Studies](docs/SCAM-CATALOGUE.md)
- [Out-of-the-Box Feature Ideas](docs/FEATURE-IDEAS.md)
- [Browser Extension Companion](docs/BROWSER-EXTENSION.md)
- [Tools & GitHub Repos](docs/TOOLS-AND-REPOS.md)
- [Security & Threat Model](docs/SECURITY-THREAT-MODEL.md)
- [Evaluation & Dataset Spec](docs/EVALUATION-DATASET.md)
- [Distribution](docs/DISTRIBUTION.md)

## Build & Run Locally

- **JDK:** 17 (Temurin or equivalent)
- **Android Studio:** Ladybug (2024.2) or newer with Android SDK Platform 35 (API 35)
- **Minimum Android SDK:** API 26 (Android 8.0)

1. Open the repository root in Android Studio and let Gradle sync (generates the local wrapper if needed).
2. Or run from the command line (using Gradle 8.11.1 or `./gradlew` once initialized):
   ```bash
   ./gradlew test lint assembleDebug
   ```
3. Run the `app` configuration on an Android emulator or physical device (API 26+).

## Distribution

- **Now:** Website + Android APK (closed source for now).
- **Later:** Browser extension after v1, followed by iOS.

## Team

- **Dev Jaiswal** (`@cynox-66`) — building/platform lead
- **Kirtan Maniar** (`@kirtanmaniar06-hub`) — cybersecurity lead
