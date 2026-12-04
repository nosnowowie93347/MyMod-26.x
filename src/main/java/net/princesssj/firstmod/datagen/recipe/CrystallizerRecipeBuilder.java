package net.princesssj.firstmod.datagen.recipe;

import net.minecraft.advancements.Criterion;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.princesssj.firstmod.recipe.custom.CrystallizerRecipe;
import org.jspecify.annotations.Nullable;

public class CrystallizerRecipeBuilder implements RecipeBuilder {
    private final RecipeCategory category;
    private final ItemStackTemplate result;
    private final Ingredient ingredient;
    private int energyCost = 40;
    private final RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();

    private CrystallizerRecipeBuilder(RecipeCategory category, Ingredient ingredient, ItemStackTemplate result) {
        this.category = category;
        this.result = result;
        this.ingredient = ingredient;
    }

    public static CrystallizerRecipeBuilder crystallizerRecipe(RecipeCategory category, Ingredient ingredient, ItemLike result, int count) {
        return new CrystallizerRecipeBuilder(category, ingredient, new ItemStackTemplate(result.asItem(), count));
    }

    public static CrystallizerRecipeBuilder crystallizerRecipe(RecipeCategory category, Ingredient ingredient, ItemLike result) {
        return new CrystallizerRecipeBuilder(category, ingredient, new ItemStackTemplate(result.asItem()));
    }

    public CrystallizerRecipeBuilder energyCost(int energyCost) {
        this.energyCost = energyCost;
        return this;
    }

    @Override
    public RecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        advancementBuilder.unlockedBy(name, criterion);
        return this;
    }

    @Override
    public RecipeBuilder group(@Nullable String group) {
        return this;
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId() {
        return RecipeBuilder.getDefaultRecipeId(this.result);
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        CrystallizerRecipe recipe = new CrystallizerRecipe(this.ingredient, this.result, this.energyCost);
        output.accept(id, recipe, this.advancementBuilder.build(output, id, this.category));
    }
}
