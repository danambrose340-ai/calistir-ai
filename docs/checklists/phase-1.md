# Phase 1 checklist

| ID | Requirement | Evidence |
|---|---|---|
| N-01 | Six locked token sets compile from the JSON law | `design/tokens/tokens/*.json`, `TokenParityTest` |
| N-02 | No colour, dp, sp, ms or radius literal outside `:design:tokens` | `detoken_lint.py`, `radius_lint.py` |
| N-03 | 2 px radius everywhere | `radius_lint.py` |
| N-04 | Hard shadow only, two token offsets, never `Modifier.shadow` | `radius_lint.py` shadow rule, `Modifier.hardShadow` |
| N-05 | Two font families, tnum on all mono | `TokenValues.kt`, `NumeralText` |
| N-06 | Dynamic type for body only | `BodyText` |
| N-07 | Five primitives: hardShadow, scanlines, cornerBrackets, bloom, SegmentedCountdown | `Modifiers.kt`, `SegmentedCountdown.kt` |
| N-08 | Primitive pixel proof | `PrimitivePixelsTest` |
| N-09 | 34 components, one per file, slot APIs, no navigation | `design/components/*.kt`, gallery |
| N-10 | Every component has idle/press/focus/disabled | `ControlState`, gallery shots |
| N-11 | Six previews per component | `*Previews.kt` |
| N-12 | 48 dp minimum enforced inside the modifier | `controlFrame`, `sizeTarget` |
| N-13 | Scanlines off under reduce-motion and on non-scanline themes | `ScanlineLayer`, `ThemeSpec.scanlines` |
| N-14 | Bloom capped at 12% | `TokenMetricsDefaults`, `Modifier.bloom` |
| N-15 | Theme switch is a DataStore write plus recomposition, no recreate | `ThemeStore`, `MainActivity` |
| N-16 | Theme plumbing through CompositionLocal, screens never read Theme | `CalistirTheme`, `LocalCalistirTokens` |
| N-17 | Gallery snapshot for every component, every theme, committed | `test/screenshot/src/test/screenshots/gallery` |
| O-01 | Single activity, edge-to-edge, `FLAG_SECURE`, bars from tokens | `MainActivity`, `SystemBars` |
| O-02 | `BaseScreen` owns insets, gutter, rail, brackets, scanlines, action slot | `app/scaffold/BaseScreen.kt` |
| O-03 | `UiState` sealed, `@Immutable`, four states on every route | `core/common/UiState.kt`, `StubScreen` |
| O-08 | 56 typed routes, compile-checked, deep link stubs, all navigable | `app/nav/Routes.kt`, `RouteTable.kt`, `routes` test |
| C-12 | Decoy is a real calculator with precedence and error states | `DecoyMath`, `DecoyMathTest` |
| C-13 | Decoy has independent key tree, memory, seeded history, no real-volume references | `DecoyViewModel`, `DecoyState` |
| C-14 | Unlock gesture hidden in decoy, 48 dp keys, TalkBack labels, both width rails | `KeyCell` hold gesture, `DecoyScreenTest`, semantics |

Acceptance: `scripts/acceptance/phase-1.sh`.
