# Methodology, Annotation Guide, and Proposed Governance

> **Important distinction:** Everything under **Implemented in v0.1** reflects existing scripts and documentation in `dataset3` and this PR. Everything under **Proposed (Not Yet Approved or Implemented)** documents procedures for future research phases and carries **no** legal, ethics, or institutional approval today.

## 1. Implemented in v0.1 (Preparation Pipeline)

- **Integrity verification:** `dataset3/manifest.csv` records SHA-256 hashes for 82 files in the private snapshot; `dataset3/09_audit_reports/input_lineage.csv` maps 64 `dataset2` inputs and their disposition.
- **Automated masking & formula neutralization:** Links, handles, identifiers, numeric runs (`>=4` digits), and alphanumeric tokens are replaced with bracketed placeholders (`[LINK]`, `[HANDLE]`, `[IDENTIFIER]`, `[NUMBER]`, `[TOKEN]`). Values starting with `=`, `+`, `-`, or `@` are prefixed with `'` to prevent CSV formula injection. Automated masking is **not** a certification of anonymisation.
- **Credential & hold quarantine:** Messages matching OTP/PIN/CVV/password/Aadhaar/PAN/IFSC patterns, short texts (`<10` chars), non-text rows, Bengali-script rows, unknown-language rows, and label conflicts are routed to `07_quarantine/message_holds.csv`.
- **Language hints:** Script check (Bengali / Devanagari), Romanized Hindi word-list heuristic (`>=2` hits), then `langid` with a `0.8` English cutoff. Uncalibrated hints only.
- **Duplicate / template grouping:** Case-folded, digit-normalized text hashed into `template_group`. First representative kept in `working`; remaining rows marked `duplicate`. Cross-file group collisions are checked via `index.csv`.
- **Task isolation:** URL lexical features (`235,370`), email features (`17,488`), and Android feature vectors (`7,957`) remain in separate tables. Conflict vectors and truncated email windows are quarantined.

## 2. Annotation Guide (Future Procedure — Not Yet Executed)

When independent human annotation begins:

1. **Independence:** Assign shuffled, blinded sheets (`Reviewer_1` / `Reviewer_2` or `message_review_1` / `message_review_2`) to **two independent fluent reviewers** (English, Hindi, Hinglish as appropriate). Keep expected verdicts and model outputs hidden.
2. **Evidence requirement:** Standalone messages cannot establish payment behaviour. For authentic pairs, reviewers must inspect the redacted message *and* the exact linked payment artifact, verifying direction, payee, amount, and recurrence.
3. **Ground-truth classes:** `Confirmed Scam`, `Benign Transactional`, `Benign Promotional`, or `Ambiguous-Insufficient Evidence`. Record rationale for every decision and a specific reason for every hard negative.
4. **Adjudication:** Measure inter-reviewer agreement (e.g., Cohen's kappa) and resolve **every disagreement** with an independent **third adjudicator**. Unresolved items remain `Ambiguous-Insufficient Evidence` or excluded.

## 3. Proposed Consent, Privacy, Withdrawal, Retention, and Deletion Process

*Status: **Proposed only** — no ethics board approval, consent form sign-off, or legal clearance exists in v0.1.*

- **Consent & purpose:** Before any future real-world intake, document collection purpose, legal/licence basis or explicit informed consent, and permitted publication scope. Do not collect from live app traffic.
- **Storage boundary:** Store raw intake material encrypted, outside Git and public tools, with restricted access. Keep consent records and linkage keys separate from research tables.
- **Proposed retention deadline:** PR `#29` proposed a **30-day maximum** from receipt for raw copies (or earlier if review finishes or permission expires). This retention period is **a proposal awaiting review**, not an approved policy.
- **Withdrawal & deletion:** On withdrawal, halt use of identifiable records and delete linked working copies and backups under the approved protocol, recording only an opaque intake ID, due date, actual deletion date, and reviewer. Disclose limits of irreversible anonymisation prior to enrollment.
- **Publication gate:** Only anonymized, defanged, rights-cleared material may be considered for publication after manual redaction checks confirm payment relationships remain intact without leaking PII.
