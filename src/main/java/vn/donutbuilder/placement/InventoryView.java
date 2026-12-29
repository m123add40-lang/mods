package vn.donutbuilder.placement;

import java.util.OptionalInt;

/** Read-only inventory abstraction. It must never move items without explicit user policy. */
public interface InventoryView {
    OptionalInt findHotbarSlot(String itemId);
    int count(String itemId);
}
