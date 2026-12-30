# `data/` Package Boundary

Intended responsibilities per `docs/ARCHITECTURE.md`:

- **Privacy filter & redaction:** In-RAM PII redaction before any local caching or optional lookup.
- **Ephemeral local case cache:** Android Keystore-encrypted local cache with TTL and one-tap delete; zero server storage of user content.
- **Signed rule-bundle & registry storage:** Verification and local persistence of signed rule/invariant packs (Ed25519 / TUF-style anti-rollback).
- **Optional minimal-indicator reputation:** Hash-prefix lookup only (never raw user content).

No rule evaluation or UI state belongs in `data/`.
