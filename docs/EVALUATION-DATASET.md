# Evaluation & Dataset Spec (summary)

Owner: Kirtan, tasks 19 + 21. Full brief in Kirtan PDF.

- Search free datasets first: catalogue licence/size/language/labels/hard negatives.
- Target if building: 5,000+ samples, >=60% hard negatives (genuine bank alerts, parcel, challan, job outreach, AutoPay reminders).
- Classes: Confirmed Scam / Benign Transactional / Benign Promotional / Ambiguous-Insufficient Evidence.
- Languages: English, Hindi, Hinglish first; regional phased. Code-switching required.
- Labelling: 2-3 native speakers, agreement measured, adjudication guide.
- Splits: temporal + domain/sender-disjoint, never random-only. Leave-one-scam-family-out.
- Metrics: precision/recall at low false-alarm rate, abstention calibration, latency/RAM/battery on budget phones.
- Ethics: consent, PII scrubbing automated + manual, encrypted raw storage, deletion deadline, publish only anonymised/defanged data.
- Synthetic data for red-teaming only, never headline accuracy.
