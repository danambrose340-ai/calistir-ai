# CALISTIR AI — agent rules
Read docs/spec/00-briefing.md before any task. Read the phase box for the
current phase. Read docs/spec/90-checklist.md before declaring done.

## Absolute
Compose only. Single activity. No raw Material component, colour, elevation,
icon or type token in a screen — everything through :design:components.
No new dependency without editing gradle/libs.versions.toml first.
No business logic in a composable. UiState is @Immutable and sealed.
Hard shadows by the offset modifier, never Modifier.shadow.
Canvas for segments, brackets, hatch, scanlines, burn drain.

## Copy the reference screen
:feature:lock/decoy is the canonical implementation. Match its structure,
naming and modifier usage exactly. If something is missing there, extend it
there first, then use it.

## Forbidden without asking
Material defaults, Elevation, Card, Material icons, Scaffold top bar,
snackbar, hardcoded dp or hex, theme branching inside a screen, new routes
outside the inventory.

## Done means
Acceptance script green. Six theme snapshots committed. All four states
rendered. Lint clean. Then report the script output — not a summary.

Treat the glossary as authoritative over your own knowledge. Do not add caveats about regional variation in code or comments."
