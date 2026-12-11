# Phase 6B checklist

| ID | Requirement | Evidence |
|---|---|---|
| M-01 | ATLAS behind the same contract | AtlasRenderer |
| M-02 | Key restricted to package + SHA-1 | manifest meta-data + docs/security/atlas-key.md |
| M-03 | 70% billing alert configured | docs/security/atlas-key.md |
| M-04 | Muted custom JSON style | res/raw/atlas_style.json |
| M-05 | HUD parity at reduced fidelity | same WireOverlayView |
| M-06 | Explicit "uses Google / no offline" notice | AtlasNotice, MapAttribution |
| M-07 | Swap both directions, no state loss | MapRendererSwapUiTest |
| M-08 | No screen references the concrete renderer | factory-only construction |
