# ScamLens Browser Extension Companion — Research Report
Date: 30 Dec 2026. Scope: Chrome/Edge/Firefox desktop + Android browsers with extensions. Stance: research options, no MVP lock. Vendor claims flagged.

## Executive verdict
A browser extension is ScamLens's best desktop surface and a credible Android *secondary* surface — but it cannot be the primary Android shield because Chrome for Android has no extensions and no announced plans to add them. Firefox for Android is the only mainstream, Mozilla-supported extension route on Android; Quetta/Vivaldi/Edge/Lemur run Chrome Web Store extensions with varying trust/compatibility. Kiwi Browser was archived Jan 2025, removed from Play, no security updates — do not recommend.

The extension's unique value vs Android app: it sees the page *before* the click/form/download, in DOM context — claim (page text/logo/chat) vs evidence (real domain, form action, download origin, QR payload, wallet approval) at the exact moment of harm. That is claim-vs-evidence in its purest form.

Costs are trivial: Chrome Web Store US$5 one-time, Edge free, Firefox AMO free. The real cost is permission trust: a useful anti-phishing extension wants broad host access, which is exactly the permission malicious extensions abuse. Design must be permission-tiered and provably local.

## 1. Platform reality

| Browser | Extensions | Store | Fee | Notes |
|---|---|---|---|---|
| Chrome desktop | MV3 only | Chrome Web Store | $5 one-time | No remotely hosted code; single purpose; broad host = slow review |
| Edge desktop | MV3, Chrome package mostly unchanged | Edge Add-ons | Free | Certification up to 7 business days |
| Firefox desktop | MV3 (event page, not service worker) + MV2 legacy | AMO | Free | Add-on ID + data_collection_permissions required since 3 Nov 2025; signing required |
| Chrome Android | None | — | — | No flag/workaround; Google reportedly no plans for phone Chrome |
| Firefox Android | AMO Android-compatible catalogue since 14 Dec 2023 | AMO | Free | Need gecko_android in manifest; no background service workers on Android |
| Quetta Android | Chrome Web Store + Edge Add-ons + .crx | — | Free browser | Chromium fork, closed source, small team; wide popups/background may break |
| Vivaldi Android | Chrome Web Store since 8.2 (Sep 2026, per secondary sources) | — | Free | Verify on device before claiming |
| Edge Android | Curated extension list | Edge | Free | Not full store |
| Kiwi | Discontinued Jan 2025 | Removed | — | Unmaintained, unsafe to recommend |

Sources: extensionwise Chrome fee guide; Microsoft Learn Edge registration (no fee); AMO guides (free, data collection); gHacks/MakeUseOf Firefox Android; Kiwi/Quetta roundups Dec 2026. Vivaldi/Edge Android details are secondary — device-verify.

## 2. What it can / cannot do

| Feature | Can? | Mechanism | Limit |
|---|---|---|---|
| Phishing/typosquat warning | Yes | URL parse, registrable domain, edit distance vs brand registry, DNR block known-bad | Zero-day lookalikes need heuristics; false positives on legit regional domains |
| Homoglyph/IDN | Yes | Punycode decode, UTS#39 skeleton, script-mix check | Browsers already punycode many; extension adds in-page link text vs href mismatch |
| Link text vs destination mismatch | Yes, unique | Content script compares anchor text/domain vs href, redirect/shortener expansion warning | Cannot expand shortener without fetching (privacy/tip-off) |
| Download APK/EXE warning | Yes | downloads API onCreated/onDeterminingFilename (Chrome/Edge; Firefox lacks onDeterminingFilename), filename/MIME/origin checks, double extension, document-claims-APK | Cannot scan file contents pre-download reliably; cannot block OS install; user can proceed |
| Credential/PIN/OTP form warning | Yes | Content script detects password/OTP/PIN fields + brand claim vs domain mismatch, form action cross-origin | Must never read/store field values; warn on focus/submit, not keylog |
| Fake support chat | Partial | DOM chat widget + domain/brand mismatch + asks OTP/PIN/remote-access keywords | TLS chat content only via DOM; scripted vs LLM indistinguishable; no Indian FIR baseline found earlier |
| Prompt-injection sanitizer | Partial, novel | Scan DOM for hidden text (display:none, white-on-white, tiny, offscreen, comments, meta, aria/alt, JSON-LD), invisible Unicode, instruction patterns; badge + copy-clean-text | Cannot sanitize other AI agents/cloud LLM; only warn + provide cleaned copy for user to paste |
| QR in page | Yes | Screenshot visible tab (activeTab) or image element, jsQR/ZXing decode, UPI/EMV parse, direction warning | Canvas taint/CORS, small/blurred QR; camera not needed |
| Crypto drainer approval | Partial | Inject provider listener? Wallet APIs via page; decode approve/permit/setApprovalForAll if exposed; warn unlimited approval | Competing with MetaMask/Blockaid/Pocket Universe; simulation needs RPC/server; signature requests may not be visible to extension |
| Bot/fake engagement signals | Weak | Heuristics: review text repetition, account age if in DOM, engagement bait patterns | Easily gamed, high FP, platform ToS; do not claim bot detection |
| Block known malicious domains | Yes | declarativeNetRequest static/dynamic rules | Rule caps below; no request body inspection |
| Inspect HTTPS content in transit | No | Content script DOM only | No MITM, no TLS interception — by design |
| Protect other apps (WhatsApp etc) | No | Browser only | Android app's job |
| Stop voluntary transfer | No | Warn/friction only | Same as app |

