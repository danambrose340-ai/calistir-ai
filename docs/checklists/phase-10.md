# Phase 10 checklist

| ID | Requirement | Evidence |
|---|---|---|
| J-01 | Hard gate open-now | WeightedPlaceScorerTest |
| J-02 | Hard gate detour cap by tier | test caps |
| J-03 | Direction-aware detour | sideOfRoute test |
| J-04 | Decay-weighted memories | memory decay test |
| J-05 | Corridor scan/brief by detour | CorridorPlannerTest |
| J-06 | Soft holds do not reserve before T-10 | promotable test |
| J-07 | End-trip release | endTrip test |
| K-01 | A-list 15, unknown 5 | capFor |
| K-02 | Ad-hoc insertion | insert |
| K-03 | Over-cap prompts, never hijacks | OverCap test |
| K-04 | Reorder respects membership | reorder test |
| K-05 | Trip brief header | TripBrief |
| K-06 | Ledger reconcile at end trip | endTrip + releaseAll |
| K-07 | P&L source | LedgerRepository.revenueCents |
