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

## Phase 1 — design system, shell, reference screen

Landed: six compiled token sets with JSON parity test, five draw primitives,
34 components with four states and six previews each, `CALISTIRTheme` +
DataStore theme store, single-activity shell with `FLAG_SECURE` and token
bars, `BaseScreen`, `UiState`, 56 typed routes with stubs and deep links,
decoy calculator with a real precedence evaluator and ViewModel, gallery and
decoy snapshots, material and shadow lints.

Verified: `scripts/acceptance/phase-1.sh` ACCEPTANCE PASS (23 checks incl.
five planted-violation negatives), `scripts/acceptance/phase-0.sh` still PASS,
`verifyRoborazziDebug` green over 306 gallery + 48 decoy baselines, full
module test sweep green, detekt and module graph clean.

Deferred: TalkBack device pass (no device attached; semantics labels and
traversal order are in place, unproven on hardware), remaining 55 screens,
predictive-back device verification. Escalated: `Theme.all` returns null when
read cross-module on Kotlin 2.3.0 — `design:tokens` uses a local order constant
instead; `core:model` untouched.

## Phase 1 — crypto, storage, plaintext surface

Landed: Rust crypto core wired through JNI (Argon2id 256 MiB/4/4, XChaCha20-
Poly1305, per-record wrap ADR-010), `CryptoEngine`, `KeyTree`, software KEK
(ADR-011), Android Keystore provider with StrongBox preference and auth/
enrollment invalidation, SQLCipher store with DELETE journal (ADR-009),
randomised filenames, hashed+sealed prefs, encrypted 24 h cache, session RAM
cache with wipe-on-lock, 23-row surface policy and audit, manifest baseline
(no backup, no autofill, no extraction, no native extraction), instrumented
SQLCipher and forensic-sweep tests.

Verified: unit suites for crypto/storage/lock/app green; `quality` green;
key-loss, rotation and burn drills green; sweep on device (see E-05).

Deferred: real chart rendering of the leak report, which lands with
`feature:leakreport` in a later phase.

## Phase 2 — lock, credentials, attestation

Landed: sealed unlock machine (8 states) with screen-off/grace/backoff/burn
laws, three Argon2id credentials with constant-time compare and collision
precedence, biometric capability gate (STRONG only), attestation + Play
Integrity reporting that never blocks (ADR-012), TalkBack labels, device
escalation test.

Verified: LockMachineTest (13 cases), PinCredentialStoreTest, security tests.
Instrumented escalation run pending emulator boot.

## Phase 3 — design system

Landed: 34 components with four states and six previews each, typed token
sets for all six themes, gallery composable, 322 screenshot goldens (component
matrix + six-theme gallery at 320/480), contrast matrix, inventory + a11y tests.

Verified: inventory 34/34, previews 6/6, a11y targets green, gallery verified.
Deferred: theme picker wiring (phase 4).

## Phase 4 — shell, decoy, boot

Landed: lock interstitial over the shell, 400 ms boot gate (skipped on
reduce-motion), foreground service skeletons with typed channels, permission
intents with Settings fallbacks, status banner, predictive back, per-route deep
link stubs, window surface applied at activity creation.

Verified: 56-route inventory navigation test, 600-poke decoy test, boot test,
permission tests, gallery snapshots.
Deferred: cold-start number needs the emulator run.

## Phase 5 — data layer

Landed: schema v1 under encryption with forward-only migrator and rollback,
products/variants/aliases with tenant overrides, HMAC blind-index contact and
thread repository, append-only ledger with recomputed balances, pure
LedgerBook (free never negative, 5 000-op fuzz), multi-item order parser with
collision-to-deck, revenue rollup, schema seed.

Verified: 20 storage tests, 9 parser tests.
Deferred: deck UI wiring and day-start UI (phase 8/6).

## Phase 6A — WIRE renderer

Landed: MapLibre renderer under the MapRenderer contract, overlay View
(corridor/buffer/rings/hatch/candidates/brackets/chips), style document
encoding the road ramp and label law, projection + lifecycle plumbing,
attribution through the host, frame-budget harness, geometry/collision tests.

Verified: 14 map tests, style law assertions.
Deferred: real city extract (first onboarding), renderer swap in UI (6B).

## Phase 6B — ATLAS renderer

Landed: Google renderer behind the contract, muted style, attribution plate,
key/notice documentation, factory swap test both directions.

Verified: factory + state replay tests.

## Phase 7 — mode engine

Landed: hysteresis inference (fast vehicle, asleep rule, dwell ladder), manual
hold with expiry, capped transition log, thread-reopen events, promise gate
with clamp/refuse and mode×promise fuzz.

Verified: 17 engine tests. Fixed a genuine cross-module init bug: sealed-type
`all` lists are now lazy, so companion init cannot observe null objects.

## Phase 8 — reply engine

Landed: ordered intent classifier with unknown-to-deck, codebook with three
cryptic levels, on-device voice bigrams/length habits, envelope gate before
routing, tier routing, below-floor escalation, blind A/B check.

Verified: 19 reply tests.

## Phase 9 — arrival engine

Landed: ETA ladder with unknown semantics, ack tracker (strong stop, soft
pause), impatience tiers with 90 s floor and 10 min decay, escalation ladder
on per-rung channels, board with slotting/collision/cap/auto-clear.

Verified: 15 tests.
Deferred: NotificationChannel wiring + full-screen intent are phase 11/15.

## Phase 10 — place resolver and corridor

Landed: weighted scorer with closed/cap/wrong-side gates, 14-day memory decay,
corridor brief, T-10 soft-hold promotion, tier caps, over-cap prompt, reorder,
end-trip release, brief header.

