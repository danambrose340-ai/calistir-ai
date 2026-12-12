# Phase 2 — screen finish checklist

| ID | Requirement | Evidence |
|---|---|---|
| UI-01 | All 56 inventory routes render real content; no StubScreen on a route | `RouteContent.kt`, route snapshots |
| UI-02 | Every screen goes through one scaffold with header, status word and back slot | per-module `BaseScreen.kt` |
| UI-03 | No Material import and no raw hex/dp/sp/radius in any screen | `material_lint.py`, `detoken_lint.py`, `radius_lint.py` |
| UI-04 | Decoy, lock pad, step-up, backoff, switch, recovery, burn and drill screens exist | `feature/lock/.../auth/AuthScreens.kt`, shots |
| UI-05 | Deck, expanded card, thread, reply, contacts, tier, vehicle, mode and banner screens exist | `feature/deck/...`, shots |
| UI-06 | Ledger sheet, day start and P&L exist; day start counts optimistically | `feature/ledger/...`, shots |
| UI-07 | Arrival board, unacked card, slot conflict exist; unacked countdown is segmented | `feature/arrival/...`, shots |
| UI-08 | Corridor setup/brief, trip HUD and summary exist; HUD owns the map majority | `feature/corridor/...`, shots |
| UI-09 | WIRE and ATLAS screens share one HUD; renderer swap row present | `feature/map/...`, shots |
| UI-10 | Candidate picker and place rating exist; gated candidate is disabled | `feature/map/screens/MapScreens.kt` |
| UI-11 | Leak report, drift alert and attestation export exist | `feature/leakreport/...`, shots |
| UI-12 | Tenant profile, license, theme picker, six settings pages and diagnostics exist | `feature/settings/...`, shots |
| UI-13 | Six-step onboarding with progress track and prerequisite copy exists | `feature/onboarding/...`, shots |
| UI-14 | Five inventory state routes render the four state components | `app/.../StateScreens.kt`, shots |
| UI-15 | `MapField` and `MeterBar` are the shared map and stock primitives, both theme-full | component previews, shots |
| UI-16 | Every route is captured in all six themes at 480 dp and WIRE at 320/480 | `ScreenMatrixTest`, `ThemeScreensTest`, 427 goldens |
| UI-17 | Contrast, token, radius, overflow and material lints pass | lint output |
| UI-18 | Tests, detekt and module graph pass | CI gate output |
