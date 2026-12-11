# Phase 14 checklist

| ID | Requirement | Evidence |
|---|---|---|
| Q-01 | Full tenant schema | TenantProfile validation |
| Q-02 | Three presets flower/powder/pills | TenantProfile.PRESETS |
| Q-03 | Onboarding prerequisite gate | PrereqGateTest |
| Q-04 | Install binding single-assignment | LicenseTest |
| Q-05 | 14-day offline grace | evaluateOffline test |
| Q-06 | Lapse is read-only, data intact | writeAllowed test |
| Q-07 | Signed remote config | ConfigPushTest |
| Q-08 | Sideload self-update + Play track | UpdatePolicy, UpdateChannel |
| Q-09 | Per-install key isolation | phase 1 keys + ADR-004 |
| Q-10 | First sale under 5 min | wizard timing (manual) |
| Q-11 | Language pack per tenant | slangPack |
