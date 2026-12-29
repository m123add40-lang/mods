package vn.donutbuilder.placement;

import java.util.List;
import java.util.Optional;

/**
 * Boundary between DonutBuilder and Litematica.
 *
 * Litematica does not currently promise a stable, standalone public API. Keep all version-
 * specific access in one adapter rather than scattering references to its internals.
 * The adapter must read the active placement and return desired blocks in build order.
 */
public interface LitematicaBridge {
    boolean isLoaded();
    Optional<String> activePlacementName();
    List<PlacementTarget> getPendingTargets(int maxTargets);
    boolean isTargetAlreadyCorrect(PlacementTarget target);
}
