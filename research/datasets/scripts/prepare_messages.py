#!/usr/bin/env python3
"""Reusable message-preparation script aligned with Dataset 3 conventions.

Preserves automated masking, spreadsheet formula neutralization, credential
quarantine, language hints, normalized template grouping, and conflict holds.
Uses explicit input/output paths, never overwrites sources, and fails safely
when inputs are missing.

Note: Automated masking does NOT certify anonymisation. Manual review is
required before any sharing or benchmark use.
"""

from __future__ import annotations

import argparse
import collections
import csv
import hashlib
import re
import sys
from pathlib import Path

CREDENTIAL_RE = re.compile(
    r"(?i)\b(?:o[. -]?t[. -]?p|pass(?:word|code)|pin|cvv|pwd|one.time|"
    r"verification code|security code|login code|secret code|"
    r"auth(?:entication)? code|mpin|atm pin|aadhar|aadhaar|pan card|ifsc)\b|"
    r"\[CODE\]"
)
CODE_DIGIT_RE = re.compile(r"(?i)\b(?:code|pass|pw)\b.{0,10}\d")

MASK_PATTERNS = [
    (
        r"(?i)(?:https?\s*:|www\.|upi:|\b[\w.-]+\.(?:com|org|net|in|co|uk|io|me|ly|info|biz|cc|xyz|app|us|tv)\b)\S*",
        "LINK",
    ),
    (r"[\w.+-]+\s*@\s*[\w.-]+", "HANDLE"),
    (r"(?i)\b[A-Z]{5}\d{4}[A-Z]\b|\b[A-Z]{4}0[A-Z0-9]{6}\b", "IDENTIFIER"),
    (r"(?:\+?\d[\s()./–-]*){4,}", "NUMBER"),
    (r"(?i)\b(?=\w*\d)(?=\w*[a-z])\w{6,}\b", "TOKEN"),
]

HINGLISH_WORDS = re.compile(
    r"(?i)\b(?:aap|apka|aapka|apne|hai|hain|karo|kare|karein|nahi|ke|ka|ki|"
    r"kya|liye|mein|paisa|paise|karna|aur|abhi|se|ko|ho|mera|bhejo|kar|raha|"
    r"mujhe|bhai)\b"
)


def mask_text(text: str) -> str:
    """Replace links, handles, IDs, long numbers, and tokens; guard CSV formulas."""
    cleaned = text
    for pattern, label in MASK_PATTERNS:
        cleaned = re.sub(pattern, f"[{label}] ", cleaned)
    cleaned = " ".join(cleaned.split())
    if cleaned.startswith(("=", "+", "-", "@")):
        return "'" + cleaned
    return cleaned


def language_hint(text: str) -> tuple[str, str]:
    """Return uncalibrated (language_hint, method) matching Dataset 3 rules."""
    if re.search(r"[\u0980-\u09ff]", text):
        return "Bengali_script", "script"
    if re.search(r"[\u0900-\u097f]", text):
        return "Hindi_candidate", "script"
    stripped = re.sub(r"\[[^\]]+\]", " ", text)
    if len(re.findall(r"[a-zA-Z]", stripped)) < 10:
        return "unknown", "short"
    if len(set(HINGLISH_WORDS.findall(stripped.lower()))) >= 2:
        return "Hinglish_candidate", "heuristic"
    return "English_candidate", "ascii_heuristic"


def template_group_id(cleaned_text: str) -> str:
    normalized = re.sub(r"[\W_]+", " ", re.sub(r"\d+", "NUM", cleaned_text.casefold())).strip()
    return hashlib.sha256(normalized.encode("utf-8")).hexdigest()[:20]


