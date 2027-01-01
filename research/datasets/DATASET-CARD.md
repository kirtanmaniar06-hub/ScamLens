# ScamLens Dataset Card — v0.1 (`dataset3`)

| Field | Value |
| --- | --- |
| **Release label** | Dataset v0.1 — Development and research preparation |
| **Working snapshot** | `dataset3` (original name, IDs, and provenance retained) |
| **Domain** | India-first claim-vs-evidence scam detection (focus: UPI direction `C3` and hidden mandates `C4`) |
| **Languages** | English, Hindi (Devanagari), Hinglish (Romanized Hindi/English code-switching); Bengali-script and unknown-language rows held |
| **Status** | Development preparation only; **0 approved real pairs**, **0 approved hard negatives** |
| **License / Redistribution** | Private working snapshot; **no raw data or third-party rows cleared for redistribution** in Git |

## Purpose

Provide an audited, reproducible inventory, schema, governance template, and safe tooling around the existing `dataset3` working snapshot so engineering and research preparation can proceed without claiming an approved benchmark or publishing restricted data.

## Snapshot Composition (Do Not Sum Across Tasks)

- **Messages index:** 8,894 rows (`7,284` working: `2,416` historical/reported + `4,868` mixed/inspired; `1,434` held; `176` suppressed repeated templates). Categories are upstream labels, **not** proof of authenticity.
- **Task-specific feature baselines:** `235,370` URL lexical feature rows, `17,488` email feature rows, `7,299` Android NATICUS + `658` Android TUANDROMD (`7,957` Android feature vectors total). Keep separate by task.
- **Reference registries:** `22,947` historical TRAI headers, `205` RBI contact hosts (historical/limited scope; no automatic allowlisting).
- **Synthetic fixtures:** `180` cases (`60` scenarios × 3 languages), `17` inert synthetic QR images, and `2` simulated official-match controls. Language variants are **not** independent incidents.
- **Unverified review leads:** `8` public UPI candidate groups, `9` institutional QR leads (`AC25` has an amount recorded; `AC19` and `AC23` had changed page hashes), `12` incident leads, and `244` of `255` hard-negative candidates available for review. None are approved.
- **External audit report (separate):** `30` records across `32` source URLs (grades A=0, B=1, C=7, D=15, E=7 as attributed to the supplied report; overlap unknown).

## Allowed Uses

- Engineering validation of JSONL/CSV schemas and `missing_reason` handling.
- Deterministic rule regression testing on the `180` synthetic cases (keeping failures visible).
- Preparing independent reviewer workflows and group-disjoint split logic.

## Explicit Exclusions

- Not a validated benchmark for real-world precision/recall claims.
- Not cleared for public redistribution, model training on unreviewed text, or live app traffic ingestion.
- No live links, real payment identifiers, OTPs, credentials, or victim personal details may be committed to Git.

## Known Biases & Limitations

- Automated language hints (script + Romanized word list + `langid` 0.8 English cutoff) are uncalibrated.
- Automated masking removes some legitimate amounts and cannot certify anonymisation.
- Synthetic scenarios reflect authored templates and prior C3/C4 regression gaps (`28/60` matched, `32` differed, `120` unsupported); do not generalize them to wild performance.
- Authentic UPI pair coverage is currently zero. See [LIMITATIONS-AND-DEFERRED-WORK.md](LIMITATIONS-AND-DEFERRED-WORK.md).
