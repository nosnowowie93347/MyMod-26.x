package net.princesssj.firstmod.menu.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.text.NumberFormat;
import java.util.List;
import java.util.Optional;

public class ColliderControllerScreen extends AbstractContainerScreen<ColliderControllerMenu> {
    private static final int BAR_X = 12;
    private static final int BAR_Y = 20;
    private static final int BAR_W = 18;
    private static final int BAR_H = 64;

    public ColliderControllerScreen(ColliderControllerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 178);
        this.inventoryLabelY = 85;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
        int x = this.leftPos;
        int y = this.topPos;

        // Industrial frame & dark chamber panel
        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFFC6C6C6);
        guiGraphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF3A3D42);
        guiGraphics.fill(x + 6, y + 16, x + imageWidth - 6, y + 88, 0xFF181A1F);

        // Energy bar well + cyan-violet plasma fill
        int gx = x + BAR_X;
        int gy = y + BAR_Y;
        guiGraphics.fill(gx - 1, gy - 1, gx + BAR_W + 1, gy + BAR_H + 1, 0xFF555961);
        guiGraphics.fill(gx, gy, gx + BAR_W, gy + BAR_H, 0xFF0E1014);

        long energy = menu.getEnergy();
        long capacity = menu.getCapacity();
        if (capacity > 0 && energy > 0) {
            int filled = (int) Math.min(BAR_H, (energy * BAR_H) / capacity);
            if (filled == 0) filled = 1;
            int top = gy + BAR_H - filled;
            guiGraphics.fill(gx, top, gx + BAR_W, gy + BAR_H, 0xFF38BDF8);
            guiGraphics.fill(gx, top, gx + 4, gy + BAR_H, 0xFF7DD3FC);
        }

        // Input & Output slots
        drawSlotBox(guiGraphics, x + 55, y + 37);
        drawSlotBox(guiGraphics, x + 115, y + 37);

        // Progress bar between input (74) and output (112)
        int px = x + 78;
        int py = y + 42;
        guiGraphics.fill(px, py, px + 32, py + 8, 0xFF282C34);
        int prog = menu.getScaledProgress(32);
        if (prog > 0) {
            guiGraphics.fill(px, py, px + prog, py + 8, 0xFFA855F7);
        }

        // Player inventory & hotbar slots
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(guiGraphics, x + 7 + col * 18, y + 95 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(guiGraphics, x + 7 + col * 18, y + 153);
        }
    }

    private void drawSlotBox(GuiGraphicsExtractor guiGraphics, int sx, int sy) {
        guiGraphics.fill(sx, sy, sx + 18, sy + 18, 0xFF26282C);
        guiGraphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        guiGraphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFE0E0E0, false);
        guiGraphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFB0B0B0, false);

        if (!menu.isFormed()) {
            guiGraphics.text(this.font, Component.literal("Structure Incomplete"), 38, 22, 0xFFFF5555, false);
            return;
        }

        guiGraphics.text(this.font, Component.literal("Draw: " + formatCompactFe(menu.getFePerTick()) + "/t"), 38, 22, 0xFF7DD3FC, false);
        guiGraphics.text(this.font, Component.literal("Coils: " + menu.getCoils() + " | " + (int) ((menu.getProgress() * 100.0) / Math.max(1, menu.getMaxProgress())) + "%"), 38, 66, 0xFFA0A0A0, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        this.extractTooltip(guiGraphics, mouseX, mouseY);

        if (isHovering(BAR_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            NumberFormat fmt = NumberFormat.getIntegerInstance();
            List<Component> tooltip = List.of(
                    Component.literal("Buffer: " + fmt.format(menu.getEnergy()) + " FE"),
                    Component.literal("Capacity: " + fmt.format(menu.getCapacity()) + " FE"),
                    Component.literal("Consumption: " + fmt.format(menu.getFePerTick()) + " FE/t")
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }

    private static String formatCompactFe(long fe) {
        if (fe >= 1_000_000_000L) return String.format("%.2f GFE", fe / 1e9);
        if (fe >= 1_000_000L) return String.format("%.2f MFE", fe / 1e6);
        if (fe >= 1_000L) return String.format("%.2f kFE", fe / 1e3);
        return fe + " FE";
    }
}
