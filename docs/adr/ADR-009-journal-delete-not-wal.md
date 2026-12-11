# ADR-009 — SQLCipher journal_mode=DELETE, no WAL

Status: Accepted (phase 1)
Date: 2026-12-11

## Context

WAL improves write concurrency but leaves a `-wal` file that lives longer and
is checkpointed by heuristics. Every extra live file is another surface to
reason about during burn and forensic sweep. SQLCipher encrypts the journal
and WAL under the same key, so neither leaks plaintext, but burn must still
prove the bytes are gone.

## Decision

`PRAGMA journal_mode = DELETE;` and `synchronous = FULL`. The rollback journal
is encrypted, short-lived and deleted on commit. `burn()` runs
`secure_delete=ON`, `VACUUM`, `wal_checkpoint(TRUNCATE)` and then deletes the
database plus every sibling name.

## Consequences

- Write throughput is lower; the workload is a solo operator, not a fleet.
- `-wal` and `-shm` normally do not exist; the purge list still names them.
- The sweep test asserts `journal_mode = delete` and that no plaintext marker
  is findable in db or journal bytes.
- Revisit only with a benchmark showing a user-visible stall.

## Rejected

- WAL: longer-lived side files, checkpoint timing to reason about.
- `MEMORY` journal: crashes lose committed transactions.
