# Phase 2 checklist — finish pass

| ID | Requirement | Evidence |
|---|---|---|
| F-01 | PrimaryAction is a filled action with dark ink and far shadow | `PrimaryAction.kt`, gallery shot, pixel sample |
| F-02 | Badge paints, centres and caps at 99+ | `Badge.kt`, shot |
| F-03 | No text may exceed its container: overflow lint + runtime bounds test | `text_overflow_lint.py`, `textFitsItsParent` |
| F-04 | Segmented control cells size to content, centred, divided, never wrap | `SegmentedControl.kt`, shot |
| F-05 | Chips, tags and keys vertically centre; memory chips are 32 dp | shots |
| F-06 | Error copy appears once per state screen | `ErrorState.kt`, decoy shot |
| F-07 | All four state screens centre in their slot | shots |
| F-08 | Space ladder (4/8/12/24/32/48) and border ladder (1/2/3) used; no grid math in call sites | detoken, grep |
| F-09 | Surface ladder: raised panels shadowed, sunken wells, flat actions borderless | `ControlFrame.kt`, shots |
| F-10 | Bundled mono + sans families with OFL licence, specimen committed | `CalistirFonts.kt`, `res/font`, `OFL.txt`, `TypeSpecimenPreviews.kt` |
| F-11 | Gallery is centred and labelled per shot | `ComponentGalleryTest.kt` |
| F-12 | Decoy: header, DEG/MEM caption, single error source, bloom on error, hold footnote, max width cap | `DecoyScreen.kt`, `DecoyScreenTest` 4x6x2 |
| F-13 | Every component shot re-recorded at 320 and 480 | screenshots tree |
| F-14 | Press and focus paint from real interaction, caller state still wins | `ControlFrame.kt`, `PressStateTest` |
| F-15 | Controls are focusable with a visible focus ring | `ControlFrame.kt`, focus border |
| F-16 | Decoy survives 1.3 and 2.0 font scale and RTL with zero overflow | `DecoyScaleMatrixTest`, `decoy-scale` shots |
| F-17 | textMuted/hud/ink-on-action validated per theme | `contrast_lint.py` |
| F-18 | Loading and countdown freeze under reduce-motion | `LoadingState`, `SegmentedCountdown` |
| F-19 | Slider exposes setProgress and tap-to-seek | `SliderRow.kt` |
| F-20 | Nav back stack survives save/restore; stub action cycles | `RouteInventoryTest`, `StubScreen` |
| F-21 | MONO is greyscale with shape cues; stale ThemeMatrix removed | `mono.json`, `SeverityTag`, screenshots tree |
| F-22 | Recents/task consolidated through WindowSurface, adapted icon, 400 ms hard-cut boot | `WindowSurface.kt`, `BootSplash.kt`, mipmap |
| F-23 | Bundled SemiBold weights and token tracking/leading ladder | `res/font`, `CalistirFonts`, `TokenValues` |
| F-24 | Fixed copy localised with a Spanish set | `strings.xml`, `values-es` |
| F-25 | Landscape shell with left rail; action in the content column | `BaseScreen.kt`, `LandscapeShellTest` |
| F-26 | Skeleton loading and OfflineBanner (component 35) | `LoadingState.kt`, `OfflineBanner.kt`, inventory 35 |
| F-27 | Bitmap contrast and layout-centre gates wired into quality and acceptance | `bitmap_contrast.py`, `layout_metrics.py` |
| F-28 | Theme laws execute: borderless/fillInk, hatch styles, 7 % scanlines | `ThemeSpec`, `controlFrame`, `ChromeRail` |
| F-29 | Sound feedback through AudioManager, silent-safe | `SoundFx.kt` |
| F-30 | Decoy: announcement discipline, haptics, equals flash, error shift, brackets/rail, wide column | `DecoyScreen.kt`, `DecoyAnnouncementTest` |
