# ADR-003 — WIRE (MapLibre + PMTiles) is the default renderer, ATLAS is opt-in

Status: Accepted (phase 0)
Date: 2026-12-11

## Context

Navigation must work with no network, no Google account and no per-view
billing. ATLAS is useful where Google geography is what the customer
recognises.

## Decision

1. WIRE is default: MapLibre GL Native over a per-city Protomaps PMTiles
   extract, shipped/updated over Wi-Fi. Roads are geometry, not imagery.
2. Both renderers implement `MapRenderer` (`core:model`). `attach`,
   `setRoute`, `setStops`, `setCorridor`, `setFollowMode`, `style`, `detach`
   are the whole surface. No screen may reference a concrete renderer.
3. ATLAS is opt-in, needs an API key and network, and must say it uses Google.
4. Style law for WIRE: ink ground, black water, three-grey road ramp with
   motorway 2 dp, arterial 1.5 dp, residential 1 dp, dashed rail, buildings
   only above z17, max three mono uppercase labels, OSM/ODbL attribution
   permanently visible.
5. Tiles are cached encrypted; a cache miss degrades to a bare-line sketch,
   never to a blank screen.

## Consequences

- The APK grows by the city extracts; onboarding picks cities.
- PMTiles refresh is a quarterly operational task with a version stamp on the
  release checklist.
- ATLAS-specific features cannot leak into screen code, or the swap test
  (`feature:map`) fails.

## Rejected

- Google-only: breaks offline and adds an always-on network dependency.
- Raster tiles: labels are baked, so mono-uppercase and theme-driven redraws
  become impossible.
