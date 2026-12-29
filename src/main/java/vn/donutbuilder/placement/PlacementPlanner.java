package vn.donutbuilder.placement;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/** Builds an honest hotbar-only plan and reports targets blocked by missing materials. */
public final class PlacementPlanner {
    public record PlannedBlock(PlacementTarget target, int hotbarSlot, int availableCount) {}
    public record MissingMaterial(String itemId, int requiredCount, int availableCount) {
        public int missingCount() { return Math.max(0, requiredCount - availableCount); }
    }
    public record PlanningResult(
            List<PlannedBlock> ready,
            List<PlacementTarget> missingTargets,
            List<MissingMaterial> missingMaterials,
            int ignoredTargets
    ) {
        public PlanningResult {
            ready = List.copyOf(ready);
            missingTargets = List.copyOf(missingTargets);
            missingMaterials = List.copyOf(missingMaterials);
        }
        public int totalTargets() { return ready.size() + missingTargets.size() + ignoredTargets; }
        public boolean isFullyMaterialized() { return missingTargets.isEmpty(); }
    }

    public PlanningResult analyze(List<PlacementTarget> targets, InventoryView inventory) {
        if (targets == null) throw new IllegalArgumentException("targets cannot be null");
        if (inventory == null) throw new IllegalArgumentException("inventory cannot be null");

        List<PlannedBlock> ready = new ArrayList<>();
        List<PlacementTarget> missingTargets = new ArrayList<>();
        Map<String, Integer> required = new LinkedHashMap<>();
        Map<String, Integer> remaining = new LinkedHashMap<>();
        int ignored = 0;

        for (PlacementTarget target : targets) {
            if (target == null || target.position() == null || target.desiredBlock() == null
                    || target.requiredItemId() == null || target.requiredItemId().isBlank()) {
                ignored++;
                continue;
            }
            String itemId = target.requiredItemId();
            required.merge(itemId, 1, Integer::sum);
            OptionalInt slot = inventory.findHotbarSlot(itemId);
            int available = remaining.computeIfAbsent(itemId, key -> Math.max(0, inventory.count(key)));
            if (slot.isEmpty() || slot.getAsInt() < 0 || slot.getAsInt() > 8 || available <= 0) {
                missingTargets.add(target);
                continue;
            }
            remaining.put(itemId, available - 1);
            ready.add(new PlannedBlock(target, slot.getAsInt(), available));
        }

        List<MissingMaterial> shortages = new ArrayList<>();
        for (var entry : required.entrySet()) {
            int available = Math.max(0, inventory.count(entry.getKey()));
            if (available < entry.getValue())
                shortages.add(new MissingMaterial(entry.getKey(), entry.getValue(), available));
        }
        return new PlanningResult(ready, missingTargets, shortages, ignored);
    }

    /** Compatibility helper. Prefer analyze() so missing targets are never hidden. */
    public List<PlannedBlock> plan(List<PlacementTarget> targets, InventoryView inventory) {
        return analyze(targets, inventory).ready();
    }
}
