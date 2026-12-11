# ADR-006 — Module graph is a compile-time gate

Status: Accepted (phase 0)
Date: 2026-12-11

## Context

Forty modules with free-form imports become a ball of mud; the security
boundary (crypto, storage) must not depend on UI.

## Decision

Allowed dependency edges live in `build.gradle.kts` (`allowedEdges`) and are
mirrored in `docs/architecture.md`. `checkModuleGraph` fails a build on an
undeclared edge. Rules of thumb:

- `core:common` depends on nothing; `core:model` only on `core:common`.
- engines depend on model/common (plus the engine they genuinely compose).
- features depend on engines and design, never on other features except the
  two documented exceptions (lock gate, map presenter).
- adapters depend only on model/common: a channel bug must not reach storage.
- `:app` is the only module allowed to see everything.

## Consequences

- A new edge is a two-line change and a reviewable diff.
- Circular feature dependencies are impossible without an ADR.

## Rejected

- Convention alone: unenforceable at 40 modules.
- Separate repositories per layer: Version skew and slow refactors.
