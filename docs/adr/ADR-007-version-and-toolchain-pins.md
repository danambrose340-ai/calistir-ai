# ADR-007 — Toolchain pins and screenshot harness

Status: Accepted (phase 0)
Date: 2026-12-11

## Context

The build must be reproducible on CI and on the workstation without an
emulator. Screenshot-per-theme is a merge gate.

## Decision

- Gradle 8.14.3 (wrapper), AGP 8.13.2, Kotlin 2.3.0, JDK 21, compile/target
  SDK 36, min SDK 29. All pins live in `gradle/libs.versions.toml` and the
  wrapper; the convention plugins are the only place that reads them.
- Screenshots use Paparazzi (JVM layoutlib), so the theme matrix runs without
  a device. Paparazzi 2.0.0-alpha05 is pinned because it is the build matched
  to AGP 8.13.2; bumping either is an ADR.
- Detekt, token lint and contrast lint are wired into `quality` and CI.

## Consequences

- No emulator in CI; screenshot artifacts are deterministic PNGs.
- Paparazzi upgrades are coupled to AGP upgrades.
- A JDK other than 21 needs `org.gradle.java.home` or CI will drift.

## Rejected

- Robolectric screenshots: slower, native-graphics flakiness on CI images.
- Screenshotting on a managed device: minutes per run, queue-bound.

- Detekt, token lint and contrast lint are wired into `quality` and CI.

## Consequences

- No emulator in CI; screenshot artifacts are deterministic PNGs.
- Paparazzi upgrades are coupled to AGP upgrades.
- A JDK other than 21 needs `org.gradle.java.home` or CI will drift.

## Rejected

- Robolectric screenshots: slower, native-graphics flakiness on CI images.
- Screenshotting on a managed device: minutes per run, queue-bound.
