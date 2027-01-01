# ScamLens Data Dictionary — v0.1 (`dataset3`)

Aligned with the existing JSONL and CSV fields in `dataset3`. All fields marked nullable use `null` in JSONL and empty cells in CSV when information is unknown. Never backfill unknown amounts, labels, or evidence.

## 1. Taxonomy Separation (Never Conflate)

| Concept | Allowed Values | Purpose |
| --- | --- | --- |
| **Upstream label** (`source_label` / `source_class`) | Source-specific (e.g., `spam`, `ham`, `scam`, `benign`) | Original dataset task only; **not** proof of authenticity or human ground truth |
| **Human ground truth** (`ground_truth`) | `Confirmed Scam`, `Benign Transactional`, `Benign Promotional`, `Ambiguous-Insufficient Evidence` | Independent reviewer consensus (currently `null` on all synthetic cases and pending leads) |
| **App verdict** (`expected_verdict` / prediction) | `High Risk Contradiction`, `Caution — Verify`, `Verified Official Match`, `Insufficient Evidence` | Deterministic rule engine output. **Never** `"Safe"` from absence of evidence |

Store actual model/rule predictions in a **separate** predictions file keyed by `run_id` and `case_id`. Never expose `expected_verdict`, `expected_rule_ids`, or `ground_truth` inside blinded evaluator inputs (`inputs.jsonl`).

## 2. Canonical Cases (`cases.jsonl` / `cases.csv`)

One row/object per interaction (`case_id`). One case links to zero or more evidence items (`evidence[]` in JSONL, or joined by `case_id` in `evidence.csv`).

| Field | Type | Nullable | Notes |
| --- | --- | :---: | --- |
| `schema_version` | string | no | Currently `0.3-working` in `dataset3` |
| `case_id` | string | no | Opaque unique case ID |
| `source_id` | string | no | Origin source identifier |
| `source_record_id` | string | yes | Upstream row/record ID |
| `collection_period` | string | yes | Coarse period (month precision preferred) |
| `campaign_id` | string | no | Groups variants/translations of the same scenario for leakage-free splits |
| `sender_group` | string | yes | Pseudonymous sender group |
| `domain_group` | string | yes | Pseudonymous domain group |
| `duplicate_group` | string | yes | Normalized template/duplicate group |
| `channel` | string | no | Delivery channel (e.g., `sms`, `whatsapp`, `qr`) |
| `language` | string | no | `English`, `Hindi`, `Hinglish`, etc. |
| `code_switched` | boolean/string | yes | Code-switching indicator |
| `claim_summary` | string | no | Redacted claim text |
| `claimed_entity` | string | yes | Entity claimed in the message |
| `claimed_action` | string | no | Normalized claimed action (e.g., `receive`, `single_payment`, `free_forever`) |
| `action_basis` | string | yes | How `claimed_action` was derived (e.g., `scenario_inferred_pending_review`) |
| `claimed_direction` | string | yes | Claimed money direction |
| `claimed_amount_inr` | string/number | yes | Decimal rupee amount if explicitly present |
| `authenticity` | string | no | `synthetic`, `reported`, `verified_authentic`, etc. |
| `licence_ref` | string | yes | Licence or reuse basis reference |
| `consent_ref` | string | yes | Consent reference (restricted outside Git) |
| `collection_purpose` | string | yes | Stated research purpose |
| `raw_delete_by` | string (ISO date) | yes | Proposed raw-data deletion deadline |
| `review_status` | string | no | Review state (e.g., `pending`, `reviewed`) |
| `agreement_status` | string | yes | Inter-reviewer agreement status |
| `ground_truth` | string | yes | One of the 4 human ground-truth classes |
| `label_basis` | string | yes | Evidence basis supporting `ground_truth` |
| `is_hard_negative` | boolean/string | yes | Hard-negative flag |
| `hard_negative_reason` | string | yes | Required rationale if `is_hard_negative` is true |
| `primary_family` | string | no | Contradiction rule family (`C1`–`C6`) |
| `secondary_families` | array/JSON | yes | Additional applicable rule families |
| `expected_rule_ids` | array/JSON | yes | Empty list = reviewed, no match; `null` = unreviewed |
| `expected_verdict` | string | no | One of the 4 app verdicts (for test assertions only) |
| `split` | string | yes | `train`/`val`/`test` once frozen; `null` in v0.1 |
| `eligible_tasks` | array/JSON | yes | Tasks for which the case is cleared |
| `exclusion_reason` | string | yes | Reason excluded from any evaluation task |
| `evidence` | array | no | Nested evidence objects (JSONL only; flattened in `evidence.csv`) |
| `missing_reason` | object/JSON | no | Per-field reason code for every empty/null scalar field |

## 3. Evidence Items (`evidence.csv` / nested `cases.jsonl:evidence[]`)

| Field | Type | Nullable | Notes |
| --- | --- | :---: | --- |
| `case_id` | string | no | Parent case foreign key (CSV only) |
| `evidence_id` | string | no | Unique ID within the dataset/case |
| `artifact_type` | string | no | e.g., `upi_qr`, `url`, `sms_header`, `apk`, `none` |
| `artifact_ref` | string | yes | Relative path/opaque reference (e.g., `qr/G021.png`) |
| `pair_basis` | string | no | Linkage basis between claim and evidence (e.g., `missing`, `same_screenshot`) |
| `pair_confidence` | string | yes | Confidence in the linkage |
| `sender_group` | string | yes | Observed sender group |
| `domain_group` | string | yes | Observed domain group |
| `payment_direction` | string | yes | Observed payment direction (`pay`, `collect`, `mandate`) |
| `amount_inr` | string/number | yes | Observed rupee amount |
| `recipient_token` | string | yes | Opaque/tokenized payee reference (no raw VPAs in Git) |
| `mandate_terms` | string/JSON | yes | Observed recurring mandate fields |
| `observed_fields` | array/JSON | yes | Fields directly observed in the artifact |
| `missing_fields` | array/JSON | yes | Expected fields absent from the artifact |
| `missing_reason` | object/JSON | no | Per-field reason code for empty/null values |

## 4. Blinded Evaluator Inputs (`inputs.jsonl`)

`case_id`, `channel`, `language`, `message`, `observation`, `artifact_ref`, `pair_basis`.

## 5. Missing Reason Codes

Common values observed in `dataset3`:
- `synthetic_no_ground_truth` — synthetic fixture without independent human ground truth
- `pending` — awaiting reviewer decision or adjudication
- `not_specified_in_fixture` — field omitted from the authored scenario
- `not_available` — evidence item missing (`pair_basis == "missing"`)

## 6. Message Index (`01_cleaned_messages/index.csv`)

`record_id`, `source_label`, `source_ids`, `source_rows`, `provenance`, `bucket` (`historical_or_reported` | `mixed_or_inspired`), `source_language`, `language_hint`, `method_or_score`, `template_group`, `redaction_changed`, `hold`, `review_candidate`, `benchmark_eligible` (currently `no` for all rows), `group_size`, `conflict`, `use` (`working` | `held` | `duplicate`).
