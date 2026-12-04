package net.princesssj.firstmod.compat;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.recipe.custom.ColliderRecipe;

public class ColliderRecipeCategory implements IRecipeCategory<RecipeHolder<ColliderRecipe>> {
    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawableAnimated arrow;

    public ColliderRecipeCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(150, 54);
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.COLLIDER_CONTROLLER.get()));
        this.arrow = helper.drawableBuilder(
                        Identifier.withDefaultNamespace("textures/gui/container/furnace.png"),
                        176, 14, 24, 17)
                .buildAnimated(200, IDrawableAnimated.StartDirection.LEFT, false);
    }

    @Override
    public IRecipeType<RecipeHolder<ColliderRecipe>> getRecipeType() {
        return ModJEIPlugin.COLLIDER;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.firstmod.collider_controller");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return background.getWidth();
    }

    @Override
    public int getHeight() {
        return background.getHeight();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ColliderRecipe> holder, IFocusGroup focuses) {
        ColliderRecipe recipe = holder.value();
        builder.addSlot(RecipeIngredientRole.INPUT, 28, 12)
                .add(recipe.inputItem());
        builder.addSlot(RecipeIngredientRole.OUTPUT, 106, 12)
                .add(recipe.output().create());

    }

    @Override
    public void draw(RecipeHolder<ColliderRecipe> holder, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        ColliderRecipe recipe = holder.value();
        background.draw(guiGraphics, 0, 0);
        arrow.draw(guiGraphics, 62, 12);

        Font font = Minecraft.getInstance().font;
        long totalEnergy = recipe.energyPerTick() * recipe.duration();
        String energyText = formatEnergy(totalEnergy) + " (" + formatEnergy(recipe.energyPerTick()) + "/t)";
        String timeText = String.format("Base Time: %.1fs (%dt)", recipe.duration() / 20.0, recipe.duration());

        guiGraphics.text(font, energyText, 6, 36, 0xFF404040, false);
        guiGraphics.text(font, timeText, 6, 45, 0xFF606060, false);
    }

    private static String formatEnergy(long fe) {
        if (fe >= 1_000_000_000L) return String.format("%.2f GFE", fe / 1_000_000_000.0);
        if (fe >= 1_000_000L) return String.format("%.2f MFE", fe / 1_000_000.0);
        if (fe >= 1_000L) return String.format("%.1f kFE", fe / 1_000.0);
        return fe + " FE";
    }
}
