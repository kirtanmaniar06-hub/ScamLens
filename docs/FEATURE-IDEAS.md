# ScamLens — Out-of-the-Box Feature Research

**Date:** 30 December 2026 · **Scope:** Features beyond the notification companion badge, aligned to a cybersecurity mega-project · **Stance:** deep-research options, no MVP lock-in · **Constraints honoured:** India-first, claim-vs-evidence, local-first, zero server storage, student founders, website-APK and/or Play distribution.

## Executive verdict

The strongest expansion is **not** more always-on shields. It is three layers around the core checker:

1. **Procedural circuit-breaker** — panic mode, family co-verification, safe-word protocol, cooling-off delay, Golden-Hour recovery. This attacks how digital-arrest / voice-clone / authorised-payment fraud actually works: authority + fear + secrecy + urgency + isolation.
2. **Claim-vs-evidence audit** — device security audit, pre-install APK vetting, fake job/loan/investment registry verifier, QR evidence card. Deterministic, local, explainable, India-specific.
3. **Artefact inspectors** — document/PDF sanitizer, image metadata + C2PA, email headers, voice-note transcription claim check, hidden-instruction sanitizer for AI agents. Share-sheet driven, no dangerous permissions.

Weak / dishonest-as-pitched ideas to avoid promising: continuous clipboard monitoring (blocked since Android 10), ARP-spoofing detection (data revoked Android 10/11+), ICCID-based SIM-swap detection (privileged since Android 10), live deepfake certainty, community threat map at cold start (server + poisoning + zero-storage conflict), full DNS VPN as v1 (single VPN slot, Play organisation-account/declaration burden, support load), Aadhaar/PAN leak checker or identity vault (creates the honeypot).

Effort key: **S** days–2 weeks, **M** several weeks, **L** months/ongoing operations, for two student developers.

---

## Ranked Top 15

Scoring is judgement across impact × feasibility × research novelty, not a measured benchmark.

