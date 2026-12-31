# Permission and privacy checks in CI

Decision for [issue #21](https://github.com/kirtanmaniar06-hub/ScamLens/issues/21). Implementation and enforcement are pending. Build on the [Android skeleton](https://github.com/kirtanmaniar06-hub/ScamLens/pull/13) and [permission audit](https://github.com/kirtanmaniar06-hub/ScamLens/pull/31). The source skeleton currently requests no permissions and disables backup. Establish the initial approved baseline by reviewing actual merged outputs.

## Pull request workflow

1. Run a GitHub Actions job named `privacy-audit` on every pull request, including updates to stacked branches. Use a read-only token, pinned actions and a clean runner without signing credentials or production secrets. Never run contributor code in a privileged workflow.
2. Use Gradle to produce the merged debug and release manifests, resolved backup resources and runtime dependency graphs. No production signing key is needed. Run Android Lint alongside the dedicated Python checks.
3. Compare each variant against a reviewed JSON policy. Record the component or dependency, exact allowed scope, rationale and approval reference. Keep the baseline and checks under owner review. A PR cannot authorize its own new exception by editing the policy. Review policy changes separately against the trusted base.
4. Run a pinned secret scanner with redaction on the proposed changes. Report rule ID, variant, location, affected permission or dependency where safe, and remediation. Never print matched secret values, private samples or source excerpts containing user content.
5. Fail the job on violations, scanner errors, missing variants, malformed reports or unresolved dependencies. Re-run after fixes. Require the status check in repository rules before claiming merge enforcement. No repository settings change is included in this design.

## Checks and acceptance fixtures

| Check | What to inspect | Example that must fail |
|---|---|---|
| Permissions | Compare merged permission declarations, SDK-specific variants and package visibility against the approved feature scope | A library introduces READ_SMS or unrestricted package visibility |
| Exported components | Review activities, aliases, receivers, providers and services, including intent filters and binding permissions | An unapproved exported receiver or notification listener missing its binding guard |
| Backup | Check allowBackup and resolve applicable fullBackupContent and dataExtractionRules XML. Cover cloud and device transfer separately | A resource change includes private case data or an exclusion file cannot be resolved |
| Dependency graph | Review direct and transitive runtime dependencies, versions and local binaries for each variant | An unreviewed transitive library appears only in release |
| Analytics | Reject tracking SDKs and flagged analytics initializers in the merged app | An analytics provider enters through a library manifest |
| Networking | Require approval for networking SDKs and INTERNET independently of each other | A new HTTP SDK arrives without approval, even if INTERNET was already authorized |
| Secrets | Scan proposed file changes using synthetic fixtures in tests | A dummy scanner test credential is detected and its value is withheld from logs |

## Verification before closing #21

- Show a clean run for approved variants, including the expected launcher activity. Test approved service guards separately from requested permissions.
- Run each negative fixture independently. Also test a missing report, a failed scanner, a same-PR policy exception and a fix that restores a passing run.
- Confirm the check runs on pull request updates and that a failed check blocks a test merge under the intended repository rules. Retain sanitized results.
- Check real backup and device-transfer behavior, network traffic and consent flows separately before release. Static CI checks alone cannot establish zero data collection.
