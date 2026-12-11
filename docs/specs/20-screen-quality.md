# Screen quality contract

Every route is a real, operable console screen. The decoy screen and the
component gallery are the visual reference. Match their density, hard edges and
micro-label discipline. No placeholder copy, no lorem ipsum, no icon fonts.

## Law

- Compose only. One `BaseScreen` per screen. No Material import (`androidx.compose.material3.*`)
  in app or feature code. `Text` only inside :design:components; screens use
  `BodyText`, `MetaText`, `MicroLabel`, `NumeralText`, `DisplayValue`.
- No raw dp, sp, hex, ms or radius. Every dimension is `tokens.metrics.*`;
  `2.dp` and `4.dp` are the only allowed literals. Every colour is `tokens.colors.*`.
- Layout: 8 dp grid, 16 dp gutter, one primary action in the bottom third.
- `@Immutable` state data class per screen; sample data is the default. A
  screen must render without arguments.
- Samples use the glossary vocabulary: fetty/pills/xans/coke/meth, tenth/point/
  tab/bar, Kadıköy/Moda, tiers A/B, Euro amounts.
- Copy: micro labels UPPERCASE, state words plain ("LIVE", "HELD", "3 LEFT"),
  body copy short. Nothing screams placeholder.
- Every screen: empty, loading and error branches reachable from content via
  `StateBody`/state params, but the default is rich content.
- A11y: `contentDescription` on every interactive node; `IconAction` supplies
  its own. Tabular numerals everywhere a number appears.

## Components you may call

`BodyText`, `MetaText`, `MicroLabel`, `NumeralText`, `DisplayValue`, `Panel`,
`BracketFrame`, `SheetFrame`, `DialogFrame`, `ListRow`, `KeyValueRow`,
`SectionRule`, `Chip`, `Badge`, `SeverityTag`, `PrimaryAction`,
`SecondaryAction`, `GhostAction`, `DangerAction`, `IconAction`, `ToggleRow`,
`SliderRow`, `FieldText`, `SegmentedControl`, `ActionBar`, `EmptyState`,
`LoadingState`, `ErrorState`, `OfflineState`, `PermissionState`,
`SegmentedCountdown`, `KeypadGrid`, `ChromeRail`, `MapField`, `MeterBar`,
`hardShadow`, `cornerBrackets`, `bloom`, `dp`, `sp`, `em`.

`BaseScreen(title, status, statusSeverity, onBack, action) { ... }` is the
scaffold. `status` is a plain state word. Content is `LazyColumn` with
`verticalArrangement = Arrangement.spacedBy(tokens.metrics.space8)`.

## Build

`JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :feature:<module>:compileDebugKotlin`
must pass, and `python3 scripts/detoken_lint.py`, `python3 scripts/material_lint.py`,
`python3 scripts/radius_lint.py` must print OK.

## Anti-slop

- No two identical screens. Every screen's hero module is specific to it.
- Group with hairline rules and panels; never a run of five equal rows.
- Numbers large and tabular; labels small and quiet. One action gets action ink.
- Use motion ink only for "moving/free", amber for the action, crimson only for
  alarm/conflict. Never three alarm accents on one screen.
- Cap a content column at the readable width and centre it on wide phones.
