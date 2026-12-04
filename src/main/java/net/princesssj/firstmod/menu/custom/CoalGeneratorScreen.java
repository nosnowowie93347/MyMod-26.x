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

public class CoalGeneratorScreen extends AbstractContainerScreen<CoalGeneratorMenu> {
    // Reuses the standard 176x166 container panel background
    private static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "textures/gui/coal_generator/coal_generator_gui.png");
    private static final Identifier LIT_PROGRESS_SPRITE =
            Identifier.withDefaultNamespace("container/furnace/lit_progress");

    private static final int ENERGY_BAR_X = 152;
    private static final int ENERGY_BAR_Y = 18;
    private static final int ENERGY_BAR_WIDTH = 12;
    private static final int ENERGY_BAR_HEIGHT = 50;

    public CoalGeneratorScreen(CoalGeneratorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        renderBurnFlame(graphics, x, y);
        renderEnergyBar(graphics, x, y);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        renderEnergyTooltip(graphics, mouseX, mouseY);
    }

    private void renderBurnFlame(GuiGraphicsExtractor graphics, int x, int y) {
        if (menu.isBurning()) {
            int flameHeight = 14;
            int scaled = menu.getScaledBurnProgress(flameHeight);
            if (scaled > 0) {
                graphics.blitSprite(
                        RenderPipelines.GUI_TEXTURED,
                        LIT_PROGRESS_SPRITE,
                        14, flameHeight,
                        0, flameHeight - scaled,
                        x + 81, y + 26 + (flameHeight - scaled),
                        14, scaled
                );
            }
        }
    }

    private void renderEnergyBar(GuiGraphicsExtractor graphics, int x, int y) {
        int barX = x + ENERGY_BAR_X;
        int barY = y + ENERGY_BAR_Y;

        graphics.fill(barX - 1, barY - 1, barX + ENERGY_BAR_WIDTH + 1, barY, 0xFF373737);
        graphics.fill(barX - 1, barY, barX, barY + ENERGY_BAR_HEIGHT + 1, 0xFF373737);
        graphics.fill(barX, barY + ENERGY_BAR_HEIGHT, barX + ENERGY_BAR_WIDTH + 1, barY + ENERGY_BAR_HEIGHT + 1, 0xFFFFFFFF);
        graphics.fill(barX + ENERGY_BAR_WIDTH, barY, barX + ENERGY_BAR_WIDTH + 1, barY + ENERGY_BAR_HEIGHT, 0xFFFFFFFF);
        graphics.fill(barX, barY, barX + ENERGY_BAR_WIDTH, barY + ENERGY_BAR_HEIGHT, 0xFF222222);

        int scaledHeight = menu.getScaledEnergyProgress(ENERGY_BAR_HEIGHT);
        if (scaledHeight > 0) {
            graphics.fillGradient(
                    barX,
                    barY + (ENERGY_BAR_HEIGHT - scaledHeight),
                    barX + ENERGY_BAR_WIDTH,
                    barY + ENERGY_BAR_HEIGHT,
                    0xFFFF5500,
                    0xFFAA0000
            );
        }
    }

    private void renderEnergyTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (isHovering(ENERGY_BAR_X, ENERGY_BAR_Y, ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT, mouseX, mouseY)) {
            List<Component> tooltip = List.of(
                    Component.literal(menu.getEnergy() + " / " + menu.getMaxEnergy() + " FE")
            );
            graphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }
}
