# Offline rule releases

Only domain and sender header bindings are supported by schema 1. No executable content. Run the signer on an offline machine with the pinned dependency, an encrypted external Ed25519 PEM and a JSON list of objects with kind (domain or header), entity token and value. Use unique indicators and UTC epoch seconds.

    python tools/rules/sign.py /private/key.pem registry.json /private/out --key-id primary --version 2 --expires EPOCH_SECONDS

Review the three output files together. Never distribute the PEM. Android accepts the exact canonical manifest and registry bytes signed by an APK-pinned key. Use the raw 32-byte public key. Rotate trusted keys by APK update. Reinstalling drops stored high-water state. Expired or rejected data cannot supply positive evidence.

Release wiring remains disabled. A release Application implementing UpdateConfig must supply the approved GitHub release asset root, public keys and minimum version. Only after network permission and dependency review, declare INTERNET and call RuleWorker.schedule from app startup. Use RuleStore.active on a worker thread with the same noBackupFilesDir/rules root. A registry entry alone cannot establish an official match. No production URL, real keys or update traffic in this draft.