## 3. Architecture

### MV3 constraints
- Service worker ephemeral: terminated ~30s idle, globals lost, no DOM/localStorage. Persist state in chrome.storage; register listeners synchronously top-level.
- declarativeNetRequest replaces blocking webRequest: 30,000 guaranteed static rules (+300k shared pool), 50 enabled static rulesets, 30,000 dynamic (5,000 unsafe redirect/header), 1,000 regex. Rules run native, persist while worker asleep, extension never sees request content — privacy win, expressiveness loss.
- No remotely hosted code: all JS/WASM bundled; fetching JSON rule data allowed. Signed rule packs as data OK; downloaded code not.
- Offscreen document (Chrome 109+, one per extension) for WASM/ML/OCR/QR: full DOM, persists, correct place for transformers.js/ONNX. Firefox: event page instead; Android Firefox no service workers — test separately.
- Storage: local 10MB default (unlimitedStorage lifts), sync 100KB, session 10MB.

### Detection stack (local-first)
1. Deterministic URL/domain engine: canonicalize, registrable domain (public suffix), punycode/skeleton, brand registry (India: .bank.in, .gov.in, NPCI, TRAI, major banks/UPI apps), typosquat edit distance, subdomain impersonation (sbi.secure-login.xyz), userinfo-@, IP host, shortener, newly-seen domain heuristic.
2. Local blocklist filter: Binary Fuse/XOR filter snapshot (FastFilter/xorfilter Apache-2.0) memory-mapped; ~10MB for 5M indicators at 16-bit (prior research estimate). DNR for top known-bad domains; filter for long tail checked in worker.
3. Hash-prefix reputation: Safe Browsing v5 hashes.search 4-byte prefix + OHTTP gateway hides IP; free non-commercial only. Commercial = Web Risk Lookup 100k free/mo then $0.50/1k; Update hash confirm $50/1k. Student non-SaaS project likely fits Safe Browsing non-commercial, but get terms checked if any revenue/donations. Never send full URL by default.
4. DOM claim extraction: title, logo alt/src, headings, form labels/actions, chat widget text, download buttons. Compare claimed brand vs registrable domain — PhishIntention idea (brand intention + credential-taking intention) without heavy vision model first.
5. Optional visual model later: screenshot + logo matching (Phishpedia/PhishIntention CC0) in offscreen doc. Real-world evaluation warning: visual models dropped to ~49-57% detection on APWG sample in 2025 robustness paper; ~1.5s/page in another benchmark. Use as supporting signal, never sole verdict.
6. On-device ML: transformers.js (Apache-2.0, 16.5k stars) + ONNX Runtime Web, quantized small encoder for page-text intent (urgency/authority/OTP demand, Hinglish). Bundle model in package (store size/review) or download as data? Model weights are data, but large download + integrity signing needed. WebGPU where available, WASM fallback. Cold start in offscreen doc, keep resident.
7. QR decode: jsQR (Apache-2.0) / ZXing-JS (Apache-2.0) on page images/screenshot; reuse Android UPI/EMV parser logic via shared TS core.

### Permission tiers (critical for trust + review)
- Tier 0 (install, no scary warning): activeTab + scripting + storage + contextMenus. User clicks ScamLens / right-click link → check page/link/QR. Zero ambient access. This is the trust wedge.
- Tier 1 (opt-in): declarativeNetRequestWithHostAccess + optional host permissions per site category; downloads permission for APK/EXE warnings.
- Tier 2 (opt-in, explained): broad host <all_urls> content script for ambient badge. Slow store review, critical permission. Only after Tier 0 proves value; justify single purpose.
Never: cookies, history, tabs (broad), webRequest, debugger, nativeMessaging by default.

