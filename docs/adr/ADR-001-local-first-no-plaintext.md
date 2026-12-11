# ADR-001 — Local-first, no recoverable plaintext at rest

Status: Accepted (phase 0)
Date: 2026-12-11

## Context

The device is the trust boundary. Every candidate architecture was judged on a
single invariant: **there is no state in which recoverable plaintext exists
outside a live, unlocked session.** Threat model includes street snatch,
consent search, warrant + Cellebrite-class extraction, compelled biometrics,
cloud backup leak and OS surfaces.

## Decision

1. All persistence is SQLCipher with a per-install random DEK. The DEK is
   wrapped by a StrongBox KEK with `setUserAuthenticationRequired(true)` and
   `setInvalidatedByBiometricEnrollment(true)`.
2. No cloud sync, no Google backup, no analytics SDK, no third-party service in
   the default path.
3. Decrypted bytes live only in process memory while unlocked. Lock wipes the
   in-memory key cache and any plaintext buffers.
4. Media and map tiles are cached encrypted; caches are purgeable and never a
   source of truth.
5. The only outbound traffic is licensing and the custom relay, both
   ciphertext-only with opaque IDs.

## Consequences

- Cold start pays a KDF + unlock cost; it is bounded by the boot budget (phase 4).
- Debugging is harder: no plaintext SQLite browser without an unlock step.
- If the KEK is lost the data is lost; phase 1 runs key-loss drills, phase 12
  ships burn.
- Any future feature that needs server-side search, push previews or OS widgets
  must prove it does not reintroduce plaintext.

## Rejected

- Room + `EncryptedFile` per field: metadata (schema, row counts) leaks and
  field-level encryption scatters the nonce discipline.
- Cloud-first with a local cache: backup leak and subpoena-to-vendor both break
  the invariant.
- SQLCipher with a user PIN as the sole key: PIN entropy is too low without a
  KDF, and PIN changes would re-encrypt the DB.
