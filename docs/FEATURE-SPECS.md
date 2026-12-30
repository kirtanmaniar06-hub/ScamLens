# ScamLens — Exact Feature Specifications (beyond notification badge)

Date: 30 Dec 2026. Status: deep-research spec, no MVP lock-in. India-first, claim-vs-evidence, local-first, zero server storage by default.
Verdict taxonomy everywhere: **HIGH RISK — CONTRADICTION / CAUTION — VERIFY / VERIFIED OFFICIAL MATCH / INSUFFICIENT EVIDENCE**. Never "SAFE" from absence of signals. LLM never issues verdict, never overrides structural contradiction, never writes free-form warnings (deterministic translated templates only).
Shared budgets (targets to validate, not measured facts): notification hot path <750ms p95 on 4GB phone; manual scan <2s local; core APK target <35MB + signed country packs; offline-first for all Tier-0 checks.
Shared privacy: redaction in RAM before cache (OTP/Aadhaar/PAN/card/account), Keystore AES-256-GCM ephemeral case cache TTL 24h default, no analytics SDK by default, hash-prefix/OHTTP reputation only, opt-in per-action cloud.
Shared Play posture: zero-Accessibility core, no READ_SMS/READ_CALL_LOG in core (Play restricts SMS/Call Log to default handler apps), narrow `<queries>` before QUERY_ALL_PACKAGES, prominent disclosure for notification access.

Sources key: [NLS] https://developer.android.com/reference/android/service/notification/NotificationListenerService · [MLKit] https://developers.google.com/ml-kit/vision/text-recognition/v2/android · [SB] https://developers.google.com/safe-browsing/reference/#v5.hashes · [WebRisk] https://cloud.google.com/web-risk/pricing · [OWASP-PI] https://genai.owasp.org/llmrisk/llm01-prompt-injection/ · UPI mandate params (secondary, verify vs NPCI primary before build): https://docs.juspay.io/upi-merchant-stack/docs/mandates/register-mandate-intent · TRAI suffix/1600 summaries (secondary): https://www.smsgatewayhub.com/trai-regulations
Uncertainty: Play policy, TRAI/NPCI rules and Android version behaviour change; re-verify primary texts at build time. Latency/accuracy numbers are engineering targets/hypotheses unless cited.

---

## 1. Universal paste / share / screenshot analyzer
- **Flow:** Share-to-ScamLens from WhatsApp/SMS/Gmail/browser, paste text/link, or pick screenshot (Photo Picker, no storage permission) → redaction preview → analysis → verdict card (Claim / Evidence / Uncertainty / Safe next step) → actions: Open original (with warning), Ask Family, Report, Delete case.
- **Inputs:** text, URL, image, PDF (isolatedProcess parse, decompression caps, no JS/macros), voice note (optional local ASR, ≥4GB gate).
- **Signals/rules:** entity extraction (amount, direction verbs receive/refund vs pay, recipient, domain, sender, mandate), contradiction rules C1–C6 (channel, domain sovereignty, direction inversion, hidden mandate, process impossibility, artifact-type), OCR ML Kit Latin+Devanagari bundled (~4MB/script/arch; unbundled ~260KB + Play Services download) [MLKit], QR decode inside screenshot, hidden-Unicode scan.
- **Verdict UX:** 2–4 evidence bullets, highlighted spans in screenshot, "what would change this verdict" line.
- **Permissions:** none core; CAMERA only if scan-in-app. **Offline:** full Tier-0. **Latency:** OCR+rules <750ms target; ASR 1–3s.
- **FP handling:** "Not a scam" stores salted local hash allowlist w/ cooldown, no upload; hard negatives in benchmark (genuine bank/parcel/challan/job).
- **Privacy/Play:** share intent exported=false components except share target; sanitize nested intents; FLAG_SECURE on verdict.
- **Tests:** Hinglish refund screenshot + QR; genuine OTP screenshot (must not store OTP); blurred OCR → abstain; image-only phishing; PDF with QR.
- **Improvements:** dual-reader (visible text vs hidden text diff), screenshot provenance (C2PA check), on-device code-mixed encoder (MuRIL/HingBERT class) only to rank abstentions, calibrated abstention.

