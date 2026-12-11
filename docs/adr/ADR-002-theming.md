# ADR-002 — Six locked themes, tokens are the only styling surface

Status: Accepted (phase 0)
Date: 2026-12-11

## Context

The operator works in a car at night and in daylight; the same UI must be
readable in both, and the app must look like a tool, not a template. Theme
switching must not reflow the app under the user's thumb.

## Decision

1. Exactly six themes, locked: WIRE (default), ATLAS, HIGH_CONTRAST, DIM,
   MIAMI, MONO. A seventh theme is an ADR.
2. Style flows one way: `design:tokens` (values) → `design:themes`
   (`CalistirTheme`) → `design:components` → features. Features never import
   colour, radius, shadow, duration or font constants.
3. `.dp`, `.sp`, `.milliseconds` and `Color(0x…)` inside a feature or
   component is a lint failure (`scripts/detoken_lint.py`).
4. Switching a theme swaps tokens and the map renderer, never layout, never
   element order.
5. Tokens are data (`design/tokens/tokens/*.json`) validated by
   `scripts/contrast_lint.py`: body ≥ 7:1, dim text ≥ 4.5:1, action/alarm
   ≥ 3:1 against their own ground, all six files present.
6. 2 px radius, 4 px hard offset shadow, no blur, no spring, no emoji.

## Consequences

- A new visual idea costs a token file plus a component update, not a sweep.
- Lint, not review, blocks drift.
- The gallery under `test/screenshot` renders all six themes at 320–480 dp; a
  theme that only looks right at 411 dp fails CI.

## Rejected

- Material dynamic colour: six themes would collapse into six random palettes.
- Per-screen styling: unenforceable and drifts within a week.
- Runtime theming from the network: violates local-first.
