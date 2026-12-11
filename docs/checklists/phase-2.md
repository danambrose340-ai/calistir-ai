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
