# CALISTIR AI

Private, local-first Android deal desk for a solo operator. Kotlin + Compose
UI, Rust crypto core, SQLCipher vault, MapLibre/WIRE maps, no cloud backup.

- Package `ai.calistir`, min SDK 29, target SDK 36.
- Invariant: no recoverable plaintext outside a live unlocked session.
- Start here: `docs/architecture.md`, `docs/adr/`, `CONTRIBUTING.md`.

## Build

```sh
export ANDROID_SDK_ROOT=$HOME/Android/Sdk
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
./gradlew quality
```

Screenshots: `./gradlew :test:screenshot:verifyPaparazziDebug`.

## Layout

`:app`, `:core:*` (kernel + vault), `:design:*` (tokens, themes, components),
`:engine:*` (mode, reply, place, route, arrival), `:feature:*` (screens),
`:adapter:*` (channels), `:relay:contract`, `:billing`, `:test:*`.
