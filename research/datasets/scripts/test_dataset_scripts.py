"""Offline unit tests for Dataset v0.1 scripts using harmless synthetic data only."""

from __future__ import annotations

import csv
import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import prepare_messages as pm
import summarize_dataset3 as sd


class TestPrepareMessages(unittest.TestCase):
    def test_masking_and_formula_guard(self) -> None:
        self.assertEqual(
            pm.mask_text("=SUM(1,2) visit https://example.invalid id 123456"),
            "'=SUM(1,2) visit [LINK] id [NUMBER]",
        )
        self.assertIn("[HANDLE]", pm.mask_text("contact fake.user@example.invalid"))

    def test_language_hints(self) -> None:
        self.assertEqual(pm.language_hint("नमस्ते आपका खाता अपडेट करें")[0], "Hindi_candidate")
        self.assertEqual(pm.language_hint("aapka paisa abhi bhejo nahi")[0], "Hinglish_candidate")
        self.assertEqual(pm.language_hint("বাংলা বার্তা পরীক্ষা")[0], "Bengali_script")
        self.assertEqual(pm.language_hint("ok")[0], "unknown")

    def test_prepare_pipeline_quarantine_and_dedupe(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            inp = root / "synth.csv"
            out = root / "out"
            with inp.open("w", encoding="utf-8", newline="") as f:
                w = csv.DictWriter(f, fieldnames=["record_id", "message_text", "label"])
                w.writeheader()
                w.writerow({"record_id": "S1", "message_text": "Synthetic delivery update for order 1111", "label": "ham"})
                w.writerow({"record_id": "S2", "message_text": "Synthetic delivery update for order 2222", "label": "ham"})
                w.writerow({"record_id": "S3", "message_text": "Your synthetic OTP is 9999 do not share", "label": "scam"})
                w.writerow({"record_id": "S4", "message_text": "Unique conflict fixture message example", "label": "ham"})
                w.writerow({"record_id": "S5", "message_text": "Unique conflict fixture message example", "label": "scam"})

            counts = pm.prepare_messages(inp, out)
            self.assertEqual(counts["working"], 1)
            self.assertEqual(counts["duplicate"], 1)
            self.assertEqual(counts["held"], 3)

            with (out / "working.csv").open(encoding="utf-8-sig", newline="") as f:
                rows = list(csv.DictReader(f))
            self.assertEqual(len(rows), 1)
            self.assertEqual(rows[0]["record_id"], "S1")
            self.assertIn("[NUMBER]", rows[0]["message"])

            # Refuses to overwrite existing output directory
            with self.assertRaises(FileExistsError):
                pm.prepare_messages(inp, out)

    def test_missing_input_fails_safely(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            with self.assertRaises(FileNotFoundError):
                pm.prepare_messages(Path(td) / "missing.csv", Path(td) / "out")


class TestSummarizeDataset3(unittest.TestCase):
    def test_missing_directory_fails_safely(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            rc = sd.main(["--input", str(Path(td) / "nope"), "--output", str(Path(td) / "s.json")])
            self.assertEqual(rc, 1)

    def test_refuses_to_overwrite_output(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            out = Path(td) / "existing.json"
            out.write_text("{}", encoding="utf-8")
            rc = sd.main(["--input", str(Path(td)), "--output", str(out)])
            self.assertEqual(rc, 2)

    def test_summarize_minimal_synthetic_tree(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td) / "ds"
            for rel in sd.REQUIRED_FILES:
                p = root / rel
                p.parent.mkdir(parents=True, exist_ok=True)
                if rel == "01_cleaned_messages/index.csv":
                    p.write_text(
                        "record_id,use,bucket,hold\n"
                        "M1,working,historical_or_reported,\n"
                        "M2,held,,credentials|language_review\n"
                        "M3,duplicate,,\n",
                        encoding="utf-8",
                    )
                elif rel == "02_claims_and_evidence/cases.jsonl":
                    p.write_text(
                        json.dumps({"case_id": "C1", "campaign_id": "G1", "language": "English"}) + "\n",
                        encoding="utf-8",
                    )
                elif rel == "06_human_review/Institutional_QR_candidates.csv":
                    p.write_text(
                        "case_id,page_digest_repeat,amount_field\n"
                        "AC25,same,present\n"
                        "AC19,changed,unspecified\n",
                        encoding="utf-8",
                    )
                elif rel == "06_human_review/pair_review_ledger.csv":
                    p.write_text("candidate_id,benchmark_eligible\npublic_1,no\n", encoding="utf-8")
                else:
                    p.write_text("col1\nval1\n", encoding="utf-8")

            summary = sd.summarize(root)
            self.assertEqual(summary["messages"]["indexed_total"], 3)
            self.assertEqual(summary["messages"]["working"], 1)
            self.assertEqual(summary["synthetic_cases"]["cases"], 1)
            self.assertEqual(summary["leads"]["institutional_changed_pages"], ["AC19"])
            self.assertEqual(summary["leads"]["institutional_amount_recorded"], ["AC25"])
            self.assertEqual(summary["leads"]["benchmark_eligible_in_ledger"], 0)


if __name__ == "__main__":
    unittest.main()
