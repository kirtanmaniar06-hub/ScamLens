# `core/` Package Boundary

Intended responsibilities per `docs/ARCHITECTURE.md`:

- **Isolated parsers:** Strict, bounded parsing of untrusted inputs (UPI/QR, URLs, SMS/call metadata, APKs, OCR/hidden text).
- **Claim-evidence graph:** Normalization of extracted claims and technical/official evidence into typed graph nodes and edges.
- **Deterministic rule engine:** Evaluation of `C1`–`C6` contradiction rules and India invariants (TRAI DLT `-P`/`-S`/`-T`/`-G`, RBI `.bank.in`, TRAI `1600`-series, UPI direction/mandate rules).
- **Verdict model:** Four-state verdict taxonomy (`High Risk Contradiction`, `Caution — Verify`, `Verified Official Match`, `Insufficient Evidence`; never `"Safe"` from absence of evidence).
- **Behaviour & ML support:** Supporting signals only; ML never overrides structural contradictions and LLMs never decide verdicts.

No Android UI or network/storage I/O belongs in `core/`.
