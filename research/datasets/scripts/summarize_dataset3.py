#!/usr/bin/env python3
"""Generate safe aggregate summary counts from a private Dataset 3 snapshot.

Uses Python standard library only. Never prints or exports raw message text,
links, payment identifiers, or personal details. Fails safely on missing inputs
and refuses to overwrite an existing output file.
"""

from __future__ import annotations

import argparse
import collections
import csv
import json
import sys
from pathlib import Path

REQUIRED_FILES = [
    "01_cleaned_messages/index.csv",
    "01_cleaned_messages/historical_or_reported.csv",
    "01_cleaned_messages/mixed_or_inspired.csv",
    "02_claims_and_evidence/cases.jsonl",
    "02_claims_and_evidence/qr_manifest.csv",
    "03_reference_registries/TRAI_Historical_Headers.csv",
    "03_reference_registries/RBI_contact_hosts.csv",
    "04_ml_baselines/URL_lexical.csv",
    "04_ml_baselines/Email_Corpus.csv",
    "04_ml_baselines/Android_NATICUS.csv",
    "04_ml_baselines/Android_TUANDROMD.csv",
    "05_synthetic_tests/official_match_controls.csv",
    "06_human_review/ScamLens_Public_UPI_Candidates.csv",
    "06_human_review/Institutional_QR_candidates.csv",
    "06_human_review/Incident_Leads.csv",
    "06_human_review/pair_review_ledger.csv",
    "06_human_review/message_review_1.csv",
    "07_quarantine/message_holds.csv",
]


def count_csv_rows(path: Path) -> int:
    with path.open(encoding="utf-8-sig", newline="") as f:
        reader = csv.reader(f)
        next(reader, None)  # header
        return sum(1 for _ in reader)


def summarize(dataset_dir: Path) -> dict:
    if not dataset_dir.is_dir():
        raise FileNotFoundError(f"Dataset directory not found: {dataset_dir}")
    missing = [rel for rel in REQUIRED_FILES if not (dataset_dir / rel).is_file()]
    if missing:
        raise FileNotFoundError(
            "Missing required Dataset 3 files:\n  - " + "\n  - ".join(missing)
        )

    use_counts: collections.Counter[str] = collections.Counter()
    bucket_counts: collections.Counter[str] = collections.Counter()
    hold_counts: collections.Counter[str] = collections.Counter()
    with (dataset_dir / "01_cleaned_messages/index.csv").open(
        encoding="utf-8-sig", newline=""
    ) as f:
        for row in csv.DictReader(f):
            use = row.get("use", "")
            use_counts[use] += 1
            if use == "working":
                bucket_counts[row.get("bucket", "")] += 1
            for reason in row.get("hold", "").split("|"):
                if reason:
                    hold_counts[reason] += 1

    campaigns = set()
    languages: collections.Counter[str] = collections.Counter()
    cases_count = 0
    with (dataset_dir / "02_claims_and_evidence/cases.jsonl").open(
        encoding="utf-8-sig"
    ) as f:
        for line in f:
            line = line.strip()
            if not line:
                continue
            cases_count += 1
            obj = json.loads(line)
            campaigns.add(obj.get("campaign_id"))
            languages[obj.get("language", "unknown")] += 1

    naticus_rows = count_csv_rows(dataset_dir / "04_ml_baselines/Android_NATICUS.csv")
    tuandromd_rows = count_csv_rows(dataset_dir / "04_ml_baselines/Android_TUANDROMD.csv")

    inst_changed = []
    inst_amount_recorded = []
    with (dataset_dir / "06_human_review/Institutional_QR_candidates.csv").open(
        encoding="utf-8-sig", newline=""
    ) as f:
        for row in csv.DictReader(f):
            if row.get("page_digest_repeat") == "changed":
                inst_changed.append(row.get("case_id"))
            amt = (row.get("amount_field") or "").strip().lower()
            if amt and amt not in ("none", "unspecified", "missing", "absent", "no"):
                inst_amount_recorded.append(row.get("case_id"))

    eligible_in_ledger = 0
    with (dataset_dir / "06_human_review/pair_review_ledger.csv").open(
        encoding="utf-8-sig", newline=""
    ) as f:
        for row in csv.DictReader(f):
            if (row.get("benchmark_eligible") or "").strip().lower() == "yes":
                eligible_in_ledger += 1

    return {
        "snapshot": "dataset3",
        "messages": {
            "indexed_total": sum(use_counts.values()),
            "working": use_counts.get("working", 0),
            "held": use_counts.get("held", 0),
            "duplicate": use_counts.get("duplicate", 0),
            "working_by_bucket": dict(sorted(bucket_counts.items())),
            "holds_overlapping": dict(sorted(hold_counts.items())),
        },
        "ml_baselines": {
            "url_lexical_rows": count_csv_rows(
                dataset_dir / "04_ml_baselines/URL_lexical.csv"
            ),
            "email_feature_rows": count_csv_rows(
                dataset_dir / "04_ml_baselines/Email_Corpus.csv"
            ),
            "android_naticus_rows": naticus_rows,
            "android_tuandromd_rows": tuandromd_rows,
            "android_combined_vectors": naticus_rows + tuandromd_rows,
        },
        "reference_registries": {
            "trai_historical_headers": count_csv_rows(
                dataset_dir / "03_reference_registries/TRAI_Historical_Headers.csv"
            ),
            "rbi_contact_hosts": count_csv_rows(
                dataset_dir / "03_reference_registries/RBI_contact_hosts.csv"
            ),
        },
        "synthetic_cases": {
            "cases": cases_count,
            "scenarios": len(campaigns),
            "languages": dict(sorted(languages.items())),
            "inert_qr_images": count_csv_rows(
                dataset_dir / "02_claims_and_evidence/qr_manifest.csv"
            ),
            "official_match_controls": count_csv_rows(
                dataset_dir / "05_synthetic_tests/official_match_controls.csv"
            ),
        },
        "leads": {
            "public_upi_candidate_groups": count_csv_rows(
                dataset_dir / "06_human_review/ScamLens_Public_UPI_Candidates.csv"
            ),
            "institutional_qr_leads": count_csv_rows(
                dataset_dir / "06_human_review/Institutional_QR_candidates.csv"
            ),
            "institutional_changed_pages": sorted(inst_changed),
            "institutional_amount_recorded": sorted(inst_amount_recorded),
            "incident_leads": count_csv_rows(
                dataset_dir / "06_human_review/Incident_Leads.csv"
            ),
            "hard_negative_review_rows": count_csv_rows(
                dataset_dir / "06_human_review/message_review_1.csv"
            ),
            "benchmark_eligible_in_ledger": eligible_in_ledger,
        },
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        description="Compute safe aggregate summary counts from a Dataset 3 directory."
    )
    parser.add_argument("--input", required=True, type=Path, help="Path to private dataset3 root")
    parser.add_argument("--output", required=True, type=Path, help="New JSON output path")
    args = parser.parse_args(argv)

    if args.output.exists():
        print(f"Refusing to overwrite existing output: {args.output}", file=sys.stderr)
        return 2

    try:
        summary = summarize(args.input)
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1

    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(summary, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote safe summary to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