| # | Feature | Effort | Impact | Novelty | One-line why |
|---:|---|:---:|:---:|:---:|---|
| 1 | Scam-call Panic Mode + widget/QS tile + cooling-off timer | S–M | Very high | Medium | Breaks isolation in digital arrest/voice-clone at the moment of obedience |
| 2 | Family co-verification packet (no account, share-sheet, timeout = don't pay) | M | Very high | High | Mirrors RBI trusted-person direction without bank integration; works if verifier lacks the app |
| 3 | Device security audit (accessibility, listeners, admins, default roles, patch, guided forwarding/linked-devices) | S–M | High | Medium | Catches persistence layer of trojans/stalkerware after the message is gone |
| 4 | Pre-install APK vetting + India signer registry | M | High | High | "Download KYC.apk" is core India pattern; verdict before install, offline |
| 5 | Fake job/loan/investment registry verifier (RBI DLA, MCA/GST, SEBI `@valid`) | M | Very high | High | Deterministic Indian registry evidence; upfront-fee invariant |
| 6 | Golden-Hour Recovery Kit (1930, bank freeze packet, hash-manifest evidence) | S | Very high post-fraud | Medium | Turns panic into timed sequence; speed materially affects lien/freeze |
| 7 | Safe-word protocol (hash-only storage, drills, rotation, callback pairing) | S | High | Medium | Procedural voice-clone defence; FBI-endorsed pattern, complete ceremony is the novelty |
| 8 | Permission & special-access drift monitor | M | High | Medium | "Yesterday it couldn't read notifications. Today it can. Did you turn that on?" |
| 9 | QR merchant evidence card (claimed vs verified payee, MCC, SEBI `@valid`, direction) | S–M | Very high | Medium–high | QR `pn` is attacker-controlled; force comparison with UPI-app resolved name |
| 10 | Elderly / voice-first guardian mode (vernacular TTS, one decision/screen) | M | High | Medium | Deterministic vernacular claim-checking, not just large fonts |
| 11 | Voice-note transcription + claim check (on-device Indic ASR pack) | M–L | High | High | Request/provenance beats acoustic deepfake detection; Hinglish evaluation is research |
| 12 | Hidden-instruction sanitizer / AI-agent prompt-injection firewall | S–M | Medium–high | High | Consumer AI-safety layer; deterministic Unicode/markup forensics, local |
| 13 | Document & image inspector bundle (PDF active content, metadata strip, C2PA, screenshot consistency) | M | Medium–high | Medium | Share-sheet, local, fits fake notices/offer letters/payment proofs |
| 14 | Password breach checker (HIBP k-anonymity + zxcvbn) | S | High | Low | Excellent trust demonstrator; protocol transparency is the feature |
| 15 | Family scam simulator (Experiencer/Helper/Observer roles + boosters) | M | Medium–high | Medium | Prebunking with Indian scripts; measure behaviour, not quiz recall |

**Honourable mentions (build lite / later):** screen-share shield lite, network-guard lite (Private DNS/captive-portal/evil-twin hints), stalkerware-risk detector (high severity, safety-critical UX), SIM/service-change warning, email-header analyzer, UPI mandate audit guide, romance/investment coach, NFC decode-before-tap, paste-to-check clipboard, guided Bluetooth-tracker check, child-safety incident script, identity-document guidance (not vault), digital-legacy checklist.

---

## Five groundbreaking differentiators

1. **Human circuit-breaker as a system** — Panic Mode + co-verification packet + safe-word ceremony + cooling-off timer + Golden-Hour kit as one designed protocol, in Indian languages, no account, verifier need not install ScamLens. Nobody in the AI Guardian / Truecaller / Google-native set owns this end-to-end. Research claim to test: does procedural interruption reduce simulated payment compliance vs a warning banner?
2. **India registry claim-vs-evidence engine** — RBI DLA + SEBI `@valid` UPI + MCA/GST + TRAI suffix/1600 + `.bank.in` + QR direction/MCC, every field labelled claimed-vs-verified with source date and abstention. Deterministic evidence, not opaque AI score.
3. **Pre-install APK vetting with India signer registry** — share an APK before installing; package/signer/installer/permissions/accessibility components vs curated bank/UPI/govt registry, offline. ScamLens publishes its own signer SHA-256 and teaches checking it — modelling good behaviour in a sideload ecosystem.
4. **Voice-note claim check, not voice-clone detector** — on-device Hindi/Hinglish transcription (optional IndicConformer/sherpa-onnx pack), uncertainty spans, same claim graph as text. Honest abstention where detectors overclaim.
5. **Hidden-instruction sanitizer for the AI-agent era** — visible-vs-hidden diff, Unicode-tag/zero-width/bidi decoding, HTML/PDF hidden channels, cleaned copy with delimiters, Indic-script false-positive care (ZWJ/ZWNJ). Broadens ScamLens from scam checker to personal AI-safety layer; strong demo/research artefact.

---

## Feature families in detail

### A. Human / family layer

**1. Panic Mode.** Enormous "I'm being pressured" button via Glance widget, QS tile, shortcut, notification action. Voice-guided: hang up, real police don't digital-arrest or demand secrecy, call trusted person / callback saved number / 1930 if money sent / installed-app-screen-share branch (airplane mode, uninstall guidance, freeze checklist), 10/30/60-min no-payment timer, family alert packet via share sheet, ≤3 deterministic questions. Verdict: "matches known scam pattern" or "insufficient evidence — verify independently", never "safe".
- Feasibility: non-dialer version high (widget/tile/`ACTION_DIAL`/TTS). In-call hold for PSTN needs default dialer + `InCallService`; WhatsApp/VoIP cannot be held/inspected by third party. Call-screening role screens, doesn't control answered-call audio.
- Privacy/policy: local, no recording; avoid Accessibility/overlay v1 (Play declaration + consent; Android 16 blocks enabling accessibility/sideloading during certain calls).
- Inspiration: Ruko elder voice-first prototype (web simulation, licence unverified — inspiration only). RBI delay/trusted-person proposals: https://www.rbi.org.in/scripts/Bs_C2RAddParagraphComment.aspx?Id=453 · https://www.reuters.com/world/india/rbi-proposes-trusted-person-sign-off-electronic-transfers-curb-fraud-2026-11-23/

**2. Family co-verification.** Signed expiring packet (claimed identity, action, amount/payee if entered, contradictions, case code) sent via existing messaging; structured reply code; timeout = do not pay; two-key rules for large/new-payee/secrecy/OTP/remote-access. Anti-coercion wording for verifier.
- Limits: procedural friction, not transaction authorisation — cannot stop UPI/bank payment without bank integration; never market as co-signing. Push relay would weaken zero-storage claim; share-sheet/QR setup keeps it clean.
- Safety: protected person chooses/revokes verifiers, sees what's shared, delayed emergency override; no location/transaction dashboard defaults (financial-control abuse risk).

**3. Golden-Hour Recovery Kit.** Red "Money already sent" flow: 1930 dial, bank freeze number saved from card/passbook (never scammer-supplied), guided capture (amount/time/UTR/beneficiary/screenshots), local evidence PDF + SHA-256 manifest, cybercrime.gov.in / bank dispute / Chakshu (no-loss) checklists, follow-up reminders, recovery-agent warning. No automated filing, no credential/OTP collection. Hash proves file unchanged after hashing, not claim truth. https://sancharsaathi.gov.in/

**4. Safe-word protocol.** 2–3 unrelated words, shared in person, receiver asks/caller says, separate money vs child-pickup words, rotate after suspicious use, always pair with callback. Store only salted verifier/hash + hint; never display during suspicious call; printable elder card; forgot-word defaults to callback/second person. FBI guidance: https://www.fbi.gov/investigate/cyber/alerts/2024/criminals-use-generative-artificial-intelligence-to-facilitate-financial-fraud

**5. Elderly/voice-first mode.** Large targets, one decision/screen, slow TTS + repeat, TalkBack/captions, voice optional with button equivalent, "Explain simply" + "Tell my family" on every verdict, no account/feed/streaks. Not a launcher/default dialer initially (support/emergency burden). Don't claim `isAccessibilityTool=true` for elder audience. Play policy: https://support.google.com/googleplay/android-developer/answer/10964491

**6. Voice-note claim check.** Share Opus/Ogg/M4A → local decode/transcribe → claim extraction → same rules → transcript with uncertain spans → callback/safe-word advice → delete unless saved. IndicConformer sherpa-onnx int8 ~140–198MB/language (verify artefact/licence; reported MIT model, Apache-2.0 sherpa-onnx), optional signed language packs, never bundle several hundred MB. Hinglish WER hard (community model cards 36–65% by variant — not ScamLens performance). Sayso (MIT) architecture reference: https://github.com/stevengonsalvez/sayso · Models: https://huggingface.co/NiranjanYadavIN/indicconformer-sherpa-onnx

**7. Scam simulator.** Branching Indian scripts (digital arrest, courier/KYC, investment group, fake relative voice note, UPI collect, job/task, sextortion) in Experiencer/Helper/Observer roles; monthly 2-min boosters (prebunking effects decay). ROLESafe CHI 2026, 144 older adults China, Experiencer/Helper improved identification — India transfer needs testing: https://arxiv.org/html/2601.12324v2/ · Prebunking meta-analysis 40 studies/85,373 participants: https://sciety.org/articles/activity/10.31234/osf.io/c9frb_v1 — teach disengage/verify/report, never outsmart live scammer; no real OTP/password entry ever.

**8. Deepfake procedural defence.** Hang up → saved-number callback → safe word → non-social-media question → second family member → payment delay → official-number verification. Detector only as abstaining auxiliary signal; ASVspoof/generalisation work shows sharp degradation under perturbation. https://aclanthology.org/2025.emnlp-main.794.pdf

**9. Child safety (later, scoped).** Pickup code, stranger photo/secrecy/gift-card stop script, sextortion non-punitive response, AI-companion red flags, trusted-adult packet. No covert monitoring/keylogging/location. DPDP under-18 consent + Play Families policy make marketed-to-children version L effort. Verify current law before shipping.

**10. Duress phrase, not duress PIN.** Spoken phrase meaning "coerced, don't approve, escalate" inside family protocol first. Stock Android has no third-party duress PIN; wipe/decoy designs risk escalation and lockout. Needs domestic/elder-abuse threat modelling.

**11. Community threat map — defer.** Server aggregation conflicts zero-storage; cold start; poisoning/Sybil (DP protects contributors, not truth: https://arxiv.org/html/1911.02046v2); rare-type+locality re-identification; low actionability. Better: signed curated threat pack (scripts/actions) + route reports to Chakshu/1930.

### B. Device & network layer

**12. Device security audit.** Ranked Claim→Evidence→Action list: enabled accessibility services, device admins, notification listeners, default SMS/dialer/browser/wallet, overlay-capable apps, sideloaded/recent dangerous-bundle apps, Android/patch level, screen lock, USB debugging, guided call-forwarding interrogation (`*#21#` etc via `ACTION_DIAL`, user reads carrier response, `##002#` erase guidance, per-SIM warning, never auto-dial) and linked-devices guidance (WhatsApp/Telegram/Google/Instagram; attestation, not detection).
- APIs: `AccessibilityManager.getEnabledAccessibilityServiceList`, `DevicePolicyManager.getActiveAdmins`, `NotificationManagerCompat.getEnabledListenerPackages`, `RoleManager.getRoleHolders` (verify OEM quirks), `PackageManager` + `<queries>` targeted vs `QUERY_ALL_PACKAGES` broad (Play declaration, antivirus positioning, approval not guaranteed: https://support.google.com/googleplay/android-developer/answer/10158779?hl=en). Overlay-holder list has no clean API — approximation needs device validation. ScamLens guides to Settings; cannot revoke others' access.
- Two flavours likely: Play (targeted queries, no broad inventory) vs website full-audit (broad visibility, prominent disclosure, encrypted local snapshot, never upload inventory).
- Repos: App Manager https://github.com/muntashirakon/appmanager (GPLv3+ — UX patterns, code copying carries copyleft), εxodus app (GPL-3.0), Hypatia https://github.com/Divested-Mobile/Hypatia (AGPL-3.0, discontinued — architecture lesson only).

**13. Pre-install APK vetting + fake-app checker.** Share/pick APK before installing: `getPackageArchiveInfo(GET_PERMISSIONS|GET_SIGNING_CERTIFICATES)`, signer SHA-256 (`signingInfo.apkContentsSigners` API 28+), installer (`getInstallSourceInfo` API 30+, hint not proof), dangerous permissions, accessibility/listener/admin components, target SDK, label/icon lookalike vs curated India registry (banks/UPI/IRCTC/DigiLocker/UMANG signer hashes from genuine installs, signed data pack, key-rotation process). No `QUERY_ALL_PACKAGES`/`REQUEST_INSTALL_PACKAGES` needed if ScamLens never installs. Icon perceptual-hash: speculation until labelled fake-APK test set.

**14. Permission drift monitor.** Encrypted local baseline (granted dangerous permissions, special-access states, roles, installer, version) + WorkManager diff; alert only high-risk drift, quiet weekly digest otherwise. Broadcasts visibility-filtered — periodic diff is reliable path; OEM killing makes "real-time" dishonest. Cannot observe permission use (AppOps history privileged; Shizuku tools like AppOpsNext GPL-3.0 are concept only: https://github.com/1zumiii/AppOpsNext).

**15. Screen-share shield lite.** Panic flow + remote-access package presence (`<queries>`, recent install, foreground via opt-in `PACKAGE_USAGE_STATS`) + call-context fusion warning (overlay needs declaration/grant; full-screen activity/notification fallback; UsageStats latency seconds-scale, validate OEMs). Own-window `FLAG_SECURE`, Android 14 screenshot / 15 recording callbacks report ScamLens' own UID visibility only — cannot detect another app sharing banking app, accessibility reading won't trigger. State limits in product. https://android-developers.googleblog.com/2024/03/the-second-developer-preview-of-android-15.html

**16. Stalkerware-risk detector.** Scored audit subset as risk indicators, never proof/clean verdict: sideloaded accessibility+listener+admin, hidden icon/generic name, permission bundle, low target SDK, background data/battery. Safety UX non-negotiable: discreet wording, no lockscreen naming, no auto-uninstall (escalation/evidence), document→help→planned removal, legitimate-reason explanations (MDM, parental, disability tools). TinyCheck deprecated/repo 404 in later checks; fork https://github.com/besendorf/TinyCheck (Apache-2.0) for IOC concept; Pi-based network check is not a consumer phone feature. AV-Comparatives/EFF 2025: https://av-comparatives.org/tests/stalkerware-test-2025/

**17. Network-guard lite.** On join/on demand: captive-portal/validated/VPN capabilities, Private DNS state (`LinkProperties`), Wi-Fi security type (API 31+), evil-twin hints (same SSID security/BSSID-OUI change, gateway/DNS fingerprint change vs hashed local history), captive-portal credential warning, guide to strict Private DNS (user sets it; resolver sees queries — present trade-offs). Limits: scan throttling/permission gating, many legitimate APs per SSID (lab fake-AP accuracy won't transfer — caution, never "rogue AP detected"), TLS already defeats most café interception. SSID/BSSID history is location history: hash + TTL, never upload.

**18. Full DNS VPN — defer.** `VpnService` blocklist/DoH feasible but single VPN slot, Play VpnService declaration + organisation-account requirement, battery/OEM/banking-app support burden, low novelty. Learn from Rethink https://github.com/celzero/rethink-app (Apache-2.0, most reuse-friendly), NetGuard https://github.com/M66B/NetGuard (GPL-3.0), TrackerControl https://github.com/TrackerControl/tracker-control-android (GPL-3.0; Play Slim vs full split is distribution precedent), PCAPdroid (GPL-3.0). Play VpnService policy: https://support.google.com/googleplay/android-developer/answer/12564964?hl=en-GB

**19. SIM/service-change warning.** Sudden no-service/subscription-change + action script (call operator/bank from another phone, freeze, 1930, Sanchar Saathi connections check). ICCID/IMSI privileged since Android 10 — ICCID-watching designs dead: https://source.android.com/docs/core/connect/device-identifiers · Subscription-ID change signal is speculation until OEM/carrier tested. Warning, not detector.

**20. Clipboard paste-to-check.** Explicit tap while focused: classify UPI/account/IFSC/URL/OTP-like/crypto, lookalike/shortener/punycode warnings, saved-payee mismatch, one-tap clear. Background monitoring impossible Android 10+ (focused app/IME only), read toast Android 12+, sensitive-clip Android 13+. Never promise swap-malware watching; keyboard route not worth trust/policy cost. https://developer.android.com/privacy-and-security/risks/secure-clipboard-handling

**21. Bluetooth tracker — guided/manual only.** OS unwanted-tracker alerts Android 6+/iOS 17.5+ (2024) plus AirGuard https://github.com/seemoo-lab/AirGuard (Apache-2.0, TU Darmstadt; ≥3 sightings changed locations, local-only) already cover spec trackers. ScamLens: guided OS check + optional manual scan snapshot, stalkerware-safe evidence guidance. Always-on is M–L, battery/permission/location-history cost, low scam impact.

**22. NFC decode-before-tap.** In-app reader mode decodes NDEF URL/UPI payload with QR verdict before acting; audit NFC/default wallet/HCE payment apps. Cannot intercept others' NFC or detect relay (NGate/RatOn-class HCE relay is vendor-reported). Small completeness add-on; UPI QR risk dwarfs tap-card risk in India.

**23. ARP-spoofing detector — do not build.** `/proc/net/arp` revoked target Android 10+, `ip neigh` broken target 11+ for normal apps. Indirect network-guard signals are honest substitute.

### C. Identity, credential & document layer

**24. Fake job/loan/investment verifier.** Loan: RBI Digital Lending Apps directory (since 1 Jul 2025, lender-reported, listing ≠ RBI approval), KFS/APR/cooling-off/grievance, upfront fee or contacts/photos/call-log demand = hard stop, Sachet complaint route. Job: CIN structure + MCA master-data guidance (existence ≠ recruiter/vacancy legitimacy), GSTIN, independently-found contact check, candidate-pays = hard stop. Investment: SEBI registration + `@valid` UPI handles (since 1 Oct 2025, e.g. `abc.brk@validhdfc`) / SEBI Check; personal UPI for broker/RA/PM collection = strong contradiction. Don't scrape govt portals as core (terms/CAPTCHA/staleness); local parsing + official deep links + dated snapshots if legally obtainable. Every result: source date, absence ≠ proof.

**25. QR merchant evidence card.** Parse `upi://pay` (pa/pn/mc/am/tn/tr/sign) and BharatQR/EMVCo TLV. `pn` attacker-controlled — label claimed vs UPI-app-resolved verified name. Warnings: personal-VPA-for-business pattern, MCC mismatch, prefilled amount, invoice mismatch, lookalike VPA, investment without `@valid`, receive/refund claim + pay intent direction contradiction. Signed-QR absence weak evidence; don't claim signature validation without verified PSP/NPCI key discovery. No public NPCI VPA-reputation API found — opaque trust score would be speculative/privacy-heavy; use Verified/Contradiction/Insufficient evidence.

**26. Password breach checker.** HIBP Pwned Passwords k-anonymity: local SHA-1, send 5-char prefix, `Add-Padding: true`, compare suffix locally; free/unauthenticated per HIBP. https://haveibeenpwned.com/NIST · zxcvbn4j (MIT) offline strength: https://github.com/nulab/zxcvbn4j/ · Limits: password only, email lookup separate paid API, not-found ≠ safe, prefix/IP/timing still reach HIBP — say so precisely. Dummy-password demo builds trust.

**27. PDF/document inspector + sanitizer.** Inspect: metadata/XMP, embedded files, JavaScript/OpenAction/Launch/SubmitForm, URI annotations, forms, hidden layers; extract links into URL checks; claim-vs-metadata/link contradiction. Sanitize copy: strip JS/attachments/external actions/metadata, optional flatten-to-image rebuild; warn signatures/legal validity, never overwrite original. Pikepdf sanitize checklist: https://pikepdf.readthedocs.io/en/latest/topics/sanitize.html · PdfBox-Android (Apache-2.0, heavy/older line) candidate; MAT2 https://github.com/jvoisin/mat2 (LGPL-3.0, desktop/Python — checklist, don't embed). Isolated process, limits, never execute PDF JS, SAF/share input only.

**28. Image metadata / C2PA / screenshot consistency.** EXIF GPS/device/time/software display + cleaned copy; C2PA validation where present via contentauth/c2pa-android https://github.com/contentauth/c2pa-android/ (Apache-2.0, API 28+, Keystore/StrongBox) — absence ≠ fake, platforms strip manifests, provenance ≠ scene truth. Payment screenshots: cross-check amount/payee/time/UTR format vs expected; screenshot never settlement proof, confirm in bank/UPI app. Forgery ML/ELA fragile after recompression; 2026 SECUREPAY validation incomplete, ScreenGuard evaluated generic docs — benchmark with abstention is the research contribution, not headline accuracy.

**29. Email-header analyzer.** Paste headers/.eml: Authentication-Results SPF/DKIM/DMARC/ARC, alignment vs visible From, Reply-To/Return-Path/Message-ID, lookalike domains, received hops, link extraction. DMARC pass ≠ legitimate (attacker lookalike passes all). Offline results are provider-stamped, label as such; DKIM re-verify needs raw message + DNS. UX friction (raw headers hard on mobile) limits impact. Reference: https://github.com/Ganeshredd/phish-header-analyzer (MIT, concepts/test cases, reimplement Kotlin).

**30. UPI mandate audit guide.** Where to view/pause/revoke in UPI app/NPCI UPI Help, local subscription register + pre-debit reminders + monthly unknown-mandate review, mandate-vs-subscription distinction, refund/KYC-created mandate red flags. No third-party mandate API; direct revocation needs authorised UPI/banking participation — not feasible, never claim it. Avoid SMS/notification scraping initially.

**31. Romance/investment coach.** Non-judgmental timeline interview: contact origin, identity avoidance, platform move, romance→investing turn, guaranteed returns, small payout, secrecy/borrowing, withdrawal-tax hard stop, personal-UPI/crypto/non-`@valid` payment, recovery-fee second wave. Family summary generation, registry verifier link, Golden-Hour jump. Effectiveness under emotional manipulation unproven — user research + safeguarding review required. Pig-butchering pattern sources in slice research; 2025 romance-scam scoping review (62 studies) supports distinct scripts.

**32. Identity-document guidance, not vault.** No Aadhaar/PAN leak checker (no authoritative public API found; collecting numbers creates honeypot), no full-document vault/OCR index/cloud backup. Instead: DigiLocker/mAadhaar/UIDAI guidance, masked Aadhaar, Virtual ID, biometric lock, auth-history review, sharing checklist (purpose, masked, recipient/date watermark, delete downloads), pointer list (type/issuer/last-4/expiry) without document. Recheck primary UIDAI/DigiLocker pages before shipping instructions. If vault ever built: Keystore + biometric-gated key, FLAG_SECURE, no backup/analytics, coercion/recovery design — L effort, low novelty.

**33. Digital-legacy checklist.** Emergency contacts, safe-word, Google Inactive Account Manager guidance, bank/insurer/subscription inventory without secrets, sealed printed envelope, annual review. Reject server dead-man's switch (zero-storage conflict, false trigger, impersonation, inheritance law).

### D. AI-safety layer

**34. Hidden-instruction sanitizer.** Share text/HTML/PDF/OCR: visible-vs-hidden diff, Unicode-tag/zero-width/bidi/variation-selector decoding, HTML comments/display-none/white-on-white/tiny text/metadata/alt-text, bounded base64/hex decoding, AI-addressed imperatives, cleaned delimited copy, risk explanation not safety guarantee. OWASP: pattern filters alone incomplete. https://cheatsheetseries.owasp.org/cheatsheets/LLM_Prompt_Injection_Prevention_Cheat_Sheet.html · Research context: firewall-at-agent-tool-interface paper arXiv:2510.05244 (2025, rev. 2026) http://arxiv.org/abs/2510.05244v1 ; Android accessibility-tree injection arXiv:2608.08939 (2026) https://arxiv.org/abs/2608.08939 with benchmark repo https://github.com/rahuldeiv/Not-An-A11y . Tools: trapwatch https://github.com/sysk32/trapwatch (MIT), hermes-injection-guard https://github.com/moneya/hermes-injection-guard (licence unverified), cordon https://github.com/LucianaiB2004/cordon (maturity/licence unverified). Indic-script care: ZWJ/ZWNJ legitimate — show findings, preserve sequences, test Devanagari false positives. Explicit paste/share only; no background clipboard promise.

---

## Bundles by horizon

**Core expansion (coherent, Play-safe):** Panic Mode + co-verification + safe-word + Golden-Hour + elderly presentation; device audit lite + pre-install APK vetting; registry verifier + QR evidence card; password checker; share-sheet document/image inspector.

**Differentiators to prototype/research:** voice-note claim check, hidden-instruction sanitizer, family simulator, permission drift, screen-share fusion.

**Later / evidence-gated:** stalkerware scoring (safety review), child mode (policy), mandate audit, email headers, C2PA, network-guard lite, manual Bluetooth scan, NFC decode.

**Defer/reject:** full DNS VPN v1, community map, Aadhaar/PAN leak checker/vault, server legacy switch, ARP detector, background clipboard, ICCID SIM detector, live deepfake certainty, opaque trust scores, direct mandate revocation, automated govt/bank filing, covert family/child monitoring.

## Research questions to validate

1. Panic Mode vs warning banner: simulated payment compliance reduction?
2. Cooling-off 10 vs 30 vs 60 min: urgency break vs abandonment?
3. Co-verification completion when verifier lacks ScamLens; elder completion rate?
4. Safe-word recall 30/90 days, hash-only vs displayed?
5. Hindi/Hinglish ASR error on consented compressed voice notes; verdict-change rate?
6. Sanitizer false positives on legitimate Indic text?
7. Simulator role transfer to new script after one month?
8. Audit comprehension: do users act correctly on accessibility/listener findings without disabling legitimate disability tools?
9. APK registry coverage/rotation maintenance cost for top 50 India finance/govt apps?
10. Registry verifier decision change vs generic red-flag list on consented cases?

## Licence / borrowing summary

Apache-2.0 (reuse with attribution, still review): AirGuard, Rethink, c2pa-android, PdfBox-Android, sherpa-onnx. MIT: zxcvbn4j, Sayso, trapwatch, phish-header-analyzer. GPL-3.0/AGPL-3.0 (concepts/UX only unless ScamLens accepts copyleft): App Manager, εxodus, Hypatia, NetGuard, TrackerControl, PCAPdroid, AppOpsNext, MAT2 (LGPL-3.0). Unverified licence/maturity — do not borrow code: Ruko, hermes-injection-guard, cordon, BankShield AI.

## Uncertainty flags

RBI trusted-person/delay are proposals, not general law. Registry contents lender/regulator-reported and stale-prone. Signed-QR verification access, NPCI VPA reputation API, mandate API, Aadhaar/PAN leak API: not found, treated as unavailable. ASR/forgery/simulator effectiveness: model-card/lab/foreign-context evidence, India validation required. Play declaration outcomes (QUERY_ALL_PACKAGES, PACKAGE_USAGE_STATS, overlay, VpnService) depend on reviewer practice. OEM behaviour (roles, overlay state, subscription IDs, Wi-Fi throttling, UsageStats latency) needs device matrix: Pixel, Samsung, Xiaomi/Redmi, Vivo, Oppo/Realme, OnePlus. India copy (DoT forwarding, TRAI SIM rules, CERT-In/I4C advisories, UIDAI flows) needs primary-source recheck before shipping.
