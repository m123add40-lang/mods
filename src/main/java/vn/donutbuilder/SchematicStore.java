package vn.donutbuilder;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** Reads and validates DonutBuilder's simple metadata/JSON schematic format. */
public final class SchematicStore {
    private final Path file = FabricLoader.getInstance().getConfigDir()
            .resolve("donutbuilder").resolve("schematic.json");
    private String name = "No schematic";
    private int blocks;
    private int sizeX, sizeY, sizeZ;
    private String status = "No file loaded";

    public void loadDefault() {
        reset("No schematic", "No file loaded");
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) {
                status = "Put schematic.json in config/donutbuilder";
                return;
            }
            try (Reader reader = Files.newBufferedReader(file)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (!parsed.isJsonObject()) throw new IllegalArgumentException("Root must be an object");
                JsonObject root = parsed.getAsJsonObject();
                String parsedName = root.has("name") ? root.get("name").getAsString() : "Imported schematic";
                int x = readDimension(root, "sizeX");
                int y = readDimension(root, "sizeY");
                int z = readDimension(root, "sizeZ");
                if (!root.has("blocks") || !root.get("blocks").isJsonArray())
                    throw new IllegalArgumentException("blocks must be an array");
                JsonArray entries = root.getAsJsonArray("blocks");
                int validBlocks = 0;
                Set<String> positions = new HashSet<>();
                for (JsonElement entry : entries) {
                    if (!entry.isJsonObject()) throw new IllegalArgumentException("Each block must be an object");
                    JsonObject block = entry.getAsJsonObject();
                    if (!block.has("x") || !block.has("y") || !block.has("z") || !block.has("state"))
                        throw new IllegalArgumentException("Block requires x, y, z and state");
                    int bx = block.get("x").getAsInt();
                    int by = block.get("y").getAsInt();
                    int bz = block.get("z").getAsInt();
                    if ((x > 0 && (bx < 0 || bx >= x)) || (y > 0 && (by < 0 || by >= y))
                            || (z > 0 && (bz < 0 || bz >= z)))
                        throw new IllegalArgumentException("Block coordinate outside declared dimensions: " + bx + "," + by + "," + bz);
                    if (!positions.add(bx + "," + by + "," + bz))
                        throw new IllegalArgumentException("Duplicate block coordinate: " + bx + "," + by + "," + bz);
                    if (!block.get("state").getAsString().matches("[a-z0-9_.-]+:[a-z0-9_./-]+(?:\\[[^\\]]*\\])?"))
                        throw new IllegalArgumentException("Invalid block state identifier");
                    validBlocks++;
                }
                name = parsedName;
                sizeX = x; sizeY = y; sizeZ = z;
                blocks = validBlocks;
                status = "Loaded and validated locally";
            }
        } catch (Exception e) {
            reset("No schematic", "Invalid schematic: " + e.getMessage());
        }
    }

    private int readDimension(JsonObject root, String key) {
        if (!root.has(key)) return 0;
        int value = root.get(key).getAsInt();
        if (value < 0) throw new IllegalArgumentException(key + " cannot be negative");
        return value;
    }

    private void reset(String nextName, String nextStatus) {
        name = nextName;
        blocks = 0;
        sizeX = sizeY = sizeZ = 0;
        status = nextStatus;
    }

    public String name() { return name; }
    public int blockCount() { return blocks; }
    public int sizeX() { return sizeX; }
    public int sizeY() { return sizeY; }
    public int sizeZ() { return sizeZ; }
    public String status() { return status; }
    public Path file() { return file; }
}
