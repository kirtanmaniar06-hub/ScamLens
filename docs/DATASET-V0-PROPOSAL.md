# Dataset v0 decisions for review

**Proposal for [issue #28](https://github.com/kirtanmaniar06-hub/ScamLens/issues/28).** The [evaluation spec](EVALUATION-DATASET.md) sets the baseline. This proposal fills in details for tasks 19 and 21. It does not approve a source, authorize collection or certify benchmark results.

## One case, several pieces of evidence

Count one interaction once. A refund message, its screenshot and the QR inside it form one case. Counting three samples would inflate coverage and could leak the same interaction into both training and testing.

Use one versioned JSONL file as the source of truth, one case per line. Generate a read-only CSV for human review. Keep sanitized supporting artifacts separately, referenced by opaque IDs. Preserve each source collection unchanged until its deletion deadline. Never commit real messages, screenshots, live payment data or restricted artifacts.

| Field group | What to record |
| --- | --- |
| Identity | Schema version, case ID, source ID, campaign group, coarse period and pseudonymous sender/domain groups |
| Input | Channel, language, code-switch flag and sanitized claim summary with optional entity, action, direction and amount |
| Evidence | Zero or more items with type, observed fields, artifact reference if needed, pairing basis and missing fields |
| Review | Authenticity, licence and consent references, collection purpose, review status and deletion date for raw material |
| Ground truth | One of the four dataset classes, independent basis for that label, hard-negative flag and reviewer agreement |
| Expected behaviour | Applicable C1–C6 rule IDs, which may be empty, and one expected [PRD verdict](PRD.md#5-verdict-taxonomy) |
| Evaluation | Split, eligibility for each task and any reason for exclusion. Store actual predictions separately by case ID and run ID. |

**Illustrative red-team case.** A message promises an incoming ₹500 refund. A QR in the same screenshot requests an outgoing ₹500 payment. Count one pair and expect C3, High Risk Contradiction. This invented example contributes zero cases to measured accuracy. If the QR came from a different chat, do not pair it based on amount or timing. With no other evidence, expect Insufficient Evidence.

## Decide what can count

- Start with the free-source inventory in [#10](https://github.com/kirtanmaniar06-hub/ScamLens/issues/10). Record size, languages, labels, origin, hard-negative coverage, licence, permitted uses and redistribution terms. Check original sources behind merged collections.
- Treat the existing message CSV as candidates only. A spam label cannot establish Confirmed Scam. A ham label cannot establish a hard negative. Exclude records of unresolved origin or rights from headline evaluation. Keep synthetic data exclusively for red-team tests.
- A text-only case can test claim extraction. Payment comparison requires linked evidence, such as a shared artifact or a contributor-confirmed pair. Record uncertain links separately. Missing fields stay unknown.
- A hard negative is independently verified legitimate activity that resembles a scam. Record why it is difficult, for example a genuine AutoPay reminder with an urgent deadline. Count each qualifying case once across all channels.
- Use two independent native speakers per case, report agreement before adjudication and have a third resolve disagreements. Keep genuinely unresolved cases in the ambiguity class. Reviewers label fraud without seeing model output. Derive expected rules separately using [#12](https://github.com/kirtanmaniar06-hub/ScamLens/issues/12).

## Pilot and full benchmark

Start with 300 reviewed cases, targeting at least 180 hard negatives. Aim for 100 authentic linked payment cases within the pilot, including legitimate comparisons. These counts can overlap. Record shortfalls rather than filling them with constructed examples.

For the 5,000-case build target, plan for 3,000 hard negatives, 1,500 confirmed scams and 500 ambiguous cases. Start with 2,000 benign transactional and 1,000 benign promotional hard negatives. Target 2,000 English, 1,250 Hindi and 1,750 Hinglish cases. Report code-switching and coverage of each rule separately. Adjust the proposed mix after the pilot while preserving the 60% hard-negative minimum. Do not treat this sample mix as population prevalence.

## Privacy before intake

Use a separate authorized research process. Do not collect from live app traffic. Confirm applicable ethics review, consent or permitted reuse, withdrawal handling and publication rights before intake. Store raw material encrypted with restricted access outside Git. Propose a 30-day maximum from receipt, or earlier when review finishes or permission expires. Reject data if retention obligations conflict with the approved plan. Track deletion of working copies and backups without retaining personal content.

Remove secrets and identifying fields automatically, then check manually. Inspect embedded QR data and metadata as well as visible text. Recheck that sanitization preserves the relevant relationship. Publish only authorized, anonymized, defanged material. Keep credentials, consent records and linkage keys outside the benchmark.

## Reproducible evaluation for phase 1

Use Python for schema checks and metric reporting. Run cases against the versioned Kotlin rules so a second implementation cannot silently diverge. Record the dataset version, split manifest, app commit and rule version. Defer tool dependencies to [#22](https://github.com/kirtanmaniar06-hub/ScamLens/issues/22).

- Aim for 70/15/15 development, validation and test splits. Keep the newest cases for testing. Enforce disjoint sender, domain, campaign and duplicate groups before targeting proportions. Quarantine conflicts and missing grouping data from affected evaluations. Run a separate leave-one-scam-family-out test.
- Freeze the false-alarm target and definition of a positive alert before testing. Report precision, recall, hard-negative false alarms, abstention by class, rule coverage and denominators. Report latency, peak memory and battery impact on budget devices.
- Before sign-off, check for duplicate IDs, broken evidence links, missing approvals, split overlap and synthetic contamination. Publish exclusions and pilot gaps with the results.
