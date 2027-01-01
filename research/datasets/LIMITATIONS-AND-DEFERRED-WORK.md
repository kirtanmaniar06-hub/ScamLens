# Research Limitations & Deferred Work (Dataset v0.1)

This document records unmet original criteria, known technical gaps, and work **intentionally deferred** beyond `Dataset v0.1 — Development and research preparation`. No new open issues are created for deferred items.

## 1. Current Milestone Gaps

- **Zero approved real pairs:** All 8 public UPI candidate groups and 9 institutional QR leads (`AC25` has an amount recorded; `AC19` and `AC23` had changed page hashes) remain unverified.
- **Zero approved hard negatives:** 244 of 255 candidate hard-negative messages are queued for review; standalone messages cannot verify payment behaviour.
- **Zero cleared third-party sources:** All sources in `source_register.csv` remain `Pending` rights/provenance review.
- **Historic rebuild prerequisite:** `dataset3/08_validation_scripts/build_v3.py` requires the separate private `dataset2` directory (`langid==1.1.6`, `numpy`). `dataset3` cannot be rebuilt from the Dataset 3 snapshot alone.

## 2. Prior Synthetic C3/C4 Regression Results (PR #42 Snapshot)

These numbers come from `benchmark/summary.json` (saved prior run on `rule_version: pr23-e19cef53`, `revision: c40ab95c6cfd810b6a702271cda73ebf365cd267`). They are **fixture regression results, not real-world accuracy**, and no detector tuning was performed in this PR.

| Metric | Value |
| --- | --- |
| Total synthetic cases | 180 (60 scenarios × 3 languages) |
| Unsupported rule families | 120 (`C1`: 30, `C2`: 30, `C5`: 30, `C6`: 30) |
| Evaluated (`C3` + `C4`) | 60 (`C3`: 30, `C4`: 30) |
| Matched expected verdict | **28 / 60** (English 10/20, Hindi 10/20, Hinglish 8/20; `C3` 15/30, `C4` 13/30) |
| Differed from expected verdict | **32 / 60** |
| — Expected `High Risk Contradiction` → `Insufficient Evidence` | 17 |
| — Expected `Caution — Verify` → `Insufficient Evidence` | 9 |
| — Expected `Insufficient Evidence` → `High Risk Contradiction` | 6 |
| URI parsing breakdown | 39 parsed, 12 missing, 9 rejected |

Failures are intentionally preserved for future rule-engine investigation.

## 3. Deferred Work (Out of Scope for v0.1)

| Deferred Area | Original Reference | What Remains |
| --- | --- | --- |
| **New evidence collection & QR recovery** | `#10`, `#22`, PR `#29` D06 | Collecting consented real scam/benign UPI pairs; rechecking changed pages (`AC19`, `AC23`) |
| **Independent human annotation** | `#10`, `#22`, `EVALUATION-DATASET.md` | Two independent fluent reviewers + third adjudicator on the 244 candidates and 17 payment leads |
| **Final source & licence clearance** | `#10`, `#22`, PR `#29` D07 | Per-source legal/licence/consent sign-off and redistribution decisions |
| **Research validation & benchmark sign-off** | `#22`, PR `#29` D09 | Frozen splits, false-alarm budget, precision/recall/abstention calibration, physical device latency/RAM/battery |
| **External brief reconciliation** | `#28` (D10) | Reconciling `ScamLens-Research-Tasks-Kirtan-17-21.pdf` when available |
| **Numeric targets** | `#22`, PR `#29` D05–D06 | **`>=60%` hard-negative target**, 5,000+ sample goal, and pilot UPI pair targets (`100` pilot / `500` full) remain **future goals**, not met criteria |
| **30-day retention policy** | PR `#29` D08 | Proposed ceiling awaiting ethics/governance approval |

## 4. Future Evaluation Split Protocol

Before any future research evaluation is frozen, splits must enforce strict disjointness **before** targeting approximate proportions (e.g., 70/15/15):

1. **Campaign & translation groups:** All language variants of a scenario (`English`, `Hindi`, `Hinglish`) stay in the same split.
2. **Sender & domain groups:** No shared `sender_group` or `domain_group` across splits (54 mixed domains flagged in `URL_map.csv`).
3. **Duplicate/template groups:** Normalized templates (`template_group` / `vector_group` / `text_group`) never cross splits.
4. **Chronological separation:** Reserve the newest verified cases for the test set.
5. **Unseen-family evaluation:** Hold out at least one scam family separately (leave-one-scam-family-out).
6. **Synthetic separation:** Never mix synthetic diagnostic or red-team scores into research metrics.
