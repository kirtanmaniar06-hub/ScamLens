# ScamLens Datasets — v0.1 (Development and Research Preparation)

> **Status:** Development preparation milestone only. **Zero approved real payment pairs** and **zero approved hard negatives** exist in the current snapshot. Do not cite Dataset 3 / v0.1 counts as benchmark accuracy or real-world evaluation results.

## Release Mapping

| Label | Meaning |
| --- | --- |
| **Release label** | `Dataset v0.1 — Development and research preparation` |
| **Working snapshot** | `dataset3` (original name, IDs, and provenance preserved unchanged) |
| **Private archive** | `ScamLens-Dataset-Review.zip` (98 files; stored outside Git) |
| **Pre-cleaning input** | `dataset2` (separate private prerequisite for historic `build_v3.py`) |

ScamLens checks contradictions between what a message promises and what linked payment evidence requests, particularly UPI payment direction (`C3`) and recurring mandates (`C4`) in English, Hindi, and Hinglish.

## Directory Contents

| Path | Description |
| --- | --- |
| [DATASET-CARD.md](DATASET-CARD.md) | Purpose, release mapping, allowed uses, exclusions, languages, and known biases |
| [inventory.csv](inventory.csv) | One row per logical source/table with counts, role, provenance, and eligibility |
| [source_register.csv](source_register.csv) | Safe bibliographic register of public/upstream sources with declared licences and review status |
| [EXTERNAL-RESEARCH-SUMMARY.md](EXTERNAL-RESEARCH-SUMMARY.md) | Separate summary of the supplied 30-record external audit report (overlap unknown) |
| [DATA-DICTIONARY.md](DATA-DICTIONARY.md) | Field definitions, null/missing-reason rules, and label vs. verdict taxonomy |
| [schemas/](schemas/) | Machine-readable JSON Schemas for cases, evidence, blinded inputs, and safe summaries |
| [METHODOLOGY-AND-GOVERNANCE.md](METHODOLOGY-AND-GOVERNANCE.md) | Preparation methodology, annotation guide, and *proposed* ethics/privacy/retention process |
| [LIMITATIONS-AND-DEFERRED-WORK.md](LIMITATIONS-AND-DEFERRED-WORK.md) | Known gaps, prior C3/C4 regression failures, deferred tasks, and future split protocol |
| [release_manifest.json](release_manifest.json) | Safe aggregate counts, snapshot metadata, script versions, and permitted checksums |
| [scripts/](scripts/) | Reusable offline summary and message-preparation scripts plus harmless synthetic unit tests |
| [examples/](examples/) | Inert, synthetic illustrative JSON examples conforming to the schemas |

## Allowed Uses vs. Exclusions

- **Allowed (Development & Preparation):** Schema validation, offline pipeline testing, deterministic rule debugging on synthetic fixtures, and planning future research collection.
- **Excluded (Until Cleared):** Publishing raw messages/artifacts, reporting benchmark accuracy, training production models, allowlisting institutions automatically, or treating standalone candidate messages as verified hard negatives.

## Quick Verification Commands

Run against a local private copy of `dataset3` stored **outside** the Git checkout:

```bash
# Generate a safe aggregate summary (Python stdlib only)
python research/datasets/scripts/summarize_dataset3.py --input /path/to/private/dataset3 --output /path/to/summary.json

# Run offline unit tests using harmless synthetic fixtures only
python -m unittest discover -s research/datasets/scripts -v
```

For historic full rebuilds from `dataset2`, see [scripts/README.md](scripts/README.md).

## Related Documentation & PRs

- [PRD (`docs/PRD.md`)](../../docs/PRD.md) — product requirements and verdict taxonomy
- [Evaluation Spec (`docs/EVALUATION-DATASET.md`)](../../docs/EVALUATION-DATASET.md) — evaluation goals and constraints
- [Research Index (`docs/RESEARCH-INDEX.md`)](../../docs/RESEARCH-INDEX.md) — central documentation index
- Draft PR `#29` (`docs/dataset-v0-decisions`) — proposed PRD decisions D01–D10 for `#28` (not overwritten here)
- Draft PR `#42` (`feat/22-benchmark-harness`) — Python benchmark harness & Kotlin runner under `research/benchmark/` (kept intact)
- Issues `#10`, `#22`, and `#28` — milestone scope disposition documented in the PR review package
