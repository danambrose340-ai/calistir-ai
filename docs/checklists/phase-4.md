# Phase 4 checklist

| ID | Requirement | Evidence |
|---|---|---|
| R-01 | Cold-start gate at 900 ms | ColdStartTest (COLD_START_MS), device run |
| N-16 | Theme switch is a DataStore write, no recreate | ThemeStore, MainActivity |
| N-17 | Every route through one scaffold | BaseScreen, RouteTable |
| O-08 | Every route renders four states | StubScreen/StateBody, route tests |
| C-12 | Dismissing the lock overlay | LockGate |
| C-13 | Lock interstitial on entry | LockGate in MainActivity |
| C-14 | Screen-off locks while app open | LifecycleEventEffect(ON_STOP) |
| — | 56 routes, 51 types, all navigable | RouteInventoryTest |
| — | Decoy survives 600 random pokes | DecoyPokeTest |
| — | Boot hard-cuts at 400 ms, skipped on reduce-motion | BootGateTest |
| — | Permission intents + Settings fallbacks | PermissionRequestsTest |
| — | Foreground service skeletons typed | ForegroundServices, manifest |
| — | Predictive back + deep link stubs | manifest enableOnBackInvokedCallback, navDeepLink |
