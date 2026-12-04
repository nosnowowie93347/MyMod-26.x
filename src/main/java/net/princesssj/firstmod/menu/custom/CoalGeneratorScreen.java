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
    private static final Identifier GUI_TEXTURE =
            Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "textures/gui/coal_generator/coal_generator_gui.png");

    private static final int ENERGY_BAR_X = 151;
    private static final int ENERGY_BAR_Y = 14;
    private static final int ENERGY_BAR_WIDTH = 14;
    private static final int ENERGY_BAR_HEIGHT = 52;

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
                int offset = flameHeight - scaled;
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        GUI_TEXTURE,
                        x + 81, y + 53 + offset,
                        176, offset,
                        14, scaled,
                        256, 256
                );
            }
        }
    }

    private void renderEnergyBar(GuiGraphicsExtractor graphics, int x, int y) {
        int scaledHeight = menu.getScaledEnergyProgress(ENERGY_BAR_HEIGHT);
        if (scaledHeight > 0) {
            int offset = ENERGY_BAR_HEIGHT - scaledHeight;
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    GUI_TEXTURE,
                    x + ENERGY_BAR_X, y + ENERGY_BAR_Y + offset,
                    176, 14 + offset,
                    ENERGY_BAR_WIDTH, scaledHeight,
                    256, 256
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
