# Contributing to ScamLens

> *ScamLens* is currently **closed source** and open to **authorized collaborators only**.

## Workflow

1. **Branching:** Never commit directly to `main`. Create a dedicated feature branch from `main`:
   - `feat/<short-name>` — new features
   - `fix/<short-name>` — bug fixes
   - `docs/<short-name>` — documentation updates
   - `research/<short-name>` — research notes or spikes
2. **Pull Requests:** Open a PR against `main` using `.github/pull_request_template.md`.
3. **Review:** Owner builds, the other founder reviews, and no self-merges are permitted. Kirtan has final say on security-sensitive changes; Dev has final say on platform/UX.

## PR Checklist

Before requesting review, confirm your PR addresses:

- [ ] **Testing:** Relevant unit, parser, or integration tests added and passing.
- [ ] **Device / OEM:** Tested on target Android device(s)/OEMs where applicable.
- [ ] **Permissions:** Any new or modified Android permissions are justified and documented.
- [ ] **Privacy Impact:** Confirmed zero server storage of user content; privacy filter intact.
- [ ] **Screenshots:** Attached for any UI/UX changes.
- [ ] **False-Positive Risk:** Evaluated against legitimate flows (e.g., valid `.bank.in`, DLT, or standard UPI).

## Code Rules

- **No secrets or user data:** Never commit API keys, signing keys, tokens, or real user data/screenshots.
- **No analytics SDKs without agreement:** Do not add third-party analytics or tracking SDKs without explicit agreement from both founders.
- **Deterministic rules decide verdicts:** ML may support scoring, but must never override structural contradictions. Never use LLMs to decide verdicts. Never output `"Safe"` from absence of evidence.
- **Parser tests:** All isolated parsers (UPI/QR, URL, SMS, APK, hidden instructions) must have comprehensive tests, including property-based tests for untrusted inputs.
- **Pinned dependencies:** All build and runtime dependencies must be pinned to exact versions.
