package vn.donutbuilder.placement;

import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

/**
 * Runtime-safe Litematica probe for the 1.21.11 client line.
 *
 * This deliberately uses reflection so DonutBuilder does not bundle or compile against
 * Litematica internals. It can detect the mod and report the selected placement name.
 * It does NOT yet extract transformed block states, so it returns no build targets and
 * must never be treated as an automatic-placement implementation.
 */
public final class LitematicaRuntimeBridge implements LitematicaBridge {
    private static final String DATA_MANAGER = "fi.dy.masa.litematica.data.DataManager";

    @Override
    public boolean isLoaded() {
        return FabricLoader.getInstance().isModLoaded("litematica");
    }

    @Override
    public Optional<String> activePlacementName() {
        if (!isLoaded()) return Optional.empty();
        try {
            Class<?> dataManager = Class.forName(DATA_MANAGER, false,
                    LitematicaRuntimeBridge.class.getClassLoader());
            Object manager = invokeStatic(dataManager, "getSchematicPlacementManager");
            if (manager == null) return Optional.empty();
            Object placement = invoke(manager, "getSelectedSchematicPlacement");
            if (placement == null) return Optional.empty();
            Object name = invoke(placement, "getName");
            return name instanceof String value && !value.isBlank()
                    ? Optional.of(value) : Optional.empty();
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return Optional.empty();
        }
    }

    @Override
    public List<PlacementTarget> getPendingTargets(int maxTargets) {
        // No transformed-region extraction is wired in this beta. Empty means unavailable,
        // not that the active schematic contains zero blocks.
        return List.of();
    }

    @Override
    public boolean isTargetAlreadyCorrect(PlacementTarget target) {
        return false;
    }

    public String diagnostic() {
        if (!isLoaded()) return "Litematica not detected";
        Optional<String> placement = activePlacementName();
        return placement.map(name -> "Litematica detected · " + name)
                .orElse("Litematica detected · no selected placement/API unavailable");
    }

    private static Object invokeStatic(Class<?> owner, String name)
            throws ReflectiveOperationException {
        Method method = owner.getMethod(name);
        return method.invoke(null);
    }

    private static Object invoke(Object owner, String name)
            throws ReflectiveOperationException {
        Method method = owner.getClass().getMethod(name);
        return method.invoke(owner);
    }
}
