# Phase 3 checklist

## N — design law

| ID | Requirement | Evidence |
|---|---|---|
| N-01 | Six typed token sets, one per theme | design/tokens/tokens, TokenParityTest |
| N-02 | One grotesque display family + one mono, tabular numerals | TokenValues, NumeralText |
| N-03 | Mono uppercase wide-tracked micro-labels | MicroLabel |
| N-04 | 2 px radius only | radius_lint, RadiusLintTest |
| N-05 | Hard 4 px offset shadows only | Modifiers.hardShadow |
| N-06 | No Modifier.shadow / Material elevation | detoken lint + review |
| N-07 | 36 components exactly | ComponentInventoryTest |
| N-08 | Every component has four states | gallery + per-state screenshots |
| N-09 | Six theme previews per component | ComponentInventoryTest |
| N-10 | Motion 120–180 ms mechanical | MotionMetrics |
| N-11 | Countdown ticks are steps | SegmentedCountdown (no easing) |
| N-12 | Reduce-motion path | LocalReduceMotion, ScanlineLayer |
| N-13 | No emoji in UI | inventory test (labels) |
| N-14 | Colour role law: cyan motion, amber action, crimson alarm | contrast matrix roles |
| N-15 | Switch swaps tokens + renderer, never layout | CalistirTheme, ThemeProviderTest |
| N-16 | Theme picker is a DataStore write, no recreate | phase 4 wiring |
| N-17 | Component API: state + lambdas, no hidden state | source review, a11y test |

## O — accessibility and legs

| ID | Requirement | Evidence |
|---|---|---|
| O-01 | 48 dp targets | A11yTest |
| O-02 | 16 sp body floor | TokenMetricsDefaults, TokenParityTest |
| O-03 | 7:1 body contrast | contrast_lint, contrast-matrix.md |
| O-04 | Per-theme contrast matrix signed | docs/evidence/contrast-matrix.md |
| O-05 | Semantics/roles on interactive nodes | A11yTest |
| O-06 | Disabled keeps the target | A11yTest |
| O-07 | Planted token violation fails build | acceptance log |
| O-08 | Planted contrast violation fails build | acceptance log |
| O-09 | Planted radius violation fails build | acceptance log |