### Sync with Android app, no account
Options ranked: (1) QR pairing: extension shows QR with ephemeral public key + local IP/port or rendezvous code; phone scans, ECDH, AES-GCM, sync allowlist/safe-word/family contacts/rule version over LAN. Needs native helper or local server for extension to listen — extension alone cannot listen on LAN; phone can connect to extension via WebRTC data channel with manual/QR signalling (no server) — feasible, fiddly NAT. (2) Export/import encrypted file/QR chunks for settings/allowlist. (3) No sync v1: shared signed rule packs from same CDN, same verdict logic, independent allowlists. Recommend (3) first, (2) second, WebRTC pairing as research spike. Native messaging host = desktop program install, critical permission, skip.

### Stores
Chrome $5 one-time, 2SV, privacy practices tab, permission justifications, review days-weeks, broad host slows. Edge free, up to 7 business days. AMO free, signing, source code upload if bundled/minified, data_collection_permissions declaration (declare none if true), manual review possible 3 days-3 weeks per secondary guides. One codebase, three manifests (service_worker vs scripts, gecko id).

## 4. Existing tools / repos (verified 30 Dec 2026 via GitHub API where shown)

| Project | What to learn | Repo | Stars | License | Status |
|---|---|---|---|---|---|
| uBlock Origin | Filter engine, DNR migration | github.com/gorhill/uBlock | 70,658 | GPL-3.0 | Active 2026-12-29 |
| uBlock Origin Lite | MV3 DNR-native design | github.com/uBlockOrigin/uBOL-home | 4,234 | GPL-3.0 | Active |
| Privacy Badger | Heuristic tracker learning, EFF trust model | github.com/EFForg/privacybadger | 3,925 | NOASSERTION in API (check repo; historically GPLv3) | Active |
| MetaMask | Wallet guard UX, Blockaid alerts | github.com/MetaMask/metamask-extension | 13,313 | NOASSERTION (custom) | Active; simulation server-side per support docs |
| PhishIntention | Brand + credential intent | github.com/lindsey98/PhishIntention | 265 | CC0-1.0 | Research code, last push 2026-06 |
| Phishpedia | Logo visual matching | github.com/lindsey98/Phishpedia | 360 | CC0-1.0 | Research code |
| URLCheck (Android) | URL inspection UX, modules | github.com/TrianguloY/URLCheck | 2,206 | NOASSERTION (check; GPL family) | Active |
| PhishFort lists | Crypto phishing lists | github.com/phishfort/phishfort-lists | 106 | GPL-3.0 | Updated 2026-03 |
| urlvet | URL vetting | github.com/urlvet/urlvet | 107 | AGPL-3.0 | Active |
| transformers.js | In-browser ML | github.com/huggingface/transformers.js | 16,543 | Apache-2.0 | Active |
| jsQR / ZXing-JS | QR decode | github.com/cozmo/jsQR ; zxing-js/library | 4,059 / 2,955 | Apache-2.0 | Maintained |
| DOMPurify | Sanitizing untrusted HTML | github.com/cure53/DOMPurify | 17,619 | Apache-2.0 | Active |
| FastFilter xorfilter | Binary Fuse filters | github.com/FastFilter/xorfilter | 769 | Apache-2.0 | Active |
| chrome-extensions-samples | Official MV3 patterns | github.com/GoogleChrome/chrome-extensions-samples | 17,948 | Apache-2.0 | Active |
| web-ext | Firefox build/lint/run | github.com/mozilla/web-ext | 3,163 | MPL-2.0 | Active |
| OpenPhish public feed | Phishing feed | github.com/openphish/public_feed | 36 | None stated | Community feed, non-commercial terms — check |
| URLhaus | Malware URL feed | github.com/abusech/URLhaus | 77 | None stated | CC0/fair-use per prior research |

Closed/commercial, learn UX not code: Netcraft extension, Bitdefender TrafficLight, CheckPhish (Bolster), Pocket Universe, Blowfish (acquired Phantom), Blockaid (MetaMask partner), WalletGuard (ConsenSys), Web3 Antivirus, Stablock — no credible official GitHub repo found in search; treat efficacy claims as vendor marketing. SpoofGuard is old research (2006-era), no maintained repo found. Socket is supply-chain security, not wallet guard — earlier brief conflation, corrected.

