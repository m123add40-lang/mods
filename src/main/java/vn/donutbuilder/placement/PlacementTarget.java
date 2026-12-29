package vn.donutbuilder.placement;

/** One desired schematic block and the face/neighbor information needed by a placement adapter. */
public record PlacementTarget(
        GridPos position,
        BlockKey desiredBlock,
        String requiredItemId,
        String placementHint
) {}
