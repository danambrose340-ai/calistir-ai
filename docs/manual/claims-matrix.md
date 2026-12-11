# Claims matrix

## What CALISTIR AI stops

- Plaintext at rest: SQLCipher + wrapped DEK, no backup, no analytics.
- Lock-screen and recents previews: FLAG_SECURE, no recents snapshot.
- Clipboard lingering: sensitive flag + 20 s wipe.
- A casual reader: decoy volume with a believable calculator and its own keys.
- A consented search of the app: nothing readable without the PIN.

## What it does not stop

- A compelled fingerprint on a warm device (use bipedal + PIN step-up).
- Carrier metadata (number, time, cell tower).
- A forensic-grade extraction of a *running unlocked* device.
- Google seeing the map view when ATLAS is selected.
- Stock exhaustion before the ledger is updated (approval deck guards, not law).
