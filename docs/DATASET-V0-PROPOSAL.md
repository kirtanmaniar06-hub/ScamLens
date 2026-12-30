# Dataset v0 decisions for review

**Proposal for [issue #28](https://github.com/kirtanmaniar06-hub/ScamLens/issues/28).** The [evaluation spec](EVALUATION-DATASET.md) sets the baseline. This proposal fills in details for tasks 19 and 21. It does not approve a source, authorize collection or certify benchmark results.

## D01–D02. One case, several pieces of evidence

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

## D03. Proposed field names

Use the following top-level JSON keys as the column headers of `cases.csv`, in this order. Keep the nested `evidence` list in JSONL and export it separately to `evidence.csv` to avoid repeating the case for each attachment.

```text
schema_version,case_id,source_id,source_record_id,collection_period,campaign_id,sender_group,domain_group,duplicate_group,channel,language,code_switched,claim_summary,claimed_entity,claimed_action,claimed_direction,claimed_amount_inr,authenticity,licence_ref,consent_ref,collection_purpose,raw_delete_by,review_status,agreement_status,ground_truth,label_basis,is_hard_negative,hard_negative_reason,primary_family,secondary_families,expected_rule_ids,expected_verdict,split,eligible_tasks,exclusion_reason
```

Each evidence item has a unique ID within its case. The CSV adds the parent case ID as its first column.

```text
case_id,evidence_id,artifact_type,artifact_ref,pair_basis,pair_confidence,sender_group,domain_group,payment_direction,amount_inr,recipient_token,mandate_terms,observed_fields,missing_fields
```

- Use opaque string IDs, ISO dates for deadlines, month precision for collection periods and decimal strings for rupees. Use JSON booleans for flags. Encode arrays and structured fields as JSON in CSV cells.
- Unknown values are JSON null or empty CSV cells. An empty rule list means reviewed with no expected match. A null list means unreviewed. Use reserved missing values only for missing data, never as a shared identity.
- Use the exact four [dataset labels](EVALUATION-DATASET.md) and four [app verdicts](PRD.md#5-verdict-taxonomy) in their respective fields. Require an evidence basis for labels, a reason for every hard negative and a valid parent for each evidence row. Keep all evidence for a case in one split. Check every observed sender and domain for leakage.
- Record actual output in a separate run file keyed by `run_id` and `case_id`. Never give the evaluator expected verdicts, rule IDs or labels as model inputs.

## D04. Proposed layout

| Location | Contents |
| --- | --- |
| Git, `research/datasets/` | Schema, dictionary, public source register, annotation guide, ethics policy and invented examples |
| Git, `research/pipeline/` | Import, scrub, deduplicate, validate and export scripts |
| Git, `research/benchmark/` | Evaluation runner, metrics and tests |
| Restricted encrypted storage, `intake/` | Short-lived raw records, separate from versioned releases and the app |
| Restricted storage, `releases/v0/<revision>/` | Frozen cases.jsonl, artifacts/, split manifest, checksums and generated review CSVs |
| Restricted storage, `runs/<run_id>/` | Predictions and aggregate results linked to the frozen revision |

Keep linkage keys and consent records separate. Version the schema and scripts in Git. Create a new sanitized release and manifest for corrections. Do not retain raw uploads in version history.

## Eligibility and annotation

- Start with the free-source inventory in [#10](https://github.com/kirtanmaniar06-hub/ScamLens/issues/10). Record size, languages, labels, origin, hard-negative coverage, licence, permitted uses and redistribution terms. Check original sources behind merged collections.
- Treat the existing message CSV as candidates only. A spam label cannot establish Confirmed Scam. A ham label cannot establish a hard negative. Exclude records of unresolved origin or rights from headline evaluation. Keep synthetic data exclusively for red-team tests.
- A text-only case can test claim extraction. Payment comparison requires linked evidence, such as a shared artifact or a contributor-confirmed pair. Record uncertain links separately. Missing fields stay unknown.
- A hard negative is independently verified legitimate activity that resembles a scam. Record why it is difficult, for example a genuine AutoPay reminder with an urgent deadline. Count each qualifying case once across all channels.
- Use two independent native speakers per case, report agreement before adjudication and have a third resolve disagreements. Keep genuinely unresolved cases in the ambiguity class. Reviewers label fraud without seeing model output. Derive expected rules separately using [#12](https://github.com/kirtanmaniar06-hub/ScamLens/issues/12).

## D05. Pilot and full benchmark

Start with 300 reviewed cases, targeting at least 180 hard negatives. Aim for 100 authentic linked payment cases within the pilot, including legitimate comparisons. These counts can overlap. Record shortfalls rather than filling them with constructed examples.

For the 5,000-case build target, plan for 3,000 hard negatives, 1,500 confirmed scams and 500 ambiguous cases. Start with 2,000 benign transactional and 1,000 benign promotional hard negatives. Target 2,000 English, 1,250 Hindi and 1,750 Hinglish cases. Report code-switching and coverage of each rule separately. Adjust the proposed mix after the pilot while preserving the 60% hard-negative minimum. Do not treat this sample mix as population prevalence.

### Proposed allocation of 1,500 confirmed scams

Count each case under one primary [catalogue family](SCAM-CATALOGUE.md). Secondary tags do not increase totals. These are sampling goals, not estimates of national incidence or claims of prevention.

| Tier | Families | Cases per family | Total |
| --- | --- | ---: | ---: |
| 1, prevent | Refund QR, residual collect, AutoPay mandate, fake bank/KYC SMS, APK trojan, MMI forwarding, fake challan, WhatsApp GhostPairing/OTP takeover | 150 | 1,200 |
| 2, warn | Deepfake investment, fake customer care, job/task/mule, loan app, QR sticker swap, fake support chatbot, pension impersonation | 30 | 210 |
| 3, interrupt or recover | Digital arrest, voice-clone emergency, screen-share/OTP, sextortion, SIM swap, courier/customs | 15 | 90 |
| 4, outside scope | Exclude from headline prevention metrics | 0 | 0 |

Evaluate each tier against its intended intervention. Use only authorized evidence. If scarcity makes any target impractical, report actual counts and seek review before reallocating. A call-related case does not require collecting an audio recording.

## D06. Authentic UPI pairs

Target **100** in the pilot (50 confirmed scams and 50 legitimate cases) and **500** in the full benchmark (300 confirmed scams and 200 legitimate cases), including eligible pilot cases once. These are subsets of the class totals. Require an authentic claim, its sanitized and decodable payment evidence, an independently supported label and a documented connection between them. Verify the relationship before and after sanitization. Include legitimate requests where direction, recipient and amount agree. Keep incomplete cases for abstention testing and exclude them from paired accuracy.

## D07. Source shortlist for review

| Candidate | Proposed use | Hold until checked |
| --- | --- | --- |
| [UCI SMS](https://doi.org/10.24432/C5CC84) and [Mendeley SMS](https://doi.org/10.17632/f45bkkt8pr.1) | Text baselines | Check overlap, attribution, India relevance and original labels |
| [Financial scams](https://doi.org/10.17632/znsk27yk3h.1) | Financial language comparisons | Separate English from Bangla and check consent scope |
| [Indian scam/ham](https://huggingface.co/datasets/anmolshrivastav/scam-ham-india), [Hinglish](https://huggingface.co/datasets/Yash1072006/hinglish-scam-text-dataset) and [multilingual examples](https://huggingface.co/datasets/karanverma19/Indian_Multilingual_Scam_Message_Dataset) | Identify missing scenarios and red-team inputs | Separate reused, handwritten and synthetic material. Never assume row-level authenticity from a dataset title |
| Consented contributions and authorized partners | Preferred source for authentic UPI pairs and legitimate hard negatives | Verify authorization, approved purpose, evidence linkage and redaction |

No source is cleared by this PR. Under #10, record the version, terms, review date, permitted uses, evidence of consent where applicable and an accept, restrict or reject decision per source. A licence to analyze does not automatically authorize redistribution.

## D08. Privacy before intake

Use a separate authorized research process. Do not collect from live app traffic. Confirm applicable ethics review, consent or permitted reuse, withdrawal handling and publication rights before intake. Store raw material encrypted with restricted access outside Git. Propose a 30-day maximum from receipt, or earlier when review finishes or permission expires. Reject data if retention obligations conflict with the approved plan. On withdrawal, stop using the affected identifiable records and delete linked copies under the approved protocol. Explain any limits after irreversible anonymization before enrollment. Log the opaque intake ID, due date, actual deletion date and reviewer for working copies and backups without retaining personal content.

Remove secrets and identifying fields automatically, then check manually. Inspect embedded QR data and metadata as well as visible text. Recheck that sanitization preserves the relevant relationship. Publish only authorized, anonymized, defanged material. Keep credentials, consent records and linkage keys outside the benchmark.

## D09. Reproducible evaluation for phase 1

Use Python for schema checks and metric reporting. Run cases against the versioned Kotlin rules so a second implementation cannot silently diverge. Record the dataset version, split manifest, app commit and rule version. Defer tool dependencies to [#22](https://github.com/kirtanmaniar06-hub/ScamLens/issues/22).

- Aim for 70/15/15 development, validation and test splits. Keep the newest cases for testing. Enforce disjoint sender, domain, campaign and duplicate groups before targeting proportions. Quarantine conflicts and missing grouping data from affected evaluations. Run a separate leave-one-scam-family-out test.
- Freeze the false-alarm target and definition of a positive alert before testing. Report precision, recall, hard-negative false alarms, abstention by class, rule coverage and denominators. Report latency, peak memory and battery impact on budget devices.
- Before sign-off, check for duplicate IDs, broken evidence links, missing approvals, split overlap and synthetic contamination. Publish exclusions and pilot gaps with the results.

## D10. External brief reconciliation

**Pending, owned by Kirtan.** The [research index](RESEARCH-INDEX.md) references `ScamLens-Research-Tasks-Kirtan-17-21.pdf` outside Git. Its full contents were unavailable during drafting. Before intake, compare tasks 19 and 21 with D01–D09, record the version reviewed and cite the relevant sections. Record each conflict and the agreed resolution in the decision log. If the brief remains unavailable, explicitly document any deferral and keep affected work pending. Do not commit the private PDF.
