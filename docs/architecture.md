# Architecture and module graph

Law: `build.gradle.kts` `allowedEdges` is normative; `checkModuleGraph` fails
the build on any other edge. This table mirrors it for humans (ADR-006).

| Module | May depend on |
|---|---|
| `core:common` | — (zeroing, clock, result types) |
| `core:model` | `core:common` |
| `core:crypto` | `core:common`, `core:model` |
| `core:storage` | `core:common`, `core:model`, `core:crypto` |
| `design:tokens` | `core:model` (theme ids only) |
| `design:themes` | `design:tokens` |
| `design:components` | `design:tokens`, `design:themes` |
| `engine:mode` | `core:common`, `core:model` |
| `engine:reply` | core, `engine:mode` |
| `engine:place` | core, `engine:mode` |
| `engine:route` | core, `engine:place`, `engine:mode` |
| `engine:arrival` | core |
| `feature:lock` | core, `core:crypto`, `core:storage`, `relay:contract`, design |
| `feature:deck` | core, `engine:reply`, design |
| `feature:ledger` | core, `core:storage`, design |
| `feature:arrival` | core, `engine:arrival`, design |
| `feature:corridor` | core, `engine:route`, design |
| `feature:map` | core, `engine:route`, design |
| `feature:settings` | core, storage, crypto, `relay:contract`, design |
| `feature:onboarding` | core, `billing`, design |
| `feature:leakreport` | core, storage, crypto, design |
| `adapter:*` | core only |
| `relay:contract` | core |
| `billing` | core, `relay:contract` |
| `test:fixtures` | core |
| `test:screenshot` | design, `core:model`, `app`, `feature:lock` |
| `app` | everything |

## Layers

1. **kernel** — common, model: no Android APIs, pure Kotlin, JVM-tested.
2. **vault** — crypto, storage: the only modules allowed to hold key and page
   bytes. Zero UI imports.
3. **engines** — mode, reply, place, route, arrival: deterministic, injectable
   clock, no I/O.
4. **rendering and language** — design:*: tokens, themes, components.
5. **features** — Compose screens; state in ViewModels, no persistence.
6. **edges** — adapters, relay, billing: the only network/OS surfaces.
7. **app** — wiring, permissions, services.

## Contracts (phase 0, stubs in place)

| Contract | Module | Implementations |
|---|---|---|
| `MessageSource` | `core:model` | one per `adapter:*` |
| `ModePolicy` | `core:model` | `TableModePolicy` |
| `PlaceScorer` | `core:model` | `BaselinePlaceScorer` |
| `ArrivalTracker` | `core:model` | in-memory tracker |
| `MapRenderer` | `core:model` | `StubWireRenderer`, `StubAtlasRenderer` |
| `KeyProvider` | `core:crypto` | placeholder → keystore/Rust |
| `ThemeProvider` | `design:tokens` | `InMemoryThemeProvider` |
| `LicenseGate` | `relay:contract` | `InMemoryLicenseGate` → Stripe |

## Data flow

channel → `MessageSource` → normalise → vault (SQLCipher) → deck → mode
envelope → reply draft → operator approval → `MessageSource.send`. Map and
corridor read engine output through `MapRenderer`; nothing above the renderer
knows WIRE from ATLAS.
