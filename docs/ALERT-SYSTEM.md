# Three-mode alert system

[Issue #9 · Task 17](https://github.com/kirtanmaniar06-hub/ScamLens/issues/9) · [PRD verdicts](PRD.md#5-verdict-taxonomy)

A mode changes how ScamLens presents a verdict. It never changes which rules fire. **Warning** is the default once the user enables alerts. Monitoring requires explicit opt-in. With monitoring off, paste, share and manual checks remain available.

## What the user sees

| Mode | Caution — Verify | High Risk Contradiction | Original notification |
| --- | --- | --- | --- |
| Monitor | Temporary in-app finding | Temporary in-app finding | Preserved. No alert, sound or vibration. |
| Warning | Separate ScamLens card | Separate ScamLens card with evidence and next step | Preserved. Dismissing the card removes only the ScamLens warning. |
| Protection | Same as Warning | Request a prominent alert and offer a review step | Preserved unless the user explicitly dismisses that individual item after review. |

For **Verified Official Match** and **Insufficient Evidence**, do not interrupt the user. Show the result when they check the item in the app. Missing evidence never means “Safe.” Keep findings in memory only for this flow. Drop them on expiry or revocation.

**Example.** A linked QR requests an outgoing payment despite a promise of a refund. The lock screen says “ScamLens · Review a payment request.” After unlock, **View evidence** explains the promised refund, actual payment direction, consequence and safer next step. It never opens the suspicious link or authorizes a payment.

## Notification handling

1. Check monitoring consent, source exclusions and preview availability. Ignore ScamLens's own notifications. Exclude sensitive previews such as OTPs and reset tokens. Do not log or repeat private content.
2. Apply the existing deterministic verdict rules. Group repeated updates to the same case into one card. Repeat the alert only if the finding materially changes.
3. Keep notification access separate from permission to post alerts. If posting is unavailable, show the limitation inside ScamLens and preserve every original. If listener access is unavailable, offer manual checks.
4. In Protection, show **Hide original notification** only after unlock and only for an eligible high-risk item. Confirm the user's choice for that item. Recheck the source key and version before requesting dismissal. If it changed, expired, contains grouped messages, is sensitive, or cannot be dismissed, leave it alone. Removing a notification does not delete a message or stop a transaction.

## Alternatives evaluated

| Option | Decision and trade-off |
| --- | --- |
| In-app finding | Quiet and private. Users must open the app to see it. |
| Companion card | Default. A separate, clearly branded notification preserves access to the original and reduces the cost of a false positive. |
| Heads-up, sound and vibration | Optional in Warning and Protection, subject to channel settings and Do Not Disturb. Reserve prominent interruptions for high-risk findings. Delivery and position are not guaranteed. |
| Automatic replacement | Excluded from v1. The original may appear first. Android documents dismissal as a user action and offers no guaranteed same-slot replacement. Any future automation requires separate review. |
| Overlay or full-screen takeover | Excluded. Avoid covering payment controls or relying on accessibility services or special display access. |

## Validation before rollout

The design is selected. [Device testing #8](https://github.com/kirtanmaniar06-hub/ScamLens/issues/8) and [policy review #11](https://github.com/kirtanmaniar06-hub/ScamLens/issues/11) still govern rollout. These are acceptance tests, not measured results.

- Exercise all three modes against all four verdicts. Verify identical verdicts and the presentation differences above.
- Check denied and revoked permissions, muted channels, a locked phone, repeated events, grouped alerts, OTPs and a source updated during review. No original disappears without a valid per-item action.
- Check a genuine bill and a refund contradiction with inert fixtures. Measure false alerts, duplicate alerts and time to warning. Compare local processing against the [feature budget](FEATURE-SPECS.md) separately from system display latency.
- Confirm that changing mode or disabling monitoring cancels pending dismissal actions. Verify that manual checks remain available offline.

Sources: [Android listener and dismissal API](https://developer.android.com/reference/android/service/notification/NotificationListenerService) · [Notification permission](https://developer.android.com/develop/ui/compose/notifications/notification-permission) · [Play Protect guidance](https://developers.google.com/android/play-protect/warning-dev-guidance)
