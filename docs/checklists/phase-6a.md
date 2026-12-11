# Phase 6A checklist

| ID | Requirement | Evidence |
|---|---|---|
| L-01 | MapLibre + Protomaps renderer | MapLibreRenderer, ProtomapsSource |
| L-02 | PMTiles per-city, Wi-Fi path documented | assets/tiles/README |
| L-03 | ODbL attribution locked | ATTRIBUTION shown via host |
| L-04 | Ink ground, black water | WireStyleTest |
| L-05 | Three-grey road ramp with 2/1.5/1 widths | WireStyleTest |
| L-06 | Dashed rail | WireStyleTest |
| L-07 | Buildings only above z17 | WireStyleTest |
| L-08 | Three-label cap | WireStyleTest, LabelCollisionTest |
| L-09 | Mono uppercase labels | style text-field upcase + mono font |
| L-10 | Corridor 2 dp | CorridorGeometry.CORRIDOR_PX |
| L-11 | 8% buffer polygon | CorridorGeometry.buffer + test |
| L-12 | Route 3 dp | ROUTE_PX |
| L-13 | 400 m and 120 m rings | overlay, constants tested |
| L-14 | Quiet-zone hatch | overlay hatchPaint |
| L-15 | Hollow candidate squares | overlay candidatePaint |
| L-16 | Overlay is a View, not markers | WireOverlayView |
| L-17 | Target-lock brackets | drawBrackets |
| L-18 | ETA chips, 1 px leaders, collision avoid | LabelCollisionTest |
| L-19 | 55 fps budget | FrameBudgetTest (device) |
| L-20 | Redraw throttle | invalidate-per-change only |
| L-21 | Encrypted cache/pre-cache | EncryptedCache (phase 1) wired at GO phase 9 |
| L-22 | Bare-line sketch on cache miss | style renders without tiles |