Verified: 14 tests.

## Phase 11 — overlay and handoff

Landed: overlay service with lifecycle owners, drag clamp, collapsed/expanded
pill, redaction default-on, accept/counter/done, waypoint handoff URI with
in-app primary policy.

Verified: 7 tests.
Deferred: the 30-minute battery soak needs a device.

## Phase 12 — anti-forensics

Landed: ordered burn sequence (keys first, fresh DB last, resilient to partial
failure), two-factor arming window, dead-man, MAC'd remote kill with replay
window, tamper classifier + signature pin, six-key drift hash, leak report
card.

Verified: 14 tests.

## Phase 13 — adapters

Landed: watchdog base (60 s death alert, contained crashes), five channel
adapters with injected transports, SMS role gate, registry with automatic SMS
fallback.

Verified: watchdog + fallback + role tests.

## Phase 14 — tenancy, licensing, admin

Landed: tenant schema with three presets, onboarding prerequisite gate, billing
client seam, offline grace gate (read-only lapse), signed config push, update
channel policy.

Verified: 10 tests.

## Phase 15 — hardening

Landed: failure-mode messages, battery budget + thermal guard, cert pins, EXIF
stripper, privacy check, 112 route snapshots, external-review and retention
notes.

Verified: 9 hardening tests, snapshots.

## Phase 16 — ship

Landed: tenant manual, claims matrix, burn drill, encrypted diagnostics export,
known issues, release checklist, seed places.


## Phase 2 — finish pass

Landed: filled primary with far shadow, painted/capped badge, one-line key
hints with uniform 48 dp rows, content-sized segmented control with hairline
dividers, centred chips/tags/states with single error copy, hairline/rule/
heavy border ladder replacing grid math, surface tones (flat/surface/raised/
sunken/action), bundled IBM Plex Mono/Sans with OFL + type specimen, centred
and labelled gallery, runtime text-bounds test, decoy recomposition (header,
right-aligned tnum readout, single error with alarm bloom, hold footnote,
mono history bottom-anchored, 432 dp cap).

Verified: `scripts/acceptance/phase-2.sh` ACCEPTANCE PASS, phase-1 and phase-0
gates still PASS, full test/detekt/module-graph green, seven lints green,
Roborazzi verify green over 306 gallery / 48 decoy / 6 specimen baselines.

Deferred: TalkBack device pass still unavailable (no device); motion tokens
exist but press/equals animation is a static-state pass only; a light theme
remains an ADR.

## Integration

Merged all phases to `main`; UI pass expanded the inventory to 36 components
(MeterBar, MapField) and added real state routes. Inventory test updated 36/36.
Device evidence: docs/evidence/device-runs.log (all instrumented suites green,
sweep clean, COLD_START_MS=1403 emulator, FRAME_MS=0.137).
## Phase 2 — finish pass

Landed: filled primary with far shadow, painted/capped badge, one-line key
hints with uniform 48 dp rows, content-sized segmented control with hairline
dividers, centred chips/tags/states with single error copy, hairline/rule/
heavy border ladder replacing grid math, surface tones (flat/surface/raised/
sunken/action), bundled IBM Plex Mono/Sans with OFL + type specimen, centred
and labelled gallery, runtime text-bounds test, decoy recomposition (header,
right-aligned tnum readout, single error with alarm bloom, hold footnote,
mono history bottom-anchored, 432 dp cap).

Verified: `scripts/acceptance/phase-2.sh` ACCEPTANCE PASS, phase-1 and phase-0
gates still PASS, full test/detekt/module-graph green, seven lints green,
Roborazzi verify green over 306 gallery / 48 decoy / 6 specimen baselines.

Deferred: TalkBack device pass still unavailable (no device); equals-flash
motion is still a static-state pass; strings are inline (no localisation).

Post-merge hardening: interaction-driven press/focus with a press-paint test,
2.0 font-scale and RTL matrix (and the layout fixes they exposed: rows grow,
hints stand down above 1.3x, history sheds lines), contrast lint now validates
textMuted/hud/ink-on-action, reduce-motion freezes loading/countdown, slider
gains setProgress and tap-to-seek, stub action cycles states, nav back stack
save/restore proven, MONO is now truly greyscale with severity glyphs.


## AAA wave (on top of phase 16)

Rebased onto main after the orchestrator advanced to phase 16; phase-16 design
conflicts resolved to this branch's newer state, play-maps deduped, inventory
reconciled at 37 (OfflineBanner + phase-16 MapField/MeterBar).

Landed: live press/focus from interaction with press-paint and focus-ring
tests; 2.0 font-scale and RTL matrix with layout fixes (growing rows, hint
stand-down, history shedding); contrast lint now checks textMuted/hud/ink on
action; reduce-motion freezes loading and countdown; slider setProgress and
tap-to-seek; decoy announcements/haptics/equals flash/error shift/brackets/rail
and a wide memory column; IBM Plex SemiBold + tracking/leading tokens; localised
state copy with a Spanish set; landscape shell rail; skeleton loading and
OfflineBanner; bitmap-contrast and layout-centring gates; first-frame budget;
400 ms hard-cut boot splash, adaptive icon, WindowSurface consolidation;
full-screen-intent API guard and location permissions.

Verified: scripts/acceptance/phase-2.sh ACCEPTANCE PASS, full test/detekt/
module-graph green, nine lints green (incl. bitmap contrast and layout), 333
gallery + 48 decoy + 6 specimen + screen-matrix baselines verified.

Unproven: TalkBack and predictive back still have no hardware run.
