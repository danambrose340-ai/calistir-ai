```
CALISTIR AI — REMAINING WORK SPECIFICATION (everything after Phase 1)
Reference document. Slice it into your own phases. It states WHAT must exist
and in what order; you choose the phase boundaries.

=== HOW TO SLICE ===
Group by dependency, not by convenience. A phase is closed when its exit
criteria pass and its checklist IDs are ticked with evidence. Never open a
phase whose dependencies are ungreen. Keep phases under ~15 agent-days; split
by module, never mid-contract. Contract work always precedes its consumers.
Every phase appends scripts/acceptance/phase-N.sh and must leave CI green.

=== DEPENDENCY SPINE ===
Frontend architecture -> design system -> shell/nav -> data layer -> WIRE map
-> mode engine -> reply -> arrival -> place/corridor -> overlay -> anti-
forensics -> adapters -> tenancy -> hardening -> ship.
Allowed overlap once contracts exist: data layer, anti-forensics, adapters,
tenancy. WIRE must land before the mode engine (promises reference corridor
state). Design system must land before any screen.

=== 1. FRONTEND ARCHITECTURE (blocks all UI) ===
Stack law: Jetpack Compose only, single activity, edge-to-edge, system bars
styled per theme. Material 3 as base only — no raw Material component,
colour, elevation, icon or type token may reach a screen. All rendering goes
through :design:components.

State law: unidirectional. One ViewModel per screen exposing one immutable
UiState sealed type via StateFlow, collected with collectAsStateWithLifecycle.
One-shot effects over a Channel. No business logic in composables. No
ViewModel-to-ViewModel calls, contracts only. @Immutable on every state and
list item, stable keys everywhere.

Component API law: explicit state parameter plus lambdas, no state-hiding
defaults, slot APIs, @Preview for all six themes, no navigation owned by a
component.

Layout law: 8 dp grid, 16 dp gutter, safe-area insets, one primary action per
screen in the bottom third, no nested scrolling on operational screens, tabular
numerals always, every screen declares empty/loading/error.

Rendering law: hard shadows by custom offset modifier, never Modifier.shadow.
graphicsLayer for animation. Canvas for segments, brackets, hatch, scanlines,
burn drain. Scanlines are one Canvas layer at 4%, off under reduce-motion and
MONO. Bloom is a radial gradient, capped 12% on readable text.

Theme plumbing: CALISTIRTheme provides tokens via CompositionLocal from
persisted theme. Switch is a DataStore write plus recomposition, no activity
recreate. No screen reads theme directly.

Type: two FontFamily resources, tnum on all mono, dynamic type for body only.

A11y: semantics and contentDescription on every interactive node, explicit
traversalIndex, enforced minimum target, a11y checks in CI.

Perf: no lambda allocation in hot lists, LazyColumn with keys, deferred reads.

Forbidden: Material defaults, Elevation, Material Card, Material icons,
Scaffold top bar, Material snackbar, hardcoded dimensions or colours, screen
level theme branching.
Exit: one reference screen through the whole layer in six themes, zero raw
Material, planted Material colour fails review. IDs N-12, N-16, N-17,
O-01..O-03, O-08.

=== 2. SCREEN INVENTORY (30, fixed) ===
AUTH lock-calculator, pin-pad, step-up, backoff, decoy-unlock,
recovery-phrase, burn-confirm, burn-drill
CORE home-deck, deck-card-expanded, thread-view, reply-composer, contacts,
contact-detail, tier-edit, vehicle-capture, mode-dial, status-banner
LEDGER ledger-sheet, day-start, pnl-summary
ARRIVAL arrival-board, arrival-card, slot-conflict
CORRIDOR corridor-setup, corridor-brief, trip-hud, trip-summary
MAP map-wire, map-atlas, place-picker, place-rating
SECURITY leak-report, drift-alert, attestation-export
TENANT onboarding-wizard x6, tenant-profile, license-account, theme-picker,
settings-root, settings-notifications, settings-urgency,
settings-redaction, settings-retention, settings-map, diagnostics-export
STATES empty, loading, error, offline, permission-denied
Every screen ships six theme snapshots and all four states before its phase
closes.

=== 3. LOCK AND CREDENTIALS ===
State machine: LOCKED, BIOMETRIC_PROMPT, PIN_PAD, BACKOFF, REAL, DECOY,
STEP_UP, BURN. Screen-off always locks. Background over 15 s locks. Manual
lock control. 15 s grace window that keeps the overlay redacted.
BIOMETRIC_STRONG only, Class 2 falls to PIN. Optional BIOMETRIC_AND_PIN
step-up. 5 wrong starts 30 s doubling backoff, 10 wrong offers burn.
Dismissing locks. Three credentials: real, decoy, duress. Biometric opens last
active volume. Prompt accessibility, TalkBack failure announcements, focus
order on the pad, labels for all three credentials. Key attestation and Play
Integrity reported to relay.
Exit: all credentials per spec, enrollment invalidation forces PIN, backoff
verified on device. IDs C-01..C-14.

=== 4. DESIGN SYSTEM ===
Six typed theme token sets: WIRE, ATLAS, HIGH_CONTRAST, DIM, MIAMI, MONO.
Two type families with tabular figures. 34 components, each with
idle/press/focus/disabled across all six themes. Motion 120-180 ms mechanical,
steps for ticks, reduce-motion path. Token, contrast and radius lint that fail
the build. 48 dp targets, 16 sp body floor, 7:1 body contrast, contrast matrix
per theme.
Exit: gallery renders all themes, planted violations fail the build, matrix
signed off. IDs N-01..N-17, O-01..O-09.

=== 5. SHELL, NAVIGATION, SCAFFOLDS, DECOY, BOOT ===
Typed route table for all 30 screens, compile-checked, no string literals at
call sites. One scaffold instance per route on the base scaffold. Every route
exists as a stub bound to a real UiState with all four states. Deep link stubs.
Predictive back. Chrome rail with six variants. Global status banner.
Foreground service skeleton typed location and dataSync. Permission flows for
notifications, overlay, battery exemption, full-screen intent. Lock
interstitial on every entry. Decoy calculator fully working on an independent
key tree with plausible history and real arithmetic; unlock gesture hidden
inside it. 400 ms hard-cut boot, skipped under reduce-motion. Cold-start
harness as a CI gate at 900 ms plus per-route first frame, recorded per theme.
Exit: all 30 routes navigate and survive process death, all stubs render four
states in six themes, decoy survives a 5-minute poke, boot enforced. IDs
N-16, N-17, O-08, C-12..C-14, R-01.

=== 6. DATA LAYER ===
Products with aliases and per-variant floors. Seed: fetty fet/pow/powder;
pills blues/berries; xans footballs 0.5 / bars 2; coke white girl/blow; meth
clear/windows/dope. Tenant may reassign or disable any alias. Ledger buckets
on-hand, reserved, free. Contacts, tiers, threads, messages, HMAC blind index
on numbers. Multi-item order parsing with ambiguity to deck. Reservations, P&L,
day-start. Encrypted migrations.
Exit: free never negative under fuzz, alias collision surfaces to deck.
IDs A-01..A-05, G-01..G-08.

=== 7. WIRE MAP (default) ===
MapLibre GL over per-city Protomaps PMTiles, Wi-Fi download by city, quarterly
refresh path, ODbL attribution locked into the style. Ink ground, black water,
three-grey road ramp by class, dashed rail, buildings only above z17, three
labels max. View-based overlay: corridor polyline, 8% buffer, route, 400/120 m
rings, quiet hatch, hollow candidates. Target-lock brackets with single pulse.
ETA chips with 1 px leaders and collision avoidance. Frame budget, low-zoom
clustering, redraw throttle, thermal guard. Encrypted cache, pre-cache on GO,
bare-line sketch on cache miss.
Exit: 55 fps median with 12 stops, zero network during navigation, airplane
trip holds the HUD. IDs L-01..L-22.

=== 8. ATLAS MAP (optional fallback) ===
Restricted key, 70% billing alert, muted JSON style, HUD parity at reduced
fidelity, "uses Google" and "no offline" notices, swap test both directions
with no state loss, no screen references the concrete renderer.
IDs M-01..M-08.

=== 9. MODE ENGINE ===
Six states, inference from speed/dwell/activity, manual dial, transition
logging, never auto-MOBILE while asleep. Per-state promise envelope. Thread
re-open on every transition. Transition fuzz.
Exit: no promise possible outside the envelope. IDs A-06..A-10.

=== 10. REPLY ENGINE ===
Intent classifier covering greeting, price, quantity, proximity, distance,
haggling, flake, confirm. On-device fine-tune on sent history. Per-customer
codebook built from that customer's own words; CLEAR, STREET, PARANOID.
A-list auto-send, B-list draft, unknown hold. Envelope-clamped generation.
Below-floor haggling escalates.
Exit: blind A/B beats baseline, PARANOID emits no quantity or time.
IDs H-01..H-10.

=== 11. ARRIVAL ENGINE ===
ETA ladder: live location share, parsed stated ETA, 400 m and 120 m geofences.
Never fabricate a countdown. Graded acknowledgement: strong (tap, quick action,
overlay expand), soft (unlock within 30 s, movement), not-ack (swipe). Soft
pauses but does not cancel; strong stops dead. Chill, Standard, Pushy profiles,
one NotificationChannel per rung, full-screen intent permission in onboarding,
DND bypass. Impatience tiers 1/2/3 compress the interval, 90 s cap, 10 min
decay, trigger message logged on the card. Board with slotting, collision
warning, arrival cap, auto-clear.
Exit: unacked reaches full-screen and stops on ack, unknown renders as unknown.
IDs I-01..I-17.

=== 12. PLACE RESOLVER AND CORRIDOR ===
Weighted scorer with hard gates open-now and detour cap. Decay-weighted
operator tags. Corridor scan, trip brief, soft holds that do not reserve before
T-10. Direction-aware detour, A-list 15 min, unknown 5 min. Ad-hoc insertion,
reorder respecting windows, over-cap prompt. End of trip releases and
reconciles with P&L.
Exit: soft holds never reserve early, over-cap never hijacks. IDs J-01..J-07,
K-01..K-07.

=== 13. OVERLAY AND HANDOFF ===
Draggable SYSTEM_ALERT_WINDOW pill. Collapsed next stop and ETA. Expanded
contact, amount, place, vehicle, plate, agreed time, accept, counter, done.
Redaction honoured. Nav intent and waypoints; in-app follow mode is primary on
WIRE. Lock grace survives navigation.
Exit: 30 minutes over navigation without lock-out and inside battery budget.
IDs C-07, O-05.

=== 14. ANTI-FORENSICS ===
Two-factor burn with 10 s window, shred keys first, fresh DB, full purge list
including notification history and clipboard. Duress PIN. 72 h dead-man. Opaque
remote kill. Root, Frida, emulator and debugger detection, signature
self-check, repackaged APK refuses. Daily drift hash over six settings. Leak
report card, drill harness, signed attestation export. USB guard locks and
arms burn.
Exit: burn leaves nothing decryptable in under 4 s, drill end-to-end, drift
fires on all six, decoy survives a determined read. IDs F-01..F-16.

=== 15. ADAPTERS ===
SMS via RoleManager, WhatsApp via Baileys with watchdog, Messenger Page webhook
plus DM bridge, Telegram Bot API, Signal via signal-cli. All implement
MessageSource with capability flags. Death alerts within 60 s, adapter death
never crashes core, SMS fallback offered, channel security mark per thread.
IDs P-01..P-10.

=== 16. TENANCY AND LICENSING ===
Tenant profile schema with brand, currency, units, price list, slang pack,
tiers, caps, cadence, burn phrases, seed places. Three presets: flower, powder,
pills. 3-minute onboarding with prerequisite gate. Stripe, install binding,
14-day offline grace, read-only lapse with data intact. Remote config push.
Self-update and Play internal track.
Exit: first sale under 5 minutes, per-install key isolation proven.
IDs Q-01..Q-11.

=== 17. HARDENING ===
Startup, memory, battery, thermal. Samsung, Xiaomi and Pixel Doze matrix and
whitelist flows. Device matrix across themes and widths. External review of
crypto, burn and keys. Airplane, dead battery, killed service, clock skew.
Full TalkBack pass. Privacy: no analytics in the tree, no third-party call
during WIRE navigation, relay stores no IP or timestamps, retention counter
zero, certificate pinning, Tor or proxy option, EXIF stripped.
Exit: zero P1s, under 4%/hr navigating, every failure degrades with a readable
message. IDs R-01..R-07, S-01..S-09, O-04, T-01..T-08, U-04..U-08.

=== 18. SHIP ===
Tenant manual, claims matrix (stops / does not stop), burn drill guide,
encrypted diagnostics export, known issues, signing keys offline or hardware,
ODbL attribution and basemap versioning on the release checklist, seed places
per launch city, three tenants onboarded and drilled supervised.
Exit: checklist complete, claims matrix published. IDs V-01..V-10.

=== GLOBAL DEFINITION OF DONE (every phase) ===
Clean build. Six theme snapshots and 320-480 dp matrix on every screen.
Contrast and token lint pass. Unit and integration green. No plaintext surface
regression. Security sign-off where keys, storage or network are touched. ADR
for every deviation. Acceptance script green. Artifact demoed.

=== RISK REGISTER ===
Basemap staleness -> quarterly refresh, "map may lag" notice.
PMTiles size -> per-city bundles, Wi-Fi only, sketch degradation.
Google key leakage -> restriction to package plus SHA-1, 70% billing alert.
WhatsApp bridge breakage -> isolation, watchdog, SMS fallback.
Foreground service policy -> justify in listing, test both service types.
Battery drain -> thermal guard, throttle, user-facing budget meter.
Neon themes hurt legibility -> Plain and High Contrast one tap away.
Scope -> shared intel already cut; next cut is Signal then Telegram.
```
