# Distribution (summary)

Decision: website + APK for now. No Play Store yet.

## Facts checked Dec 2026
- Play Console: US$25 one-time (~Rs 2,325-2,350), no annual fee, unlimited apps, free app = no service fee.
- Personal account: ID verification, 12 testers / 14 days closed testing before production.
- Website sideload risk: Play Protect Enhanced Fraud Protection India blocks sideloaded APKs requesting SMS/notification access; restricted settings gates listener/accessibility; developer verification rollout 2027 may require registration ($25) or advanced flow with 24h wait.
- Chrome Web Store extension later: $5 one-time; Edge/AMO free.

## Implication
Task 18 empirical sideload test gates alert design. If blocked, options: share-sheet/manual-check-first v1, closed pilot, or revisit $25 Play hybrid. Never teach users to disable Play Protect.

## Website requirements
HTTPS, CSP/HSTS, registrar lock + 2FA, DNSSEC/CAA, published APK SHA-256 + cert fingerprint, signed releases, lookalike-domain monitoring, clear non-claims, install guidance that does not train trojan behaviour.
