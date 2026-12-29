package vn.donutbuilder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import vn.donutbuilder.placement.LitematicaRuntimeBridge;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class DonutBuilderClient implements ClientModInitializer {
    public static final String MOD_ID = "donutbuilder";
    public static final SchematicStore SCHEMATIC = new SchematicStore();
    public static final LitematicaRuntimeBridge LITEMATICA = new LitematicaRuntimeBridge();
    public static boolean hudVisible = true;
    private static KeyMapping openMenu;
    private static KeyMapping toggleHud;

    @Override
    public void onInitializeClient() {
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.donutbuilder.open", GLFW.GLFW_KEY_P,
                KeyMapping.Category.MISC));
        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.donutbuilder.toggle_hud", GLFW.GLFW_KEY_O,
                KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                client.setScreen(new DonutBuilderScreen());
            }
            while (toggleHud.consumeClick()) {
                hudVisible = !hudVisible;
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "status_hud"),
                (graphics, tickCounter) -> renderHud(graphics, Minecraft.getInstance()));
        DonutBuilderSettings.load();
        SCHEMATIC.loadDefault();
    }

    private static void renderHud(GuiGraphics g, Minecraft client) {
        if (!hudVisible || client.player == null || client.options.hideGui) return;

        int x = 8, y = 8, w = 202, h = 72;
        g.fill(x, y, x + w, y + h, 0xD9161110);
        g.fill(x, y, x + w, y + 2, 0xFFFF8A24);
        g.drawString(client.font, Component.literal("DONUTBUILDER"),
                x + 8, y + 7, 0xFFFFA347, false);
        g.drawString(client.font, Component.literal("SCHEMATIC  "
                        + SCHEMATIC.name()),
                x + 8, y + 21, 0xFFFFFFFF, false);
        g.drawString(client.font, Component.literal("BLOCKS  "
                        + SCHEMATIC.blockCount()),
                x + 8, y + 34, 0xFFFFC18A, false);
        g.drawString(client.font, Component.literal("RANGE  "
                        + DonutBuilderSettings.placementRange() + " blocks"),
                x + 8, y + 46, 0xFFFFC18A, false);
        g.drawString(client.font, Component.literal("RATE  "
                        + DonutBuilderSettings.placementsPerSecond() + " blocks/s   P: MENU"),
                x + 8, y + 58, 0xFFB8AAA0, false);
    }
}
