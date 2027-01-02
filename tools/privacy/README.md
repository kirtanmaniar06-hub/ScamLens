# Privacy audit (#21)

The workflow uses the PR base for the scanner, inventory script, tests and policy. Land the reviewed baseline first, then the workflow. Require owner review for changes to these files and the build logic. A runner executing PR build logic is not independent attestation.

## Runtime dependencies

Each entry pins one runtime module and version. Review upgrades against the resolved debug and release inventories. Never regenerate policy automatically from CI output.

- AndroidX Compose, Material, activity, lifecycle, saved state, core and UI support implement the Android shell. Compose test manifest, tooling, tooling data and the extra Material artifact are debug only.
- WorkManager schedules rule updates. Room, SQLite, startup, tracing, futures and concurrency support its scheduler and AndroidX runtime.
- Tink Android verifies signed rules. Gson, annotations, Kotlin runtime and coroutines support the runtime graph.
- No general network client or analytics SDK is approved. Coordinates do not prove artifact integrity or behavior.

## Verification

Run from the checkout root with JDK 17 and Gradle 8.11.1.

```sh
gradle -I tools/privacy/report.gradle :app:privacyInventory :app:processDebugManifest :app:processReleaseManifest :app:lint
python3 -B -m unittest discover -v tools/privacy
python3 -B tools/privacy/audit.py BASE_SHA
```

Replace BASE_SHA with the reviewed base commit. Check both merged manifests and app/build/privacy/*.txt. Fixtures run the CLI on a temporary repository and require a failing exit status for an injected permission and an analytics dependency. Credential checks cover common textual patterns on added lines only. Backup checks cover one source XML and the merged reference. Verify packaged resources and device transfer separately before release.

## Merged manifest decisions

WorkManager uses wake locks for scheduled work, network state for constraints and boot events for rescheduling. Network state does not grant INTERNET. AndroidX Core adds the application-scoped non-exported receiver permission. No SMS, Internet or notification access is granted here.

Only the launcher is unguarded in release. The job service requires BIND_JOB_SERVICE and the profile installer receiver requires DUMP. The Compose preview and test host are debug only. Manifest merging removes WorkManager diagnostics and the foreground service and permission. Review this decision before introducing any foreground workers.
