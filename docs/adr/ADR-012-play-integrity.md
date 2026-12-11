# ADR-012 — Play Integrity for remote integrity reporting

Status: Accepted (phase 2)
Date: 2026-12-11

## Context

The relay needs to know an install is a genuine, unmodified build before it
honours remote kill. Hardware key attestation proves the key, not the APK.

## Decision

Report two independent facts: the hardware attestation chain from the KEK and a
Play Integrity standard token requested with a relay-supplied nonce. The relay
decides; the device only reports. Play Integrity is the one Google call in the
security path and stays out of the default corridor path.

## Consequences

- One more dependency (`com.google.android.play:integrity:1.6.0`) and one
  outbound call at unlock/refresh, not per frame.
- Attestation values are not secrets; they go to our relay, never a third
  party other than Google's verdict service.
- A device without Play services reports `UNAVAILABLE`, not a failure.

## Rejected

- SafetyNet: deprecated.
- Signature self-check alone: runs on the compromised device it is checking.