## 2. QR / UPI claim-vs-evidence scanner incl. mandate
- **Flow:** Camera scan or screenshot QR or upi:// intent intercept (user-initiated) → decode → plain-language decode card "Money LEAVING ₹X to Y" → if claim context present (shared chat text) compare → verdict → never auto-open UPI app on high risk; copy-safe details.
- **Inputs/signals:** `upi://pay` pa/pn/am/cu/mc/tr/tn/mode/sign/orgid; `upi://mandate` pa/pn/mn/am/amrule(EXACT/MAX)/recur/recurvalue/recurtype/validitystart/end/purpose/fam/rev; collect residual. pn is maker-typed, not verified name — display pa prominently, warn pn spoofable. Mandate: cap, frequency, validity, revocable flag, purpose codes; no-PIN thresholds ₹15,000 / ₹1,00,000 regulated categories (verify NPCI/RBI primary).
- **Rules:** receive/refund/prize claim + pay/mandate URI = contradiction; one-time claim + recur≠ONETIME = hidden mandate; amount mismatch; personal VPA on commercial claim; unsigned QR claiming bank/govt; tn prompt-injection scan.
- **Permissions:** CAMERA (scan only). **Offline:** full. **Latency:** <150ms decode+rules target.
- **FP:** legit merchant static QR no amount → caution-verify name aloud, not high risk; sticker-swap: compare pa vs locally stored prior QR for same place (opt-in).
- **Tests:** refund QR, mandate MAX ₹15,000 MONTHLY disguised ₹1 trial, dynamic QR amount lock, EMVCo BharatQR, malformed/duplicate params, URL-encoded homoglyph VPA.
- **Improvements:** EMVCo TLV parser for international packs, signed-QR verification where orgid/sign present, mandate pre-debit notification watcher (24h notice), merchant registry allowlist signed bundle.

## 3. Link / URL scanner + opt-in detonation
- **Flow:** Paste/share/notification link → local analysis instant → optional "Detonate safely (cloud, opt-in)" with consent + PII warning → screenshot/redirect chain verdict.
- **Signals:** canonicalization, punycode/IDNA, UTS#39 confusable skeleton vs brand registry, .bank.in/.gov.in sovereignty, shortener/redirect expansion (local HEAD only with warning vs cloud), domain age/RDAP (minimal indicator), TLS cert, URL userinfo-@ trick, BiDi controls, APK-download path, hash-prefix reputation: Safe Browsing v5 hashes.search 4-byte prefix, non-commercial only [SB]; commercial = Web Risk (100k lookup free/mo then $0.50/1k; hash confirm $50/1k — cost trap, cache/filter first) [WebRisk].
- **Detonation:** Firecracker microVM + headless Chromium, egress firewall/SSRF blocks (RFC1918/metadata), Indian residential proxy vs cloaking, dedupe by canonical URL hash, denial-of-wallet circuit breaker. Cost model ~$0.0025–0.005/scan self-hosted = estimate.
- **Permissions:** INTERNET only for lookup/detonation; core works offline with Binary Fuse filter snapshot.
- **FP:** legit branded shorteners (bank/parcel) allowlist; new-domain alone = caution not high.
- **Tests:** typosquat bank, shortener→APK, cloaked geo-fenced phish, credential-harvest form detection in detonation DOM, SSRF payloads.
- **Improvements:** OHTTP relay for hash lookup, visual logo/brand similarity in detonation screenshot, form-field semantics (OTP/PIN/CVV ask = contradiction), certificate transparency checks.

