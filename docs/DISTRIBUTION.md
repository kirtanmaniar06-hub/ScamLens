# Distribution (summary)

Decision: website + APK for now. No Play Store yet.

## Facts checked Dec 2026
- Play Console: US$25 one-time (~Rs 2,325-2,350), no annual fee, unlimited apps, free app = no service fee.
- Personal account: ID verification, 12 testers / 14 days closed testing before production.
- Website sideload risk: Play Protect Enhanced Fraud Protection India blocks sideloaded APKs requesting SMS/notification access; restricted settings gates listener/accessibility; developer verification rollout 2027 may require registration ($25) or advanced flow with 24h wait.
- Chrome Web Store extension later: $5 one-time; Edge/AMO free.

## Task 18 — Sideload test and Play Protect appeal

**Decision:** Keep website + signed APK distribution. If a Play Protect block appears erroneous after review, use Google's official developer appeal as the preferred response. [Issue #8](https://github.com/kirtanmaniar06-hub/ScamLens/issues/8) remains open until the team records device results. No installation outcome or Google approval is assumed.

1. **Test in India.** Keep Play Protect enabled on a physical device. Compare a signed, minimal control app with a notification-listener test build through the intended website download flow. Use synthetic test notifications only.
2. **Identify the blocker.** Record installation, notification-access activation and receipt of a test notification separately. A scan prompt, an installation block and a restricted setting after installation are different outcomes. If installation succeeds without a Play Protect warning, no appeal is needed for that run.
3. **Review the exact build.** Match the warning against [Google's developer guidance](https://developers.google.com/android/play-protect/warning-dev-guidance). Check declared permissions, disclosure, explicit consent for notification access and separate consent for any dismissal feature. Fix actual policy issues and retest. Never ask users to disable protection.
4. **Appeal a suspected error.** If the warning persists and the team can explain why it appears incorrect, use the [Play Protect appeals form](https://support.google.com/googleplay/android-developer/contact/protectappeals). Prepare the contact email, package name, SHA-256 of the exact APK submitted to VirusTotal, and the supporting explanation. Obtain explicit clearance before sharing any binary externally. Exclude private builds, secrets and user data. Google does not pre-approve future designs or promise a reply.
5. **Retest and decide.** Repeat the original test with the same artifact and record the outcome. Silence is not approval. If the block persists, keep the affected rollout on hold and review manual sharing, a closed pilot or a distribution change with both founders. An appeal alone does not clear the release gate.

### Evidence for issue #8

For each run, record date, device/OEM, Android build, Play Protect status, installation source, package/version and APK SHA-256. Include exact warning text, access status, test result, appeal status if applicable and the next decision. Keep screenshots private and redact identifiers. Share only sanitized findings in the issue report.

## Website requirements
HTTPS, CSP/HSTS, registrar lock + 2FA, DNSSEC/CAA, published APK SHA-256 + cert fingerprint, signed releases, lookalike-domain monitoring, clear non-claims, install guidance that does not train trojan behaviour.