GPL note: uBlock/PhishFort code reuse triggers GPL obligations; learn architecture, write own engine, or open-source ScamLens under GPL. CC0 PhishIntention/Phishpedia reusable with attribution courtesy.

## 5. Novel claim-vs-evidence extension features
1. **Link Truth Badge**: hover/right-click any link → anchor text claim vs real registrable domain, redirect chain type, shortener, punycode skeleton, brand mismatch. Inline icon only on mismatch.
2. **Form Guard**: password/OTP/PIN field focus on non-registry domain claiming bank/gov → interstitial sheet: claimed brand, actual domain, form action origin, 'bank will never ask UPI PIN here'. Never read values.
3. **Download Truth**: APK/EXE/MSI/ZIP download → origin domain vs claimed source, document-claims-APK contradiction, double extension, MOTW-style warning, hash + optional VirusTotal-style lookup only with consent (upload privacy warning).
4. **QR Truth in page**: decode every QR image on page, overlay direction: 'This QR pays ₹X to Y — page says receive/refund' contradiction in situ.
5. **Hidden Instruction Inspector**: badge count of hidden/invisible instruction-like text; Deep View shows rendered vs raw diff; 'Copy clean text for AI' strips hidden nodes, comments, meta, invisible Unicode — sanitizer for ChatGPT/Claude/Gemini paste and agentic browsing. Grounded: 2026 measurement 15.3k injections/11.7k pages, ~70% non-rendered, up to 8% model compliance small models plain text.
6. **Fake Support Detector**: chat widget + brand/domain mismatch + OTP/remote-access/payment demand in DOM → warning + official number from registry.
7. **Search Result Guard**: highlight fake customer-care numbers/ads in search results vs registry numbers (1600/1800/official), poisoned AI answer link checks.
8. **Approval Translator** (crypto, later): decode unlimited approve/permit in plain language before wallet popup; claim 'mint/airdrop' vs evidence 'unlimited spend approval'.
9. **Page Claim Card**: side panel Deep View mirroring Android: Claim / Evidence / Uncertainty, verdict tiers, safe next step, report to Chakshu/1930 guidance for India.
10. **Family Ask from browser**: share redacted evidence card (domain, screenshot crop, verdict) via link/QR to phone app — no account, user-initiated share only.

## 6. Risks
- Extension as attack surface: broad host + content script = credential harvesting capability if compromised/acquired. Dec 2024 supply-chain: compromised developer accounts pushed malicious updates; GitLab Feb 2025 cluster 16 extensions, 3.2M users. Mitigate: minimal permissions, optional tiers, 2SV/hardware keys, signed releases, reproducible builds, open source, no remote code, CSP, dependency pinning/SBOM, never sell/transfer listing without disclosure.
- Store rejection: excessive permissions (Purple Potassium), remote code (Blue Argon), single-purpose violation if feature sprawl — frame single purpose: 'warn when a web page's claims contradict evidence before you click, type, download or pay'.
- Performance: content script on every page + ML = jank/battery; lazy inject, idle callback, DNR native, ML only on suspicious pages/user click.
- False positives: legit regional/cooperative bank domains, new startups, URL shorteners in genuine SMS; allowlist + abstention + report-wrong flow without uploading page.
- Privacy: page content is sensitive (banking, health, mail). Local only, no analytics default, declare data collection none, network audit publishable.
- Android reach: most Indian users on Chrome Android get nothing from extension; Firefox/Quetta install friction. Extension complements, never replaces, Android app + share-to-check.

## 7. Recommended sequencing (options)
A. Tier 0 click-to-check extension (Chrome/Edge/Firefox desktop + Firefox Android): link/page/QR/form/download checks, no ambient access. Fast review, trust proof.
B. + DNR known-bad blocking + downloads guard opt-in.
C. + ambient badge broad-host opt-in + hidden-instruction inspector + search guard.
D. + visual logo model + crypto approval translator if users demand.
Shared TS core with Android: URL/domain/QR/UPI parsers, brand registry, verdict templates — one claim-evidence engine, two shells.

## Uncertainty flags
Vivaldi/Edge Android extension details secondary; store review times vary; Safe Browsing non-commercial interpretation for free student project needs terms check; visual phishing accuracy real-world weak; wallet approval visibility depends on wallet/provider; WebRTC LAN pairing unproven spike; Quetta trust/update cadence small-team risk.
