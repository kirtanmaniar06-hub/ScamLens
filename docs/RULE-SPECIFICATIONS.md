# How ScamLens checks a claim against an action

Decision contract for [#12](https://github.com/kirtanmaniar06-hub/ScamLens/issues/12) and [PRD §5](PRD.md). C3 and C4 are the primary research questions. These requirements describe expected behaviour. The examples are synthetic and do not establish accuracy.

## From notification to evidence

1. Apply the privacy filter locally. Skip genuine authentication notifications and strip sensitive values before extraction. A demand to *tell someone* a code can be recognised without retaining the code. Ignore unrelated updates. Never log raw content.
2. Extract the speaker, claimed entity, intent, amount, recipient, timing and requested action using English, Hindi and Hinglish patterns. Preserve negation, quoted advice and renewal disclosures. Treat spelling variants as candidates. Ask for clarification when intent remains unclear.
3. Parse accessible evidence in isolation. Record the source, original action, direction from the user's perspective, amount, currency, payee, recurrence and parse status separately. Keep unknowns missing. A notification mentioning a QR or file does not supply its contents. Offer local scan or explicit share when needed.
4. Evaluate only evidence bound to the same action by a direct reference, a unique attached payload or explicit user pairing. Never join by amount or timing alone. For multiple plausible targets, ask the user to choose. Evaluate each bound action independently and retain every confirmed rule ID.

## When a rule fires

All conditions in the middle column must hold. An exception in the last column prevents that rule from firing. Other independent rules still apply.

| Rule | Required evidence | Exceptions and uncertainty |
|---|---|---|
| C1 · Channel | Direct official sender claim and reliable channel metadata with current, exclusive assignment to an incompatible entity or use. Check entity, channel, date and delegates. | A display name, personal number or missing suffix alone cannot prove impersonation. Never apply voice numbering to SMS or chat. |
| C2 · Domain | Claim of an official destination and evidence establishing unrelated control of the actual destination with delegation excluded. Parse the host, normalise IDNs and compare whole labels against authorised hosts using public suffix boundaries. | Unknown domains, lookalikes, short links and unresolved redirects warrant verification. A brand in the path or a familiar suffix proves nothing. |
| C3 · Direction | The user is instructed to receive money through this action, yet the decoded action asks that user to pay, approve a collect request as payer or grant debit authority. | Exclude the user's own receiving QR, historical credits, unrelated purchases and ambiguous payer roles. Equal amounts are unnecessary. |
| C4 · Recurrence | An explicit single charge or promise of no future charges conflicts with validated recurring debit terms for this action. | Exclude disclosed renewals and one-time mandates. A free trial alone does not promise no renewal. Unknown recurrence cannot fire C4. |
| C5 · Process | A direct demand invokes an impossible official process such as paying to escape digital arrest, or asks the user to disclose an OTP or PIN to another person. | Exclude warnings, quoted reports and local entry into an independently verified app. Urgency or a support request alone is insufficient. |
| C6 · Artifact | The item is presented as a document and bounded static inspection of the same file confirms an installable Android package structure. | An extension, MIME label, ZIP signature or notification preview alone cannot establish APK type. Never install or launch the file. |

### UPI parser handoff

Keep the URI verb separate from mandate attributes even for a pay URI. Validate the combination against a supported schema. Reject duplicate or conflicting fields as ambiguous. Do not silently convert a pay action to AutoPay. If a valid action independently establishes an outgoing payment, C3 can fire even when recurrence is unknown. For C4 require positive evidence of recurrence. Authentication limits belong in dated, signed policy data only after primary-source verification. They never determine direction or recurrence.

## Behaviour and verdicts

Start with an in-memory finite-state machine per consented case. Move from **claim observed** to **related action observed** on a reliable link. Repeated pressure tied to that action can add a caution. Re-evaluate on new evidence and clear context on dismissal, expiry or consent withdrawal. Deduplicate reposts. Never infer browser visits, installs, approvals or payments from notification order. Store no message history for correlation.

Apply the first matching row. Behaviour and optional local ML may supply caution signals only. Neither can override a contradiction. No LLM decides a verdict.

| Priority | Condition | Verdict |
|---|---|---|
| 1 | Any confirmed C1–C6 | High Risk Contradiction |
| 2 | Concrete unresolved warning, such as conflicting mandate fields or related coercion | Caution — Verify |
| 3 | Fresh authoritative evidence binds the claimed identity to the inspected endpoint and all material claims in scope are resolved | Verified Official Match |
| 4 | Everything else, including missing payload alone | Insufficient Evidence |

Explain the claim, observed action, evidence, likely consequence and next step. Limit a verified match to its scope. Never label an interaction safe.

> You were promised ₹5,000 back. This QR asks you to pay ₹5,000. Approving it would send money out of your account. Decline and check the refund in your bank app.

## India-specific evidence and maintenance

Each signed registry entry needs an issuer, primary source, applicable entity and channel, effective dates, exceptions, review deadline and version. Expired, incomplete or conflicting entries cannot establish a match or contradiction. The following sources guide interpretation and do not constitute a complete registry.

- [TRAI adoption schedule](https://www.trai.gov.in/sites/default/files/2025-11/PR_No.135of2025.pdf) covers specific regulated voice callers. Check later directions and applicable deadlines before enabling a channel rule.
- [NPCI BHIM guidance](https://www.npci.org.in/uploads/BHIM_UPI_Guidelines_2026_012a0b1bce.pdf#page=49) distinguishes sharing a receiving QR from scanning to pay.
- [NPCI AutoPay guidance](https://www.npci.org.in/PDF/npci/digital-press-kit/UPI-AutoPay-Brand-Guidelines.pdf#page=11) describes recurrence and validity. UI examples do not define a URI schema.
- [Government fraud advisory](https://www.pib.gov.in/PressReleseDetailm.aspx?PRID=2355644&lang=1&reg=1) covers digital arrest and demands for secrets.

## Evaluation

Use [the synthetic cases](rule-test-cases.csv) as specification checks. Each row describes one independent case with no other signals. Expected rules are confirmed contradictions only. NONE never implies safety. Compare text-only, reputation and traditional rules, contradiction-only, behaviour-only and combined systems on the same held-out cases under the [evaluation protocol](EVALUATION-DATASET.md). Report precision, recall, F1, false alarms, abstention, latency and battery use. Separate authentic pairs from simulations and measure errors by language and rule.
