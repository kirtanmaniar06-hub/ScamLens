# Bootstrap before requiring privacy-audit

Land the checks and owner-reviewed policy before enabling the workflow in a follow-up commit. The workflow intentionally requires files from the PR base. Review changes to checks, workflows and policy separately with repository owner protection. A PR runner executing untrusted build logic is not an independent attestation.

Run Gradle with -I tools/privacy/report.gradle :app:privacyInventory :app:processDebugManifest :app:processReleaseManifest :app:lint. Review each coordinate in app/build/privacy/*.txt and the actual permissions, exports and services in merged manifests against the project's permission decisions. The initial empty lists reject everything except the launcher. Never copy a generated list into policy without review. WorkManager adds components and permissions requiring explicit approval. No sensitive access approved by this draft.

Run python3 -B -m unittest discover tools/privacy and python3 -B tools/privacy/audit.py BASE_SHA. Test a failing and corrected PR before configuring required checks. Scanner covers common textual credential patterns on changed lines, not binary history. Backup verification currently requires a single source XML and merged manifest reference. Test packaged resources and device transfer separately.
