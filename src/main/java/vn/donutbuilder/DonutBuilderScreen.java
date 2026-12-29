package vn.donutbuilder;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class DonutBuilderScreen extends Screen {
    private static final int ORANGE = 0xFFFF8A24;

    public DonutBuilderScreen() { super(Component.literal("DonutBuilder")); }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = height / 2 - 82;
        addRenderableWidget(Button.builder(rangeLabel(), b -> {
            DonutBuilderSettings.cycleRange();
            b.setMessage(rangeLabel());
        }).bounds(cx - 100, top + 88, 200, 20).build());
        addRenderableWidget(Button.builder(speedLabel(), b -> {
            DonutBuilderSettings.cycleSpeed();
            b.setMessage(speedLabel());
        }).bounds(cx - 100, top + 114, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reload schematic.json"), b ->
            DonutBuilderClient.SCHEMATIC.loadDefault()
        ).bounds(cx - 100, top + 140, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Toggle HUD"), b ->
            DonutBuilderClient.hudVisible = !DonutBuilderClient.hudVisible
        ).bounds(cx - 100, top + 166, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(cx + 2, top + 166, 98, 20).build());
    }

    private static Component rangeLabel() {
        return Component.literal("Build range: " + DonutBuilderSettings.placementRange()
            + " blocks  [click to change]");
    }
    private static Component speedLabel() {
        return Component.literal("Placement rate: " + DonutBuilderSettings.placementsPerSecond()
            + " blocks/s  [click to change]");
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x99000000);
        int left = width / 2 - 132, top = height / 2 - 108;
        g.fill(left, top, left + 264, top + 222, 0xF0181412);
        g.fill(left, top, left + 264, top + 3, ORANGE);
        g.drawString(font, "DONUTBUILDER  /  SMART BUILD", left + 12, top + 12, 0xFFFFA347, false);
        g.drawString(font, "Schematic: " + DonutBuilderClient.SCHEMATIC.name(), left + 12, top + 34, 0xFFFFFFFF, false);
        g.drawString(font, "Blocks: " + DonutBuilderClient.SCHEMATIC.blockCount(), left + 12, top + 48, 0xFFFFC18A, false);
        g.drawString(font, "Status: " + DonutBuilderClient.SCHEMATIC.status(), left + 12, top + 62, 0xFFB8AAA0, false);
        g.drawString(font, DonutBuilderClient.LITEMATICA.diagnostic(), left + 12, top + 78, 0xFFFFC18A, false);
        g.drawString(font, "PREVIEW ONLY  |  AUTO-PLACE NOT ENABLED IN THIS BETA", left + 12, top + 92, 0xFFFFA347, false);
        g.drawString(font, "Click settings to cycle values.", left + 12, top + 199, 0xFFB8AAA0, false);
        super.render(g, mouseX, mouseY, delta);
    }
}
