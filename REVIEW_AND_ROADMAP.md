# DonutBuilder source review and roadmap

## Verified from the supplied v0.5 source

Implemented source components: client HUD, P/O keybindings, settings screen, range/speed cycling, local JSON metadata reader, hotbar/planning interfaces, deterministic hint-based queue ordering, range policy, and build-session data model.

Not implemented: a concrete Litematica adapter, live Minecraft inventory adapter, world-coordinate transform, block-state/support-face resolver, concrete placement executor, server acknowledgement handling, and live progress wiring. Therefore this project is not an automatic builder/printer yet.

## Changes in this maintenance pass

- Persist range and configured rate to `config/donutbuilder/settings.json`.
- Load preferences during client initialization; clamp loaded values to the supported 1..4 range.
- Validate schematic JSON structure, required block fields, namespaced block-state identifiers, declared bounds and duplicate coordinates rather than counting arbitrary array entries.
- Report missing hotbar targets/material totals and avoid planning more placements than the available hotbar item count.
- Reset old schematic metadata before every load, preventing stale names/dimensions/counts after a missing or invalid file.
- Clarify that the local JSON reader validates metadata; it does not import `.litematic` files or provide world placement targets.

## Remaining engineering work (ordered)

0. Compile this source against the pinned Fabric Loom/Minecraft/Fabric API toolchain and add automated unit tests for JSON validation, material allocation, range policy and queue ordering.

1. Pin and test a specific Litematica release for Minecraft 1.21.11; implement `LitematicaBridge` behind the existing interface.
2. Implement a read-only live hotbar adapter and report missing materials instead of silently dropping targets.
3. Transform schematic-relative positions to world positions using Litematica's placement transform; test rotation, mirror, subregions and negative coordinates.
4. Resolve actual block state, replaceability, support face, orientation, gravity and neighbor dependencies. The current hint ordering is only a heuristic.
5. Implement an opt-in executor using the ordinary client interaction path, with explicit server permission, configured rate limit, reach checks and pause-on-screen/disconnect/dimension-change/rejection.
6. Connect accepted/rejected interactions to `BuildSession`, HUD and GUI; distinguish planned, skipped, missing-material, retry and completed counts.
7. Add unit/integration tests and verify a clean Gradle build against the exact Minecraft/Fabric/Litematica versions.

## Suggested user-facing features

- Material checklist: required / available / missing counts, hotbar slot indicator.
- Build preview: next target, distance, required item and reason it is blocked.
- Pause/resume/stop controls and a prominent armed/disarmed indicator.
- Build progress, ETA only after a real measured rate exists, and error log.
- Filters for layers, regions and block categories; skip-air and skip-existing options.
- Rotation/mirror-aware placement preview and configurable safe placement order.
- Import/export validated DonutBuilder JSON; later add native schematic support through Litematica.
- Profiles per server/world, with conservative defaults and explicit per-server permission reminder.

## Verification limitation

A clean build could not be run in this environment because the `gradle` executable and a Gradle wrapper are absent. No compiled JAR or runtime compatibility claim is made.
