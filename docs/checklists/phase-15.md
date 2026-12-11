# Phase 15 checklist

| ID | Requirement | Evidence |
|---|---|---|
| R-01 | Cold start gate | ColdStartTest |
| R-02 | Memory/battery budgets | BatteryBudgetTest |
| R-03 | Thermal guard suggestion | BatteryBudgetTest |
| R-04 | Doze whitelist flows | PermissionRequests battery intent |
| R-05 | Device matrix snapshots | ScreenMatrixTest 112, gallery 12 |
| R-06 | External crypto review note | docs/security/external-review.md |
| R-07 | Failure modes readable | FailureModesTest |
| S-01 | Airplane mode degrades | FailureModesTest |
| S-02 | Dead battery degrades | test |
| S-03 | Killed service degrades | test |
| S-04 | Clock skew → unknown ETA | test + phase 9 unknown |
| S-05 | Tiles missing → sketch | test + WireStyle |
| S-06 | Full TalkBack labels | component a11y + PinPadSemantics |
| S-07 | No analytics in tree | privacy_check |
| S-08 | No third-party call during WIRE | map renderer WIRE path |
| S-09 | Relay keeps no IP/timestamp | relay contract note |
| T-01 | EXIF stripped | ExifStripperTest |
| T-02 | Certificate pinning | CertPinsTest |
| T-03 | Tor/proxy option | settings-map later |
| T-04 | Retention counter zero | docs/security/retention.md |