def prepare_messages(input_csv: Path, output_dir: Path) -> dict[str, int]:
    if not input_csv.is_file():
        raise FileNotFoundError(f"Input CSV not found: {input_csv}")
    if output_dir.exists():
        raise FileExistsError(f"Refusing to overwrite existing output dir: {output_dir}")

    required_cols = {"record_id", "message_text", "label"}
    index_rows: list[dict[str, str | int]] = []
    cleaned_map: dict[str, str] = {}
    group_labels: dict[str, list[str]] = collections.defaultdict(list)

    with input_csv.open(encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        if not reader.fieldnames or not required_cols.issubset(reader.fieldnames):
            missing = sorted(required_cols - set(reader.fieldnames or ()))
            raise ValueError(f"Missing required columns in {input_csv}: {missing}")

        for row in reader:
            rid = row["record_id"]
            raw = row["message_text"]
            label = row["label"]
            masked = mask_text(raw)
            lang, method = language_hint(masked)

            hold_reasons = []
            if lang == "Bengali_script":
                hold_reasons.append("Bengali_script")
            if CREDENTIAL_RE.search(raw) or CODE_DIGIT_RE.search(raw):
                hold_reasons.append("credentials")
            if len(raw.strip()) < 10:
                hold_reasons.append("short")
            if lang == "unknown":
                hold_reasons.append("language_review")
            if not re.search(r"[^\W\d_]", re.sub(r"\[.*?\]", "", masked)):
                hold_reasons.append("no_text")

            group = template_group_id(masked)
            group_labels[group].append(label)
            cleaned_map[rid] = masked
            index_rows.append(
                {
                    "record_id": rid,
                    "source_label": label,
                    "language_hint": lang,
                    "method": method,
                    "template_group": group,
                    "redaction_changed": int(raw != masked),
                    "hold": "|".join(hold_reasons),
                    "benchmark_eligible": "no",
                }
            )

    seen_groups: set[str] = set()
    working_rows: list[dict[str, str]] = []
    hold_rows: list[dict[str, str | int]] = []
    use_counts: collections.Counter[str] = collections.Counter()

    for rec in index_rows:
        group = str(rec["template_group"])
        labels = group_labels[group]
        conflict = int(len(set(labels)) > 1)
        rec["group_size"] = len(labels)
        rec["conflict"] = conflict
        if conflict:
            rec["hold"] = (str(rec["hold"]) + "|label_conflict").strip("|")

        if rec["hold"]:
            rec["use"] = "held"
            hold_rows.append(rec)
        elif group in seen_groups:
            rec["use"] = "duplicate"
        else:
            rec["use"] = "working"
            seen_groups.add(group)
            working_rows.append(
                {
                    "record_id": str(rec["record_id"]),
                    "message": cleaned_map[str(rec["record_id"])],
                    "language_hint": str(rec["language_hint"]),
                    "source_label": str(rec["source_label"]),
                    "template_group": group,
                }
            )
        use_counts[str(rec["use"])] += 1

    output_dir.mkdir(parents=True, exist_ok=False)
    _write_csv(
        output_dir / "index.csv",
        index_rows,
        [
            "record_id",
            "source_label",
            "language_hint",
            "method",
            "template_group",
            "redaction_changed",
            "hold",
            "benchmark_eligible",
            "group_size",
            "conflict",
            "use",
        ],
    )
    _write_csv(
        output_dir / "working.csv",
        working_rows,
        ["record_id", "message", "language_hint", "source_label", "template_group"],
    )
    _write_csv(
        output_dir / "holds.csv",
        hold_rows,
        [
            "record_id",
            "source_label",
            "language_hint",
            "method",
            "template_group",
            "redaction_changed",
            "hold",
            "benchmark_eligible",
            "group_size",
            "conflict",
            "use",
        ],
    )
    return dict(use_counts)


def _write_csv(path: Path, rows: list[dict], fieldnames: list[str]) -> None:
    with path.open("w", encoding="utf-8-sig", newline="") as f:
        writer = csv.DictWriter(f, fieldnames=fieldnames, extrasaction="ignore")
        writer.writeheader()
        writer.writerows(rows)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Clean, mask, group, and quarantine messages.")
    parser.add_argument("--input", required=True, type=Path, help="Input CSV with record_id,message_text,label")
    parser.add_argument("--output", required=True, type=Path, help="New output directory")
    args = parser.parse_args(argv)

    try:
        counts = prepare_messages(args.input, args.output)
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 1

    print(f"Prepared messages in {args.output}: {counts}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
