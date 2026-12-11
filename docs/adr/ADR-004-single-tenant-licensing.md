# ADR-004 — One tenant per install, licensed per install

Status: Accepted (phase 0)
Date: 2026-12-11

## Context

The app is sold by subscription to independent operators. Two models were on
the table: one app with profiles, or one install per tenant.

## Decision

1. One operator per install. No profile switching, no shared database.
2. Keys are per install: KEK, DEK and blind-index HMAC key never leave the
   device and are never derived from tenant identity.
3. Licensing is install-bound through Stripe with a 14-day offline grace.
   Lapse downgrades to read-only; data is never deleted for non-payment.
4. Tenant configuration (brand, currency, price list, slang, caps) is data
   under the same vault, pushed only as ciphertext.
5. Admin never holds tenant plaintext keys; a support export is an encrypted
   diagnostics bundle produced on the device.

## Consequences

- Cross-tenant leaks need a compromised device, not a compromised backend.
- The operator cannot run two price lists in one install; that is accepted.
- Reinstalling needs a licence re-bind and loses data unless exported.

## Rejected

- Multi-profile: complicates the lock state machine (which profile does a
  fingerprint open?) and the duress story.
- Server-held DEKs: admin compromise becomes tenant plaintext compromise.
