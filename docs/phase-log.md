# Phase log

One entry per phase: what landed, what was verified, what is deferred, ADRs.

## Phase 0 — repo, contracts, CI

Landed: monorepo skeleton for 31 modules, module-graph gate (ADR-006),
convention plugins, pinned toolchain (ADR-007), Rust workspace stub with
clippy, contract vocabulary + stubs + fakes in `:core:model`, MapRenderer swap
test, token/contrast/radius/secret/dependency lints, detekt, Roborazzi
six-theme × 320/480 dp matrix, CI with five required jobs, ADR-001…007,
acceptance script.

Verified:
- `./gradlew quality` green (`docs/evidence/quality.log`).
- Planted token violation, banned dependency and secret each fail their lint
  (`docs/evidence/planted-violations.log`).
- Screenshot baselines recorded and verified (`test/screenshot/src/test/screenshots`).
- Branch protection on `main` (U-03).
- Acceptance script green (see phase-0 checklist).

Deferred: real crypto (phase 1), real components gallery (phase 3), WIRE
renderer (phase 6).
