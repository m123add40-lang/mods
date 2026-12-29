package vn.donutbuilder.placement;

/** Registry identifier plus normalized state description supplied by the schematic adapter. */
public record BlockKey(String blockId, String stateKey) {
    public BlockKey {
        if (blockId == null || blockId.isBlank()) throw new IllegalArgumentException("blockId");
        stateKey = stateKey == null ? "" : stateKey;
    }
}
