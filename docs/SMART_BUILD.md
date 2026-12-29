# Smart Build mode

Litematica remains the source of schematic targets and desired block states.
DonutBuilder performs hotbar-only material matching and deterministic queue ordering.

Priority hints supplied by the Litematica adapter:
1. `support` — foundation/support blocks
2. `normal` — ordinary blocks
3. `gravity` — gravity-affected blocks
4. `attached` — blocks requiring a neighboring support face
5. `redstone` — components placed after their supporting structure

Within a priority, order is deterministic by Y, then Z, then X. This is a conservative
heuristic, not a complete block-physics solver. The version-specific adapter must validate
the exact desired state, orientation, support face, replaceability and target context.

Only hotbar slots are eligible. DonutBuilder does not transfer items from the main inventory.
The live adapter must re-check the selected hotbar slot and item count before each action.

This milestone contains queue planning only. A version-pinned Litematica adapter and a normal
Minecraft client-interaction executor remain to be implemented and tested. Any execution must
respect the server administrator's explicit permitted behavior and rate limits. No anti-cheat
bypass, raw packet spoofing or synthetic input loop is included.


## Material planning result

The planner exposes ready targets, targets blocked by missing hotbar items, grouped material shortages and ignored malformed targets. It allocates the available hotbar count while building the plan, so a stack of 8 items cannot produce 20 ready placements for the same item. The legacy `plan()` / `create()` methods remain for compatibility; new UI and execution code should consume `analyze()` and display its shortages.
