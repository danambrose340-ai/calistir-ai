# Phase 5 checklist

| ID | Requirement | Evidence |
|---|---|---|
| A-01 | Products, variants, per-variant floors | CatalogRepository.SEED, variant model |
| A-02 | Seed vocabulary incl. xans footballs 0.5 / bars 2 | MigrationTest seed test |
| A-03 | Tenant can reassign or disable aliases | CatalogRepository.reassign/setAliasDisabled |
| A-04 | Ledger buckets on-hand, reserved, free | LedgerBook |
| A-05 | Free never negative under fuzz | LedgerBookTest 5 000-op fuzz |
| A-06 | Alias collision surfaces to the deck | OrderParserTest ambiguous |
| A-07 | Threads/messages keyed by HMAC blind index | ThreadRepository, BlindIndexerTest |
| A-08 | Multi-item parsing | OrderParserTest |
| G-01 | Append-only ledger, recomputed balance | LedgerRepository |
| G-02 | Reservation release | LedgerBookTest |
| G-03 | P&L rollup source | revenueCents |
| G-04 | Day-start amount | tenant_settings key `day.start` (wired phase 6/8) |
| G-05 | Migrations under encryption | Migrator inside SqlCipherStore, MigrationTest |
| G-06 | Schema version guard | MigrationTest newer-schema |
| G-07 | Rollback on failure | MigrationTest rollback |
| G-08 | No raw number column | MigrationTest schema |