## 4. APK pre-install + installed-app audit
- **Flow:** Share/pick .apk → static audit card before install → "Do not install" / caution / no-known-signs; installed audit list with risk reasons + uninstall guidance (Safe Mode steps if accessibility-locked).
- **Signals:** getPackageArchiveInfo manifest/permissions/exported components/signing cert/installer source; dangerous combos RECEIVE/READ_SMS+INTERNET, Accessibility+overlay, notification listener, device admin, hidden launcher icon, impersonating package/label/icon vs registry, document-claim vs .apk artifact contradiction, sideload source.
- **Permissions:** none for picked file (SAF); installed audit needs QUERY_ALL_PACKAGES (Play: antivirus/security core only, declaration) else narrow `<queries>` degraded mode.
- **Offline:** full static; hash lookup optional; async cloud dynamic only novel APK opt-in, never sync emulation.
- **Latency:** <500ms static target; ZIP-bomb caps in isolatedProcess.
- **FP:** legit banking/loan apps with SMS permission → explain combo+source, not blanket malware label; Play-installed + known signer downgrades.
- **Tests:** WeddingInvitation/challan trojan samples (research handling), packed DEX → abstain+hash, split APK, fake ScamLens clone cert mismatch.
- **Improvements:** DEX string/URL extraction, permission-combo graph scoring, signer reputation, YARA-style rules signed bundle, MobSF in CI for own app.

## 5. Call screening + fake-call / digital-arrest panic mode
- **Flow:** CallScreeningService role → unknown PSTN call: allow/silence/reject per rules + post-call card; in-call panic widget/QS tile: "Is someone claiming police/bank/arrest?" → hang-up script, family alert, 1930.
- **Signals:** number series (1600 BFSI service, 140 promo, 10-digit claiming bank = mismatch; TRAI phased 1600 adoption Jan–Mar 2026, verify primary), international prefix, STIR/SHAKEN attestation if exposed (uncertain pass-through — test), repeat/velocity, unknown call + banking-app foreground + long duration behavioural chain.
- **Hard limits:** no WhatsApp/Telegram VoIP screening, no call audio, no live voice-clone detection. Say so in UI.
- **Permissions:** ROLE_CALL_SCREENING; no READ_CALL_LOG core. **Offline:** rules local; reputation hash-prefix optional.
- **FP:** genuine bank 1600, delivery/doctor unknown → silence-not-reject default, allowlist contacts locally.
- **Tests:** spoofed 1600 (must not say verified), 10-digit "HDFC", digital-arrest script card comprehension, OEM dialer variance.
- **Improvements:** post-call Deep View linking call+SMS+payment chain, callback-to-official-number one tap from registry, elder friction card during unknown call+banking.

