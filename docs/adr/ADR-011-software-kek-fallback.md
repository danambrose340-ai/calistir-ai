# ADR-011 — Software KEK fallback is explicit, never silent

Status: Accepted (phase 1)
Date: 2026-12-11

## Context

StrongBox is not universal; some devices fail attestation or lack a TEE-backed
keystore. Refusing to run is worse than running with a weaker KEK, as long as
the operator can see which tier is live.

## Decision

`KeyProvider.provision()` prefers StrongBox, falls back to TEE on
`StrongBoxUnavailableException`, and reports the actual tier on the returned
handle. `SoftwareKeyProvider` (Argon2id, 256 MiB) is the fallback when no
keystore exists and is used by JVM tests. The leak report shows the live tier
and attestation state.

## Consequences

- The invariant holds in all tiers; only the attack cost changes.
- A SOFTWARE tier is visible in the leak report, never assumed away.
- Argon2id parameters live in one place and are asserted by a test.

## Rejected

- Refuse to start without StrongBox: locks out mid-range phones.
- Silently use software: operator cannot judge exposure.
