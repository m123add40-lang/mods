package vn.donutbuilder.placement;

/**
 * Deliberately an interface in this milestone. A concrete executor must use the ordinary
 * Minecraft client interaction path, obey the server's approved rate, and stop on rejection.
 * No raw packet construction, anti-cheat evasion, or synthetic input loops belong here.
 */
public interface PlacementExecutor {
    enum Result { PLACED_OR_ACCEPTED, RETRYABLE, REJECTED, INVALID_TARGET, PAUSED }

    Result tryPlace(PlacementPlanner.PlannedBlock block);
    void stop();
    boolean isRunning();
}
