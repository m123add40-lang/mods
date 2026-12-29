package vn.donutbuilder;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import vn.donutbuilder.placement.GridPos;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persistent client preferences. The configured rate is not an execution guarantee. */
public final class DonutBuilderSettings {
    private static int placementRange = 4;
    private static int placementsPerSecond = 2;

    private DonutBuilderSettings() {}

    public static void load() {
        try {
            Path file = configFile();
            if (!Files.exists(file)) return;
            try (Reader reader = Files.newBufferedReader(file)) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                placementRange = clamp(root.has("placementRange")
                        ? root.get("placementRange").getAsInt() : 4, 1, 4);
                placementsPerSecond = clamp(root.has("placementsPerSecond")
                        ? root.get("placementsPerSecond").getAsInt() : 2, 1, 4);
            }
        } catch (Exception ignored) {
            placementRange = 4;
            placementsPerSecond = 2;
        }
    }

    public static void save() {
        try {
            Path file = configFile();
            Files.createDirectories(file.getParent());
            JsonObject root = new JsonObject();
            root.addProperty("placementRange", placementRange);
            root.addProperty("placementsPerSecond", placementsPerSecond);
            try (Writer writer = Files.newBufferedWriter(file)) {
                new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(root, writer);
            }
        } catch (Exception ignored) {
            // Keep the game running if the config directory is read-only.
        }
    }

    private static Path configFile() {
        try {
            return FabricLoader.getInstance().getConfigDir()
                    .resolve("donutbuilder").resolve("settings.json");
        } catch (Exception ignored) {
            return Path.of(System.getProperty("user.home", "."), ".config",
                    "donutbuilder", "settings.json");
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int placementRange() { return placementRange; }
    public static int placementsPerSecond() { return placementsPerSecond; }

    public static void cycleRange() {
        placementRange = placementRange >= 4 ? 1 : placementRange + 1;
        save();
    }

    public static void cycleSpeed() {
        placementsPerSecond = placementsPerSecond >= 4 ? 1 : placementsPerSecond + 1;
        save();
    }

    /** 3D radius check from player position to target block center. */
    public static boolean isWithinRange(double px, double py, double pz, GridPos target) {
        if (target == null) return false;
        double dx = target.x() + 0.5 - px;
        double dy = target.y() + 0.5 - py;
        double dz = target.z() + 0.5 - pz;
        double r = placementRange;
        return dx * dx + dy * dy + dz * dz <= r * r;
    }
}
