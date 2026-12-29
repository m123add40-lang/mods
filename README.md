# DonutBuilder — Fabric 1.21.11 source

Minecraft Java 1.21.11 · Fabric · Java 21 · Dark Orange HUD/GUI

This is a client-side schematic companion source milestone, not a finished automatic builder.

## Current maintenance milestone

This archive is an incremental source hardening pass, not a finished automatic builder. It improves the schematic validator and makes hotbar planning report missing materials instead of silently hiding them. It also accounts for the number of matching items available in the hotbar when preparing a plan.

## Available now
- HUD with schematic name, local block count, configured range and configured rate.
- P opens the settings screen; O toggles the HUD.
- Range setting cycles from 1 to 4 blocks; configured rate cycles from 1 to 4 blocks/second.
- Settings persist in `config/donutbuilder/settings.json`.
- `config/donutbuilder/schematic.json` is read and structurally validated as DonutBuilder JSON metadata.
- Smart Build queue planning supports hotbar-only material matching, item-count allocation, explicit missing-target/material reports and deterministic hint ordering.

## Not implemented yet
The version-specific Litematica adapter, live inventory/world adapters, schematic-to-world transform, block support/orientation resolver, concrete placement executor, server acknowledgement handling and live progress wiring are still missing. Consequently the current source does not automatically place blocks. The configured rate is a preference only until an executor exists.

The queue's support/normal/gravity/attached/redstone priorities are heuristics, not a complete block-physics solver. Any future executor must use ordinary client interactions and respect explicit server rules and rate limits. No packet spoofing or anti-cheat bypass is included.

## Build
Use JDK 21 and a Gradle installation compatible with Fabric Loom. Open in IntelliJ IDEA, sync Gradle and run `gradle build`. This maintenance pass has not been compiled or runtime-tested in this environment.

See [REVIEW_AND_ROADMAP.md](REVIEW_AND_ROADMAP.md) for the source audit, remaining work and feature roadmap.


## Beta 0.5.1 status (Minecraft 1.21.11)

This package is an **early source beta for UI, schematic diagnostics, planning, and safety-core testing**. It is not yet a functional Litematica-to-world auto-builder. The Litematica runtime probe can detect the mod and report the selected placement name, but transformed schematic block extraction and a real Minecraft placement executor are intentionally not enabled. The GUI labels this state as preview-only.

### Target companion versions

- Minecraft Java 1.21.11 / Fabric / Java 21
- Litematica 1.21.11-0.26.18
- MaLiLib 1.21.11-0.27.20

Litematica and MaLiLib are optional runtime companions for this beta; DonutBuilder does not bundle either mod. The current build still declares Fabric API as a dependency because its keybind, client-tick, and HUD hooks use Fabric API. If Fabric API is not already installed in your instance, it must be added for this build to load.

### Build and smoke test

Run `gradle smokeTest` with a compatible Gradle installation and Java 21. The smoke test covers hotbar material accounting, the explicit server-permission gate, and the configured placement-rate limiter. It does not test Minecraft rendering, Litematica internals, or real block placement.

### Safety and limitations

- Auto placement is disabled in this beta; no block-placement packets or synthetic clicks are sent.
- Server permission cannot be inferred generically from a client. A future executor must require an explicit, verifiable server-side permission signal and stop on rejection.
- The JSON file under `config/donutbuilder/schematic.json` is a DonutBuilder test format, not a `.litematic` importer.
- Do not use this package as a finished build mod on multiplayer servers.

## Remote build on GitHub Actions

This source archive includes `.github/workflows/build.yml`. Push the project to a GitHub repository (or upload it using GitHub's web interface), then open **Actions → Build DonutBuilder → Run workflow**. A successful run publishes the JAR as an Actions artifact named `DonutBuilder-<run number>`.

The workflow proves only that the current source compiles and its dependency-free smoke tests pass. It does not make the currently unimplemented Litematica block extraction or Minecraft placement executor functional.
