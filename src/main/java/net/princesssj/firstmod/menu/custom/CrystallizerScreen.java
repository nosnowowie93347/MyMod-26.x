package net.princesssj.firstmod.menu.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.princesssj.firstmod.FirstMod;

import java.util.List;
import java.util.Optional;

public class CrystallizerScreen extends AbstractContainerScreen<CrystallizerMenu> {
    private static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "textures/gui/crystallizer/crystallizer_gui.png");
    private static final Identifier ARROW_TEXTURE =
            Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "textures/gui/crystallizer/arrow_progress.png");
    private static final Identifier CRYSTAL_TEXTURE =
            Identifier.parse("textures/block/amethyst_cluster.png");

    // Position and size of the energy bar relative to the top-left of the GUI
    private static final int ENERGY_BAR_X = 152;
    private static final int ENERGY_BAR_Y = 18;
    private static final int ENERGY_BAR_WIDTH = 12;
    private static final int ENERGY_BAR_HEIGHT = 50;

    public CrystallizerScreen(CrystallizerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        renderProgressArrow(graphics, x, y);
        renderProgressCrystal(graphics, x, y);
        renderEnergyBar(graphics, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderEnergyTooltip(graphics, mouseX, mouseY);
    }

    private void renderEnergyBar(GuiGraphicsExtractor graphics, int x, int y) {
        int barX = x + ENERGY_BAR_X;
        int barY = y + ENERGY_BAR_Y;

        // Dark background box for the energy bar (ARGB format)
        graphics.fill(barX, barY, barX + ENERGY_BAR_WIDTH, barY + ENERGY_BAR_HEIGHT, 0xFF222222);

        // Red/Orange gradient fill from bottom to top based on current FE
        int scaledHeight = menu.getScaledEnergyProgress(ENERGY_BAR_HEIGHT);
        if (scaledHeight > 0) {
            graphics.fillGradient(
                    barX,
                    barY + (ENERGY_BAR_HEIGHT - scaledHeight),
                    barX + ENERGY_BAR_WIDTH,
                    barY + ENERGY_BAR_HEIGHT,
                    0xFFFF5500, // Top color (bright orange-red)
                    0xFFAA0000  // Bottom color (dark red)
            );
        }
    }

    private void renderBatterySlotBackground(GuiGraphicsExtractor graphics, int x, int y) {
        int slotX = x + 17;
        int slotY = y + 33;

        // 18x18 vanilla-style recessed slot border around (18, 34)
        graphics.fill(slotX, slotY, slotX + 18, slotY + 1, 0xFF373737);         // Top shadow
        graphics.fill(slotX, slotY, slotX + 1, slotY + 18, 0xFF373737);         // Left shadow
        graphics.fill(slotX + 1, slotY + 17, slotX + 18, slotY + 18, 0xFFFFFFFF); // Bottom highlight
        graphics.fill(slotX + 17, slotY + 1, slotX + 18, slotY + 18, 0xFFFFFFFF); // Right highlight
        graphics.fill(slotX + 1, slotY + 1, slotX + 17, slotY + 17, 0xFF8B8B8B);  // Inner slot gray
    }

    private void renderEnergyTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        if (isHovering(ENERGY_BAR_X, ENERGY_BAR_Y, ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT, mouseX, mouseY)) {
            List<Component> tooltip = List.of(
                    Component.literal(menu.getEnergy() + " / " + menu.getMaxEnergy() + " FE")
            );
            graphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }

    private void renderProgressArrow(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting()) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, ARROW_TEXTURE, x + 73, y + 35, 0, 0,
                    menu.getScaledArrowProgress(), 16, 24, 16);
        }
    }

    private void renderProgressCrystal(GuiGraphicsExtractor guiGraphics, int x, int y) {
        if (menu.isCrafting()) {
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, CRYSTAL_TEXTURE,
                    x + 104, y + 13 + 16 - menu.getScaledCrystalProgress(),
                    0, 16 - menu.getScaledCrystalProgress(),
                    16, menu.getScaledCrystalProgress(),
                    16, 16);
        }
    }
}
