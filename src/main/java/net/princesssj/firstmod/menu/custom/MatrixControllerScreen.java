package net.princesssj.firstmod.menu.custom;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.princesssj.firstmod.FirstMod;

import java.text.NumberFormat;
import java.util.List;
import java.util.Optional;

public class MatrixControllerScreen extends AbstractContainerScreen<MatrixControllerMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "textures/gui/matrix_controller_gui.png");
    private static final int BAR_X = 12;
    private static final int BAR_Y = 20;
    private static final int BAR_W = 18;
    private static final int BAR_H = 64;

    public MatrixControllerScreen(MatrixControllerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, 176, 178);
        this.inventoryLabelY = 85;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);

        int x = this.leftPos;
        int y = this.topPos;

        // Draw main 176x178 GUI background
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        // Draw scaled vertical energy bar from UV (176, 0)
        long energy = menu.getEnergy();
        long capacity = menu.getCapacity();
        if (capacity > 0 && energy > 0) {
            int filledHeight = (int) Math.min(BAR_H, (energy * BAR_H) / capacity);
            if (filledHeight == 0) filledHeight = 1;
            int offsetY = BAR_H - filledHeight;
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE,
                    x + BAR_X, y + BAR_Y + offsetY,
                    176, offsetY,
                    BAR_W, filledHeight,
                    256, 256);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        guiGraphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFE0E0E0, false);
        guiGraphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFB0B0B0, false);

        int infoX = 36;
        if (!menu.isFormed()) {
            guiGraphics.text(this.font, Component.literal("Status: Incomplete"), infoX, 22, 0xFFFF5555, false);
            return;
        }

        long energy = menu.getEnergy();
        long capacity = menu.getCapacity();
        double percent = capacity > 0 ? (energy * 100.0) / capacity : 0.0;

        guiGraphics.text(this.font, Component.literal("Energy: " + formatCompactFe(energy) + " (" + String.format("%.1f%%", percent) + ")"), infoX, 22, 0xFF55FF55, false);
        guiGraphics.text(this.font, Component.literal("Capacity: " + formatCompactFe(capacity)), infoX, 34, 0xFFD0D0D0, false);
        guiGraphics.text(this.font, Component.literal("Max I/O: " + formatCompactFe(menu.getMaxTransfer()) + "/t"), infoX, 46, 0xFF79C0FF, false);
        guiGraphics.text(this.font, Component.literal("Size: " + menu.getDimensionsText()), infoX, 60, 0xFFA0A0A0, false);
        guiGraphics.text(this.font, Component.literal("Cells: " + menu.getCells() + " | Prov: " + menu.getProviders()), infoX, 72, 0xFFA0A0A0, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
        this.extractTooltip(guiGraphics, mouseX, mouseY);

        if (isHovering(BAR_X, BAR_Y, BAR_W, BAR_H, mouseX, mouseY)) {
            NumberFormat fmt = NumberFormat.getIntegerInstance();
            List<Component> tooltip = List.of(
                    Component.literal("Stored: " + fmt.format(menu.getEnergy()) + " FE"),
                    Component.literal("Capacity: " + fmt.format(menu.getCapacity()) + " FE"),
                    Component.literal("Max Transfer: " + fmt.format(menu.getMaxTransfer()) + " FE/t")
            );
            guiGraphics.setTooltipForNextFrame(this.font, tooltip, Optional.empty(), mouseX, mouseY);
        }
    }

    private static String formatCompactFe(long fe) {
        if (fe >= 1_000_000_000_000_000L) return String.format("%.2f PFE", fe / 1e15);
        if (fe >= 1_000_000_000_000L) return String.format("%.2f TFE", fe / 1e12);
        if (fe >= 1_000_000_000L) return String.format("%.2f GFE", fe / 1e9);
        if (fe >= 1_000_000L) return String.format("%.2f MFE", fe / 1e6);
        if (fe >= 1_000L) return String.format("%.2f kFE", fe / 1e3);
        return fe + " FE";
    }
}
