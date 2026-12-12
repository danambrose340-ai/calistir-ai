# Release checklist

- [ ] Version bumped, changelog written
- [ ] `./gradlew quality` green, all acceptance scripts green
- [ ] Signing key present, cert SHA-256 recorded (`docs/manual/DISTRIBUTION.md`)
- [ ] Release APK minified, `isDebuggable=false`, verified with `apksigner verify`
- [ ] Demo APK built for the ad kit, never shipped as the tenant build
- [ ] ODbL attribution present on WIRE, basemap version stamped
- [ ] PMTiles extracts built and versioned per launch city
- [ ] Claims matrix current
- [ ] Diagnostics phrase flow tested
- [ ] Licence binding and grace tested
- [ ] Play listing: foreground service justification, full-screen intent
