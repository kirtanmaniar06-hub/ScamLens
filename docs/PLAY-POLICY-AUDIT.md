# ScamLens • Android permissions and Google Play policy audit

**Policy audit · 31 December 2026 · [Issue #11, Task 20](https://github.com/kirtanmaniar06-hub/ScamLens/issues/11)**

**Recommendation** — Ship a manual check flow that works without notification access. Use Android sharing, selected files and pasted text. Offer a camera scan only when requested. Prototype notification and call protection separately. Use an ordinary ScamLens notification or in-app card for warnings. Keep original alerts intact.

## What was reviewed

The [PRD](https://github.com/kirtanmaniar06-hub/ScamLens/blob/main/docs/PRD.md) covers message protection, APK checks, installed-app auditing and call screening. The [feature specifications](https://github.com/kirtanmaniar06-hub/ScamLens/blob/main/docs/FEATURE-SPECS.md) already favor narrow permissions. The [distribution decision](https://github.com/kirtanmaniar06-hub/ScamLens/blob/main/docs/DECISIONS.md) is website plus signed APK, with no current Play launch.

The [Android skeleton in PR #13](https://github.com/kirtanmaniar06-hub/ScamLens/blob/chore/android-skeleton-ci/app/src/main/AndroidManifest.xml) requested zero permissions and disabled backup when reviewed. This is a source manifest on an open branch. A merged release manifest, device behavior, SDK traffic and store eligibility remain unverified.

## Three separate checks

| Check | What it decides | Consequence |
| --- | --- | --- |
| Android | What an installed app may do through permissions, roles and special access | Users may decline or revoke access. Manual checks must remain usable. |
| Play Protect in India | Whether an internet-sideloaded build is allowed to install | A declared notification listener, accessibility service or sensitive SMS access can trigger blocking before any opt-in. Test the exact signed build under [#8](https://github.com/kirtanmaniar06-hub/ScamLens/issues/8). |
| Google Play distribution | Whether the submitted feature, disclosures and declarations meet store policy | Applies to a future Play submission. Permission grants and successful sideloads do not establish Play approval. |

Sources — [Google India rollout](https://blog.google/intl/en-in/products/launching-enhanced-fraud-protection-pilot-in-india/) · [Play Protect developer guidance](https://developers.google.com/android/play-protect/warning-dev-guidance) · [Android restricted settings](https://support.google.com/android/answer/12623953)

## Feature decisions

The recommendations below are project defaults for review. A feature excluded from v1 may have permitted uses in other products.

| Feature | Platform and policy boundary | Proposed ScamLens decision |
| --- | --- | --- |
| Notification previews | Android requires user-enabled listener access. Declare the service protected by `android.permission.BIND_NOTIFICATION_LISTENER_SERVICE`. Android 15 can redact OTP content for untrusted listeners. | Gate on #8 and [#9](https://github.com/kirtanmaniar06-hub/ScamLens/issues/9). Explain access before opening settings. Filter excluded apps and sensitive previews locally. Treat missing content as unknown. |
| Warning notifications | On Android 13+, ordinary notifications need `POST_NOTIFICATIONS`. Listener access does not grant posting rights. Channel settings can suppress alerts. | Request at feature activation. Show a generic lock-screen message and details after unlock. If alerts are unavailable, show status in the app and keep manual scans available. |
| Dismissal and replacement | Android documents `cancelNotification(key)` for a dismissal made through the listener UI. Google flags hiding notifications without prior consent. A listener receives posted events and cannot guarantee interception or placement. | Keep the original and show a separate branded warning. Defer automated cancellation. If adding a dismiss control later, require an explicit per-item action, handle grouped alerts carefully and never impersonate the source app. |
| Direct SMS and call logs | Play restricts these permission groups to eligible default handlers or approved exceptions. The anti-smishing exception requires demonstrated protection. Play also limits deriving equivalent restricted data through alternate APIs. | Exclude SMS and call-log permissions. Do not reconstruct an inbox or call history from notifications. Before a Play release, review any automatic SMS-preview feature specifically. User-selected text remains the fallback. |
| Call screening | On Android 10+, the user selects a screening app through `ROLE_CALL_SCREENING`. Protect the service with `BIND_SCREENING_SERVICE`. Incoming calls require a response within five seconds of binding. Basic screening does not require `READ_CALL_LOG`. | Optional caller warning only. Use local information, allow the call on uncertainty or timeout, and avoid recording, contact imports or call history. A number prefix alone cannot prove fraud. Test role loss and unsupported calls. |
| Targeted package visibility | Apps targeting Android 11+ have filtered visibility. Use `<queries>` for needed packages, intent signatures or providers outside automatic visibility. | Inspect explicitly selected APK files first. Limit installed-app checks to documented targets. Display “Could not verify” when visibility is incomplete. Never report a complete device audit from partial results. |
| Broad package visibility | Google treats the installed-app inventory as sensitive. `QUERY_ALL_PACKAGES` requires a qualifying core purpose, proof that narrower methods are inadequate and a Play declaration. Antivirus is an example, not automatic eligibility. | Exclude from v1. Revisit only with an inventory-specific justification and separate review. Do not transmit installed-app lists. |
| Accessibility | Google Play requires declarations for covered services. Non-accessibility tools face prominent disclosure and consent requirements. Disallowed autonomous actions and surveillance remain restricted. | No AccessibilityService for screen reading, tapping buttons, monitoring chats or capturing payment screens. Provide a user-initiated check instead. |
| Overlays and full-screen alerts | `SYSTEM_ALERT_WINDOW` requires special access. Overlays create tapjacking risk. Full-screen intents have separate Android and Play restrictions, with automatic eligibility centered on alarm and calling use cases. | Exclude both from fraud warnings. The companion card should live in ScamLens or an ordinary notification. Never draw over a bank approval screen. |

## Privacy and user choice

**Suggested wording before notification access** — “Android can give ScamLens access to notification text from many apps, including private messages. ScamLens checks previews on this phone for suspicious links and payment requests. You choose which apps it checks. You can turn access off and still share an item manually.”

Use this wording only after verifying it matches the shipped build. Offer **Continue** and **Use manual checks** before opening system settings. Explain the scope Android grants separately from filters enforced by ScamLens. Require fresh approval for any new purpose. Keep raw content out of logs, analytics, crash reports, backups and servers. Explain any optional external lookup separately before sending an indicator. Clear temporary evidence on revocation. For Play submission, reconcile the privacy policy, Data safety answers, listing, declarations and SDK behavior.

## Handoff to [#21](https://github.com/kirtanmaniar06-hub/ScamLens/issues/21) • Proposed CI checks

- Inspect the merged manifest and packaged release for each variant, including library contributions. Compare against a reviewed allowlist. Require a feature, purpose, fallback and owner for each addition.
- Flag SMS and call-log groups, `QUERY_ALL_PACKAGES`, `SYSTEM_ALERT_WINDOW`, `USE_FULL_SCREEN_INTENT` and unexpected contacts, microphone or storage access. Review `<queries>` separately for broad intent patterns.
- Inspect service actions, exported state and binding guards. Checking only `<uses-permission>` misses listener, accessibility and call-screening services. Reject unapproved services and missing guards.
- Check backup settings, transfer exclusions, new SDKs and network destinations. Use synthetic secrets in tests and inspect logs and network captures. Manifest checks alone cannot establish consent or prove privacy.
- Test the checks against a clean build and deliberately noncompliant test manifests. Fail on unexpected additions. No production permission changes are proposed here.

## Validation before release

| Test | Expected behavior |
| --- | --- |
| India sideload with Play Protect enabled | Record exact build, installer, Android/OEM, warning and outcome. Separate installation failure from settings restrictions. Follow [PR #30](https://github.com/kirtanmaniar06-hub/ScamLens/pull/30) for suspected errors. Never disable protections. |
| Denied listener, disabled alerts, hidden preview or revoked access | Manual check works, no original alert is dismissed, no missing fields are invented and the user sees the limitation. |
| Synthetic OTP, reset link and grouped messages | No secrets retained or transmitted. No grouped alert removed. |
| Call role unavailable, revoked or slow lookup | No call-log request. Allow uncertain calls and verify response within the platform deadline. |
| Hidden package or absent signer evidence | Report partial coverage. Avoid a verified match without trusted evidence. |

**Open decisions** — Record the physical-device findings in #8, choose the alert UX in #9 and implement enforcement in #21. Recheck policies before distribution. This document records a design review only.

## Official references

- [Notification listener and dismissal](https://developer.android.com/reference/android/service/notification/NotificationListenerService) · [Notification posting](https://developer.android.com/develop/ui/compose/notifications/notification-permission) · [OTP redaction](https://developer.android.com/about/versions/15/behavior-changes-all)
- [SMS and call-log restrictions](https://support.google.com/googleplay/android-developer/answer/10208820) · [Sensitive permissions and secondary access](https://support.google.com/googleplay/android-developer/answer/9888170) · [User data and consent](https://support.google.com/googleplay/android-developer/answer/10144311)
- [Call screening role and timing](https://developer.android.com/reference/android/telecom/CallScreeningService) · [Android 10 screening](https://developer.android.com/develop/connectivity/telecom/dialer-app/screen-calls)
- [Targeted queries](https://developer.android.com/training/package-visibility/declaring) · [Broad package visibility policy](https://support.google.com/googleplay/android-developer/answer/10158779)
- [Accessibility policy](https://support.google.com/googleplay/android-developer/answer/10964491) · [Overlay permission](https://developer.android.com/reference/android/Manifest.permission#SYSTEM_ALERT_WINDOW) · [Tapjacking](https://developer.android.com/privacy-and-security/risks/tapjacking) · [Full-screen intents](https://support.google.com/googleplay/android-developer/answer/13392821) · [Device interference policy](https://support.google.com/googleplay/android-developer/answer/9888379)
