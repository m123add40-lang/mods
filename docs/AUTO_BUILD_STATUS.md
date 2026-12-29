# Automatic build implementation status

The selected product mode is **automatic building only when the server permits it**.

## Added in this source pass

- `AutoBuildController`: tick-driven orchestration around a placement queue.
- Explicit user arm and a separate server-permission confirmation gate.
- Conservative pause/stop behavior when player/world/screen/permission conditions fail.
- Rate scheduling capped by the configured 1–4 placements/second setting.
- Stop-on-server-rejection and stop-on-invalid-target behavior.
- Controller status and remaining-target counters for later HUD integration.

## Not yet implemented; do not treat as working automatic placement

- The controller is deliberately decoupled from Minecraft internals. The existing `LitematicaBridge` and `PlacementExecutor` are interfaces only.
- There is no verified 1.21.11 Litematica API adapter, schematic-to-world transform, hit-face/support solver, live inventory adapter or concrete Minecraft interaction executor.
- Generic client code cannot reliably infer that a multiplayer server permits automation. Permission must be established by the server/operator and explicitly confirmed by the user; the mod must never bypass server protections.
- An interaction being sent/accepted is not proof that a block was placed. A future world-state acknowledgement adapter must update progress only after observing the intended block state.

## Required acceptance tests before a release JAR

1. Build with JDK 21 and the exact pinned Fabric Loom / Minecraft / Fabric API versions.
2. Launch a clean Fabric 1.21.11 client with and without Litematica installed.
3. Test Litematica placement transforms: rotation, mirror, subregions and negative world coordinates.
4. Test supported, gravity, attached, directional and multi-block blocks.
5. Test missing materials, hotbar slot changes, inventory depletion and already-correct blocks.
6. Test pause on GUI, disconnect, death, dimension change, lost reach and server rejection.
7. Confirm actual world-state acknowledgement before counting a target complete.
8. Test on a single-player world and a server that has explicitly authorized the feature.

No release JAR should be labelled complete until all tests above pass.


## Beta 0.5.1 verification update

- Added a reflection-based Litematica presence/selected-placement diagnostic. It avoids a compile-time dependency on Litematica internals.
- Added an explicit preview-only warning in the GUI; the probe does not extract transformed block states and cannot produce a build queue.
- Fixed controller arming so disarming returns to a waiting state, the tick loop reads the session's actual armed flag, and rate credit is capped to prevent burst placement after retries.
- Added dependency-free smoke tests for inventory accounting, permission gating, and rate limiting. These tests pass under a local Java 21 `javac` run.
- Full Fabric/MC compilation and in-game validation remain unverified because Gradle is unavailable in the build environment.

### Still not implemented

1. Extracting transformed schematic block states and world positions from the active Litematica placement.
2. Reading live player inventory into `InventoryView`.
3. Face/support resolution for gravity, attached, fluid, redstone, and block-entity states.
4. A concrete executor using normal Minecraft interaction, with acknowledgement from observed world state.
5. Runtime permission discovery/confirmation protocol with the server.
