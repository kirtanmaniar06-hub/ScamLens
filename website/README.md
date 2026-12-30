# ScamLens Static Website (Placeholder)

Plain HTML/CSS landing and APK verification placeholder page.

- **Zero JavaScript frameworks**
- **Zero external CDNs or fonts**
- **Zero analytics or trackers**
- **Domain & hosting status:** Undecided (no deployment, spending, or external accounts created).

## Required Hosting Security Headers

Configure these HTTP response headers before publishing any public APK link:

```text
Strict-Transport-Security: max-age=31536000; includeSubDomains; preload
Content-Security-Policy: default-src 'none'; style-src 'self'; img-src 'self'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'
X-Content-Type-Options: nosniff
Referrer-Policy: no-referrer
Permissions-Policy: camera=(), microphone=(), geolocation=(), interest-cohort=()
```

## Domain & Release Integrity Checklist

Per `docs/DISTRIBUTION.md`:
- Enable HTTPS only (redirect HTTP -> HTTPS).
- Enable registrar lock and 2FA on the domain registrar account.
- Enable DNSSEC and CAA records.
- Publish the exact APK `SHA-256` checksum and signing certificate fingerprint for every release.
- Monitor for lookalike domains.
- Never instruct users to disable Google Play Protect.
