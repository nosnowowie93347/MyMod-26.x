package net.princesssj.firstmod.compat;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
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
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;

import java.text.NumberFormat;

public class CoalGeneratorRecipeCategory implements IRecipeCategory<CoalGeneratorFuelRecipe> {
    public static final Identifier UID = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "coal_generating");
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "textures/gui/coal_generator_gui.png");

    private final IDrawable icon;
    private final IDrawable slotDrawable;
    private final IDrawableAnimated flame;
    private final IDrawableAnimated energyBar;

    public CoalGeneratorRecipeCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.COAL_GENERATOR.get()));
        this.slotDrawable = helper.getSlotDrawable();

        // Matches the 14x14 lit flame sprite at UV (176, 0) in coal_generator_gui.png
        IDrawableStatic staticFlame = helper.createDrawable(TEXTURE, 176, 0, 14, 14);
        this.flame = helper.createAnimatedDrawable(staticFlame, 200, IDrawableAnimated.StartDirection.TOP, true);

        // Matches the 14x52 full FE bar sprite at UV (176, 14) in coal_generator_gui.png
        IDrawableStatic staticBar = helper.createDrawable(TEXTURE, 176, 14, 14, 52);
        this.energyBar = helper.createAnimatedDrawable(staticBar, 100, IDrawableAnimated.StartDirection.BOTTOM, false);
    }

    @Override
    public IRecipeType<CoalGeneratorFuelRecipe> getRecipeType() {
        return ModJEIPlugin.COAL_GENERATOR;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.firstmod.coal_generator");
    }

    @Override
    public int getWidth() {
        return 154;
    }

    @Override
    public int getHeight() {
        return 56;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CoalGeneratorFuelRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 10)
                .addItemStacks(recipe.fuels());
    }

    @Override
    public void draw(CoalGeneratorFuelRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        // Draw input slot background and animated flame below it
        slotDrawable.draw(guiGraphics, 5, 9);
        flame.draw(guiGraphics, 7, 30);

        // Draw energy gauge border and animated fill bar on the right
        guiGraphics.fill(134, 1, 150, 55, 0xFF373737);
        guiGraphics.fill(135, 2, 149, 54, 0xFF181818);
        energyBar.draw(guiGraphics, 135, 2);

        // Format numbers cleanly (e.g., 64,000 FE)
        Font font = Minecraft.getInstance().font;
        String formattedFe = NumberFormat.getIntegerInstance().format(recipe.totalEnergy());
        String seconds = String.format("%.1fs", recipe.burnTime() / 20.0);

        guiGraphics.text(font, Component.literal(formattedFe + " FE"), 30, 10, 0xFF55FF55, true);
        guiGraphics.text(font, Component.literal(CoalGeneratorFuelRecipe.FE_PER_TICK + " FE/t"), 30, 23, 0xFFAAAAAA, false);
        guiGraphics.text(font, Component.literal(recipe.burnTime() + " ticks (" + seconds + ")"), 30, 36, 0xFF888888, false);

    }
}
