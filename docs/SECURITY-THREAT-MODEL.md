# Security & Threat Model (summary)

Full detail: Mega Report v2 + Gemini security/distribution https://gemini.google.com/app/a4767fb8a67061a5

## STRIDE highlights
- Spoofing: fake notifications/clones/lookalike domains. Trust package name + signing cert, never title/icon. Publish cert SHA-256.
- Tampering: rule/model/update/website hijack. Signed bundles, monotonic versions, reproducible builds, hardened website.
- Repudiation: key theft, report poisoning. Offline key custody, two-reviewer PRs, no unmoderated blacklist.
- Disclosure: logs/crash/analytics leakage. Zero SDKs, redaction, FLAG_SECURE, backup exclusions.
- DoS: zip bombs, malformed files, denial-of-wallet. Isolated parsers, bounds, no embedded paid keys.
- Elevation: parser RCE, PendingIntent deputy, overlay/tapjacking. isolatedProcess, FLAG_IMMUTABLE, exported=false, obscured-touch filtering.

## Standards
OWASP MASVS L1+P minimum, L2+P research-grade. Secure SDLC: branch protection, signed commits, pinned deps/Actions, SBOM, SAST/dependency/secret scanning, fuzz parsers (Jazzer), property tests for UPI/URL/Unicode.
Release: offline signing key, encrypted backups split by founder, SHA-256 + cert fingerprint per release, TUF-style signed rules, kill-switch/rollback.
Privacy proofs: manifest audit CI, network capture audit, zero tracker SDKs, accurate Data Safety.
Duties: DPDP, CERT-In incident reporting, security.txt, responsible disclosure, incident runbook.
