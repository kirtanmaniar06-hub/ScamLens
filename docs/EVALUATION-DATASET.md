# Evaluation & Dataset Spec (summary)

Owner: Kirtan, tasks 19 + 21. Full brief in Kirtan PDF.

> **Current milestone status (`Dataset v0.1`):** Development and research preparation only (`dataset3` working snapshot). See [`research/datasets/README.md`](../research/datasets/README.md) and [`LIMITATIONS-AND-DEFERRED-WORK.md`](../research/datasets/LIMITATIONS-AND-DEFERRED-WORK.md). There are currently **zero approved real pairs** and **zero approved hard negatives**; the 5,000+ sample and `>=60%` hard-negative targets below remain **future benchmark goals**.

- Search free datasets first: catalogue licence/size/language/labels/hard negatives.
- Target if building: 5,000+ samples, >=60% hard negatives (genuine bank alerts, parcel, challan, job outreach, AutoPay reminders).
- Classes: Confirmed Scam / Benign Transactional / Benign Promotional / Ambiguous-Insufficient Evidence.
- Languages: English, Hindi, Hinglish first; regional phased. Code-switching required.
- Labelling: 2-3 native speakers, agreement measured, adjudication guide.
- Splits: temporal + domain/sender-disjoint, never random-only. Leave-one-scam-family-out.
- Metrics: precision/recall at low false-alarm rate, abstention calibration, latency/RAM/battery on budget phones.
- Ethics: consent, PII scrubbing automated + manual, encrypted raw storage, deletion deadline, publish only anonymised/defanged data.
- Synthetic data for red-teaming only, never headline accuracy.
