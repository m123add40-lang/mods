# DonutBuilder 0.2 architecture

## Responsibility split

- Litematica owns schematic loading, placement transform, regions and desired block states.
- DonutBuilder owns inventory matching, target queue, placement guidance, session progress, HUD/GUI.
- A version-specific `LitematicaBridge` is the only place allowed to touch Litematica internals.
- A future `PlacementExecutor` is the only place allowed to request a vanilla client interaction.

## Runtime pipeline

1. `LitematicaBridge` reads active placement and pending targets.
2. `PlacementPlanner` maps each target's required item to a hotbar slot.
3. `PlacementPolicy` checks enablement, explicit server permission, player/world presence,
   screen pause and user arming.
4. `PlacementExecutor` (not implemented in this milestone) performs a normal client-side
   interaction only when all preconditions are satisfied.
5. Server acceptance/rejection updates `BuildSession`; HUD and GUI display the state.

## Deliberate limits in 0.2 source

- No Litematica internals are called yet.
- No automatic placement, item movement, packet crafting, or input simulation is implemented.
- The Litematica adapter must be pinned to the exact Litematica release used by the player.
- Before enabling an executor, confirm the server's permitted rate and behavior with its staff.
- A rejection, screen opening, disconnect, dimension change, missing item, or invalid target
  must pause the session.

## Why an adapter instead of a hard dependency?

Litematica's maintainers have stated that it does not provide a stable standalone public API.
Its internal classes can change between releases. Isolating that dependency prevents the
whole DonutBuilder codebase from breaking whenever Litematica changes.
