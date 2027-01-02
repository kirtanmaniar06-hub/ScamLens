# Offline harness

Run from the project root with Kotlin 2.0.21, JDK 17 and Python 3.11+. Only C3/C4 are implemented by the current linked Kotlin branch. No claim annotations, expected verdicts or rule IDs are provided to the JVM. Message text is the input to Claim.summary. A fixture's defanged URI is converted to text in memory and never opened. Missing or unrelated evidence is withheld. This evaluates rules against already-linked inputs, not OCR, linkage discovery, UI or device performance.

    bash research/benchmark/build.sh
    python3 -B -m unittest discover research/benchmark
    python3 research/benchmark/benchmark.py --mode regression --dataset /private/dataset3/02_claims_and_evidence --jar build/bench/runner.jar --revision "$(git rev-parse HEAD)" --rules pr23-e19cef53 --out /private/new-run

Use a fresh private directory each time. Regression exits 1 after saving any expected-verdict mismatches. Development supports --case T0061. Unsupported families are counted separately. JVM timing is diagnostic only. The first run found differences in the existing prototype. Preserve those expectations until independent review.

Research mode requires cases.jsonl, inputs.jsonl and freeze.json. Use the same nested case schema plus explicit approved review status, agreed or adjudicated agreement, authenticity set to authentic, boolean benchmark_eligible, licence_ref or consent_ref, label_basis and a frozen split. Supply campaign_id, translation_group, duplicate_group, domain_group, sender_group, and collection_period (YYYY-MM). Explicit not_applicable is allowed for absent domains or senders. Use verified, unrelated or missing for pair_basis. For verified pairs include the same evidence_id in the input and an evidence row with pair_basis verified. Pass the original authorized URI as observation.uri. Supply only private approved releases. Confirm clearance and verify blinded inputs outside this program. Flags alone cannot authenticate evidence.

Freeze before opening test results. freeze.json contains hashes mapping cases.jsonl and inputs.jsonl to their SHA-256 hex digests, runner_sha256, alert set to High Risk Contradiction, and max_fpr as a numeric fraction fixed using validation. Only held-out test rows are scored. The runner reports counts, abstention by label, coverage, false official matches and false alarms at the fixed decision rule. No probabilistic scores are implied. Further work includes the other families, comparison systems, held-out-family runs and device measurements. The synthetic fixtures cannot establish real-world accuracy.

## C3 and C4 regression follow-up

On the same 180 synthetic development fixtures the original run matched 28 of 60 supported cases. After inspecting these examples and adjusting the rules, 60 of 60 matched. The other 120 (C1, C2, C5 and C6) remain unsupported. This is a regression result on inspected examples. Use new independently labelled pairs to assess generalisation.

The runner uses the shared parser's evaluationEvidence adapter. Duplicate parameters and invalid mandate terms remain rejected and supply a caution signal without any trusted payment fields. Missing or unrelated evidence still supplies no signal. C4 requires explicit recurrence on a mandate action. The multilingual patterns are conservative heuristics and cannot resolve arbitrary negation, speaker roles or complex offers.
