# Security Policy

> *ScamLens* is currently **closed source** and in the research/design phase.

## Reporting a Vulnerability

- **Do not** open public GitHub issues for security vulnerabilities.
- Report vulnerabilities privately to the founders/maintainers:
  - **Kirtan Maniar** (`@kirtanmaniar06-hub`)
  - **Dev Jaiswal** (`@cynox-66`)
- **Acknowledgment:** We aim to acknowledge vulnerability reports within **72 hours**.

## Repository & Key Hygiene

- **No secrets or keys in repo:** Never commit signing keys, keystores, API credentials, or sensitive configuration to the repository.
- **Offline signing-key custody:** Android release signing keys are kept offline with separate encrypted backups.

## Release & Update Integrity

- **Checksums & Fingerprints:** Every APK release publishes its **SHA-256** hash and **signing certificate fingerprint** so users can verify authenticity.
- **Signed rule bundles:** Deterministic rule updates and India-invariant registries are cryptographically signed and verified before application.
- **Isolated parsing:** All untrusted user inputs (QR/UPI payloads, URLs, APKs, text) are processed in isolated parsers without on-device WebView detonation or PDF uploads.

## Incident Response

If a vulnerability or integrity issue is confirmed:

1. **Triage & Contain:** Assess impact and disable or mitigate affected components/rule bundles immediately.
2. **Revoke & Rotate:** Rotate any affected credentials or signing/rule keys if compromise is suspected.
3. **Patch & Verify:** Develop, test, and peer-review the fix on a private/restricted branch.
4. **Publish & Notify:** Release the patched build with updated SHA-256 checksums, certificate fingerprint confirmation, and clear user guidance.