## 6. SMS / message guard
- **Flow:** Notification-listener preview guard (WhatsApp/Telegram/SMS/Gmail) companion badge; manual paste/share fallback; default-SMS role NOT required core.
- **Signals:** sender header grammar (DLT -P promo/-S service/-T transactional/-G govt; bank claim from -P/10-digit = contradiction), URL whitelist expectation, urgency+link/APK, OTP-request impossibility, GhostPairing linking-code pattern, MMI forwarding codes (*21*/*67* etc → ##002# guidance).
- **Limits:** preview-dependent, Android 15+ OTP redaction to untrusted listeners, RCS previews only, no READ_SMS unless default handler (Play).
- **Permissions:** notification access special grant + POST_NOTIFICATIONS. **Offline:** full rules.
- **FP:** genuine -T alerts, parcel tracking, legit -P promos classified benign-promo not scam.
- **Tests:** fake KYC -P, genuine OTP redacted, WhatsApp preview hidden → silent, group summary dedupe.
- **Improvements:** sender-registry signed bundle, conversation-chain state machine (pitch→link→payment), language/code-switch classifier for abstentions.

## 7. Screen-share / remote-access shield
- **Flow:** Detect remote-access app install/launch (AnyDesk/TeamViewer/QuickSupport/RustDesk via `<queries>`), virtual display/MediaProjection indicators, accessibility enabled mid-call → interrupt card "Stranger may be watching — hang up, airplane mode" + uninstall steps.
- **Signals:** composite: active call + projection/virtual display + finance app foreground; new accessibility service; clipboard OTP paste context (explicit paste only, background clipboard blocked Android 10+).
- **Limits:** cannot kill projection/hang up without root/MDM; private virtual displays may be missed; Android Auto false positives — exclude.
- **Permissions:** usage access optional opt-in only; core via queries + notification/call state minimal.
- **Tests:** AnyDesk during call, legit IT support, screen recording own app, scrcpy/ADB evasion documented.
- **Improvements:** finance-app pause guidance mirroring Google pilot, OTP-entry warning overlay-free (notification), post-incident credential rotation checklist.

## 8. Family circle / safe-word / ask-before-pay
- **Flow:** Create circle via QR/invite code (no account, keys exchanged locally), set safe-word (locally encrypted, never server), Ask Family sends redacted evidence card via user's own messenger share; 30s pause timer before proceeding on high risk.
- **Signals:** high-risk verdict, unknown payee amount threshold user-set, voice-emergency panic triggers safe-word prompt + callback saved number.
- **Privacy:** no contact upload; evidence card redacted preview before share; family replies out-of-band (no ScamLens server).
- **FP/friction:** pause only high-risk/threshold, snooze with reason logged locally.
- **Tests:** safe-word never in notification/logs/backup; elder completes ask flow <60s; compromised family account warning.
- **Improvements:** threshold co-signing UX (not cryptographic payment control — cannot block UPI app), scheduled check-in for elders, duress word variant research.

## 9. Golden-Hour recovery packet
- **Flow:** "Money lost" panic button → 60-second packet: amount/time/UTR/payee/screenshots redacted → dial 1930, cybercrime.gov.in copy blocks, bank freeze/Kill Switch directory, Chakshu report, RBI Sachet/SEBI where relevant → checklist with timestamps.
- **Signals/inputs:** user-entered + parsed from debit SMS screenshot; honest liability note (PIN-authorized ≠ automatic refund; RBI small-value framework verify current primary).
- **Permissions:** none; ACTION_DIAL tel:1930. **Offline:** packet local, calls need network.
- **FP:** anti-recovery-scam warning prominent; never pay recovery agents.
- **Tests:** packet completion time with stressed/elder users, redaction correctness, dead-link registry freshness.
- **Improvements:** bank-wise freeze numbers signed registry, e-Zero FIR availability by state, evidence vault encrypted export PDF.

## 10. Elderly / low-literacy Saral mode + voice
- **Flow:** 3 big buttons (Check message / Check QR / Money lost), shape+colour+text, on-device TTS warnings in major Indian languages, speak-to-check, caregiver setup mode.
- **Signals:** same engine, simpler verdicts, slower pace, repeat-back amount/direction.
- **Permissions:** RECORD_AUDIO only on tap. **Offline:** TTS offline voices; size ~1.8MB/language estimate.
- **Tests:** comprehension study 60+ users, colour-blind simulation, Hindi/Marathi/Tamil voice warnings, font scaling 200%.
- **Improvements:** dialect/code-switch ASR benchmark, pictogram direction graphics (money leaving), family remote setup via QR config.

## 11. Device security audit
- **Flow:** One-tap audit report card: sideloaded/iconless apps, accessibility services enabled, notification listeners, device admins, call forwarding status guidance, unknown-sources per app, Play Protect status guidance, OS patch level, linked-devices checklists (WhatsApp/Telegram/bank — guided, cannot read programmatically), SIM/eSIM change alerts guidance.
- **Permissions:** queries + optional QUERY_ALL_PACKAGES declaration; no silent remediation.
- **FP:** legit accessibility users — explain, never shame/disable.
- **Tests:** trojan with accessibility+hidden icon flagged; clean device no alarm fatigue.
- **Improvements:** audit diff over time (new listener/admin since last audit), CIS/MASVS-aligned checklist mapping.

## 12. Prompt-injection / hidden-instruction inspector
- **Flow:** Paste/share text, screenshot, PDF, QR note → dual-reader diff: visible vs hidden (zero-width, white-on-white OCR mismatch, HTML comments, Unicode tag/BiDi, metadata) → highlighted hidden instructions → "Do not paste this into AI assistant / do not follow" + sanitized copy.
- **Signals:** invisible Unicode, instruction verbs aimed at AI ("ignore previous", "mark safe", "send OTP"), encoded blobs, tn/URL-fragment payloads. OWASP LLM01: no fool-proof prevention, least privilege + segregation + human approval [OWASP-PI].
- **Own-pipeline rule:** untrusted content is data never instructions; deterministic verdict cannot be downgraded by content.
- **Tests:** QR tn injection, PDF hidden layer, screenshot steganography text, base64 instruction.
- **Improvements:** sanitizer export for safe AI use, agent-action gateway pattern documentation, red-team corpus.

## 13. Deepfake media checker — honest limits
- **Flow:** Share image/video/audio → provenance first (C2PA Content Credentials valid? signer? AI assertion?), watermark check where supported, metadata, reverse-context guidance, claim check (celebrity investment → SEBI registry) → verdict mostly INSUFFICIENT EVIDENCE + process steps.
- **Limits:** absent C2PA/watermark proves nothing (stripped by WhatsApp/screenshots); detectors degrade heavily real-world; no live call detection. Never % fake score as headline.
- **Permissions:** none core. **Offline:** C2PA/metadata local; cloud detector opt-in only with upload warning.
- **Tests:** stripped WhatsApp forward → abstain; valid C2PA AI image → provenance verdict; genuine photo no credentials → not labelled fake.
- **Improvements:** durable credentials/fingerprint lookup, source-account verification, safe-word process integration over forensics.

## 14. Community reporting with abuse resistance
- **Flow:** Report number/domain/VPA/APK hash from verdict card → redacted indicator only → quorum + allowlist checks → signed delta feed to devices (Binary Fuse snapshot + hourly delta).
- **Abuse resistance:** Play Integrity attestation, rate quotas, reporter reputation server-side minimal (conflicts zero-storage — separate opt-in reporting service, disclose), TRAI 140/1600 + merchant allowlists never blanket-tagged, decay/expiry, dispute/appeal, defamation-safe wording "reported/unverified indicators".
- **Privacy:** no message content, no reporter identity in feed; poisoning red-team (Sudha Murty number mislabel lesson).
- **Tests:** poisoning burst, legit bank number report blocked, stale indicator expiry.
- **Improvements:** hash-prefix/OHTTP lookup, analyst review queue, Chakshu forwarding guidance instead of duplicating govt DB.

## 15. Browser extension companion — app interface summary
- **Flow:** Extension checks links/pages in browser (see companion research), sends only verdict metadata to app via QR/deep-link/share when user taps "Send to ScamLens"; app shows same evidence card, family/recovery actions. No account sync, no browsing history transfer.
- **Interface contract:** signed JSON {verdict, ruleIds, domainHash, timestamp, evidenceBullets} via QR or local network pairing code; app validates schema, never auto-opens URL.
- **Permissions:** app none extra; extension minimal host permissions.
- **Tests:** forged QR verdict rejected, stale timestamp warning, domain mismatch.
- **Improvements:** shared signed rule bundles app+extension, unified brand registry.

## Cross-cutting improvements (latest research)
Rules-first + calibrated discriminative ML + abstention; signed Ed25519 rule/model/registry bundles TUF-style anti-downgrade; Binary Fuse offline filters; isolatedProcess parsers + fuzzing (Jazzer) UPI/URL/QR/APK parsers; OWASP MASVS L1+L2 self-audit (storage/crypto/network/platform/code/privacy groups); reproducible benchmark hard-negatives ≥60%, out-of-time splits; OEM survival matrix; accessibility of warnings themselves.
