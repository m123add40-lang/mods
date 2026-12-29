package vn.donutbuilder.placement;

import java.util.List;

/** Smart Build queue facade with explicit reporting for unavailable hotbar materials. */
public final class SmartBuildQueue {
    private final PlacementPlanner materialPlanner = new PlacementPlanner();
    private final SmartBuildPlanner orderPlanner = new SmartBuildPlanner();

    public PlacementPlanner.PlanningResult analyze(List<PlacementTarget> targets, InventoryView hotbar) {
        PlacementPlanner.PlanningResult result = materialPlanner.analyze(targets, hotbar);
        return new PlacementPlanner.PlanningResult(
                orderPlanner.order(result.ready()), result.missingTargets(),
                result.missingMaterials(), result.ignoredTargets());
    }

    /** Compatibility helper. Use analyze() to display missing-material diagnostics. */
    public List<PlacementPlanner.PlannedBlock> create(
            List<PlacementTarget> litematicaTargets, InventoryView hotbar) {
        return analyze(litematicaTargets, hotbar).ready();
    }
}
