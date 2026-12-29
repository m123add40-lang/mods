package vn.donutbuilder.placement;

import vn.donutbuilder.DonutBuilderSettings;

/** Guardrails for a future server-authorized placement executor; sends no packets. */
public record PlacementPolicy(
        boolean enabled,
        boolean serverPermissionConfirmed,
        int maxPlacementsPerSecond,
        boolean pauseWhenScreenOpen,
        boolean requireUserArm
) {
    public PlacementPolicy {
        maxPlacementsPerSecond = Math.max(1, Math.min(4, maxPlacementsPerSecond));
    }

    public int configuredPlacementsPerSecond() {
        return Math.min(maxPlacementsPerSecond, DonutBuilderSettings.placementsPerSecond());
    }

    public boolean mayTarget(GridPos worldPosition, double playerX, double playerY, double playerZ) {
        return DonutBuilderSettings.isWithinRange(playerX, playerY, playerZ, worldPosition);
    }

    public boolean mayRun(boolean playerPresent, boolean worldPresent, boolean screenOpen, boolean userArmed) {
        if (!enabled || !serverPermissionConfirmed || !playerPresent || !worldPresent) return false;
        if (pauseWhenScreenOpen && screenOpen) return false;
        return !requireUserArm || userArmed;
    }
}
