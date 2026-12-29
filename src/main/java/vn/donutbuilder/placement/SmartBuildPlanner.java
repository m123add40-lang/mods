package vn.donutbuilder.placement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Smart ordering for schematic targets.
 *
 * The Litematica adapter supplies placementHint values such as:
 *   support, normal, gravity, attached, redstone
 * This planner orders obvious dependencies first while preserving deterministic coordinates.
 * It does not guess block states: the adapter remains responsible for accurate state/face data.
 */
public final class SmartBuildPlanner {
    public record SmartTarget(PlacementPlanner.PlannedBlock planned, int priority) {}

    public List<PlacementPlanner.PlannedBlock> order(
            List<PlacementPlanner.PlannedBlock> input) {
        List<SmartTarget> decorated = new ArrayList<>(input.size());
        for (var item : input) {
            decorated.add(new SmartTarget(item, priority(item.target().placementHint())));
        }

        decorated.sort(Comparator
                .comparingInt(SmartTarget::priority)
                .thenComparingInt(v -> v.planned().target().position().y())
                .thenComparingInt(v -> v.planned().target().position().z())
                .thenComparingInt(v -> v.planned().target().position().x()));

        return decorated.stream().map(SmartTarget::planned).toList();
    }

    private int priority(String hint) {
        if (hint == null) return 1;
        return switch (hint.toLowerCase()) {
            case "support" -> 0;
            case "normal" -> 1;
            case "gravity" -> 2;
            case "attached" -> 3;
            case "redstone" -> 4;
            default -> 1;
        };
    }
}
