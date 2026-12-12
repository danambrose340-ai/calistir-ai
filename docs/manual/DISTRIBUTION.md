# Distribution without Play

CALISTIR AI ships direct. Play is optional and only an update rail.

## Artifacts

- Release: `./gradlew :app:assembleRelease` → `app-release.apk`, minified,
  signed, not debuggable. This is the only artifact a tenant installs.
- Demo: `./gradlew :app:assembleDemo` → `app-demo.apk`,
  `ai.calistir.demo`, DEMO banner, same code, safe for previews and video.
- The debug APK (`ai.calistir.debug`) never goes to a tenant.

## Signing

- EC/RSA key in `release/calistir-release.jks`; credentials in
  `release/keystore.properties`. The repo is public: treat the key as
  repository-visible and rotate by issuing a new install channel if it leaks.
- Signing certificate SHA-256 (record here, verify before every upload):

  `e52598675e7916ee777c94e2edf223ac8c70cd6bef1207c7e56e3c44ecb4246d`

```sh
keytool -list -v -keystore release/calistir-release.jks -alias calistir | grep SHA-256
```

- Version scheme: `MAJOR.MINOR.PATCH`, `versionCode` monotonic. Bump both in
  `gradle.properties`, tag `vX.Y.Z`.

## Install

```sh
adb install -r app-release.apk        # or transfer and tap
```

Tenants enable "install unknown apps" once. The app never needs Play services.

## Updates

Self-update checks the signed release manifest, verifies the signature, and
installs through the package installer. Sideload channel is primary; Play
internal track is optional (same key, same versionCode).

## Demo

The demo APK is for marketing only: `adb install app-demo.apk`, both builds
coexist (`ai.calistir` vs `ai.calistir.demo`).
