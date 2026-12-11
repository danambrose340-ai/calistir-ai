# ADR-005 — Manual constructor injection, no DI framework

Status: Accepted (phase 0)
Date: 2026-12-11

## Context

The graph is small, fixed and security-sensitive: vault → engine → feature.
Hilt would add KSP, an annotation processor and generated components to every
build, and its module wiring is invisible in review. The lock path must be
auditable line by line.

## Decision

1. No Hilt, Koin or Dagger. Every dependency is a constructor parameter.
2. `:app` owns a single `AppGraph` object built in `CalistirApp`, created
   after unlock where the dependency needs plaintext (storage, engines) and
   before unlock where it does not (theme, licence, lock state machine).
3. ViewModels are created by feature-level factories that take the graph
   slice as an argument; nothing resolves from a static locator.
4. Test seams are constructor fakes (`OpenPlaintextAudit`,
   `SilentMessageSource`, `PassThroughKeyProvider`), not module replacement.
5. A dependency whose lifetime differs from the process (unlock session) is
   held in a `SessionScope` object with an explicit `close()` that zeroes.

## Consequences

- Compile-time graph errors; no runtime "missing binding" crashes.
- Adding a cross-cutting dep (clock, audit) touches constructors, which is the
  point: the blast radius is visible.
- Robolectric tests build the real slice they need with fakes.

## Rejected

- Hilt: KSP cost, generated code, opaque graph, marginal benefit at 31 modules.
- Service locator: hides edges and makes plaintext lifetime ambiguous.
