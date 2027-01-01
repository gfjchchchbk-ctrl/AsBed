# BedAS — Meteor Client Addon

Target configuration: Minecraft Java 1.21.10, Fabric Loader 0.17+, Java 21,
Meteor Client 1.21.10-43.

## Modules

- **BedAuraAS**: scans a cube around the player for the nearest bed. `auto-break`
  is enabled by default and asks the normal client block-breaking interaction to
  break the selected bed. This is not a reach, visibility, or server-bypass
  feature; server rules and normal game limitations still apply.
- **TleAS**: starter forward-bridging helper with automatic jumping and periodic
  placement attempts. `auto-jump` and `auto-place` are enabled by default.
  **Important:** this is not yet a complete Telly Bridge algorithm. It does not
  implement a verified Telly rotation/timing state machine and must be tested
  in a private world before use.

## Build

Requires a working Gradle 9.x installation and Java 21.

From the project folder, run:

```bash
gradle build
```

The output JAR should be written to `build/libs/`.

The project ZIP currently does not include Gradle Wrapper files
(`gradlew`, `gradlew.bat`, or `gradle/wrapper/gradle-wrapper.jar`).
The Meteor client JAR is included under `libs/` for compile-time API access.

## Compatibility

The supplied source identifies Meteor Client `1.21.10-43`.
No Traceris JAR was included in this project ZIP, so Traceris compatibility
cannot be confirmed. A TrouserStreak JAR is not a substitute for Traceris.

## Install

After a successful build, copy the generated BedAS JAR from `build/libs/`
to the Minecraft `mods` folder alongside Fabric Loader and Meteor Client.
