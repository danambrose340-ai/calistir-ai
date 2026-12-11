# ADR-010 — Per-record keys wrapped under the DEK

Status: Accepted (phase 1)
Date: 2026-12-11

## Context

One DEK for every row means a leaked record key compromises the database, and
rotation rewrites everything. We need cheap selective rewrap and a key shred
that makes old copies unreadable.

## Decision

Each record is sealed under a fresh random 32-byte record key (XChaCha20-
Poly1305, 24-byte nonce, record id as AAD). The record key is itself sealed
under the DEK with the same AAD and prepended:

`[0x01][wrappedKeyLen:2][wrappedKey][payload]`

AAD binds the record id and envelope version, so a swap between rows fails to
open.

## Consequences

- Rewrapping one record touches only that record.
- Two AEAD operations per write; acceptable on modern ARMv8 AES/ChaCha.
- The envelope adds 3 + 24 + 32 + 16 bytes per record. Fine for messages.
- Key shred can drop the DEK without rewriting rows.

## Rejected

- DEK directly on payloads: no selective rewrap, larger blast radius.
- Key derivation by HMAC(dek, id) only: no per-record nonce/key independence;
  kept as an auxiliary derivation, not the primary.
