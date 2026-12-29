package vn.donutbuilder.placement;

import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicInteger;

/** Dependency-free smoke checks for the planning and safety core. Run via Gradle smokeTest. */
public final class CoreSmokeTest {
    public static void main(String[] args) {
        verifiesMaterialAccounting();
        verifiesPermissionGateAndRateLimit();
        System.out.println("DonutBuilder core smoke tests: PASS");
    }

    private static void verifiesMaterialAccounting() {
        PlacementTarget a = target(0, 0, 0, "minecraft:stone");
        PlacementTarget b = target(1, 0, 0, "minecraft:stone");
        PlacementTarget c = target(2, 0, 0, "minecraft:dirt");
        InventoryView inventory = new InventoryView() {
            @Override public OptionalInt findHotbarSlot(String id) {
                return id.equals("minecraft:stone") ? OptionalInt.of(2) : OptionalInt.empty();
            }
            @Override public int count(String id) { return id.equals("minecraft:stone") ? 1 : 0; }
        };
        PlacementPlanner.PlanningResult result = new PlacementPlanner().analyze(List.of(a, b, c), inventory);
        check(result.ready().size() == 1, "one target should be buildable");
        check(result.missingTargets().size() == 2, "two targets should be blocked");
        check(result.missingMaterials().size() == 2, "both shortages should be reported");
    }

    private static void verifiesPermissionGateAndRateLimit() {
        AtomicInteger placements = new AtomicInteger();
        PlacementExecutor executor = new PlacementExecutor() {
            @Override public Result tryPlace(PlacementPlanner.PlannedBlock block) {
                placements.incrementAndGet();
                return Result.PLACED_OR_ACCEPTED;
            }
            @Override public void stop() { }
            @Override public boolean isRunning() { return false; }
        };
        BuildSession session = new BuildSession();
        AutoBuildController controller = new AutoBuildController(executor, session);
        PlacementPlanner.PlannedBlock block = new PlacementPlanner.PlannedBlock(
                target(0, 0, 0, "minecraft:stone"), 0, 1);
        controller.loadPlan(List.of(block, block), 0);
        controller.arm(true, false);
        PlacementPolicy denied = new PlacementPolicy(true, false, 2, true, true);
        for (int i = 0; i < 30; i++) controller.tick(denied, true, true, false);
        check(placements.get() == 0, "must not place without server permission");

        controller.arm(true, true);
        PlacementPolicy allowed = new PlacementPolicy(true, true, 2, true, true);
        for (int i = 0; i < 9; i++) controller.tick(allowed, true, true, false);
        check(placements.get() == 0, "2/s rate must wait ten 20Hz ticks");
        controller.tick(allowed, true, true, false);
        check(placements.get() == 1, "first placement at ten ticks");
        for (int i = 0; i < 10; i++) controller.tick(allowed, true, true, false);
        check(placements.get() == 2, "second placement after another ten ticks");
        check(controller.state() == AutoBuildController.State.COMPLETE, "plan should complete");
    }

    private static PlacementTarget target(int x, int y, int z, String item) {
        return new PlacementTarget(new GridPos(x, y, z), new BlockKey(item, ""), item, "normal");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
