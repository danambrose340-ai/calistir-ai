Worktree /home/calistiryoufuck/wt-aaa. Own ONLY: res/font new SemiBold ttf, CalistirFonts.kt, TokenValues.kt tracking fields, MicroLabel/MetaText/BodyText/NumeralText/DisplayValue/TypeSpecimenPreviews. No git.
1) Download IBMPlexMono-SemiBold + IBMPlexSans-SemiBold from IBM/plex (packages/*/fonts/complete/ttf), lowercase into design/tokens/src/main/res/font, add SemiBold weights to CalistirFonts.
2) TokenMetrics: trackingDisplay -0.015, trackingBody 0, trackingLabel 0.10, trackingMicro 0.06, leadingTight 1.15, leadingBody 1.5.
3) Apply tracking/leading; display numerals use SemiBold + trackingDisplay; MicroLabel trackingMicro; BodyText * leadingBody; MetaText * leadingTight. Specimen adds SemiBold + tracking ladder rows.
4) Verify: detoken, overflow lints, :design:tokens:testDebugUnitTest, :design:components:compileDebugKotlin, detektAll. Report. No git.
