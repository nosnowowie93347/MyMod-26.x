package net.princesssj.firstmod.datagen;

import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.princesssj.firstmod.recipe.custom.ColliderRecipe;
import org.jspecify.annotations.Nullable;

public class ColliderRecipeBuilder implements RecipeBuilder {
    private final RecipeCategory category;
    private final Ingredient inputItem;
    private final ItemStackTemplate output;
    private long energyPerTick = 100_000L;
    private int duration = 400;
    private final RecipeUnlockAdvancementBuilder advancementBuilder = new RecipeUnlockAdvancementBuilder();

    private ColliderRecipeBuilder(RecipeCategory category, Ingredient inputItem, ItemStackTemplate output) {
        this.category = category;
        this.inputItem = inputItem;
        this.output = output;
    }

    public static ColliderRecipeBuilder colliding(RecipeCategory category, ItemLike input, ItemLike output) {
        return new ColliderRecipeBuilder(category, Ingredient.of(input), new ItemStackTemplate(output.asItem()));
    }

    public static ColliderRecipeBuilder colliding(ItemLike input, ItemLike output) {
        return colliding(RecipeCategory.MISC, input, output);
    }

    public static ColliderRecipeBuilder colliding(RecipeCategory category, Ingredient input, ItemStackTemplate output) {
        return new ColliderRecipeBuilder(category, input, output);
    }

    public ColliderRecipeBuilder energyPerTick(long energyPerTick) {
        this.energyPerTick = energyPerTick;
        return this;
    }

    public ColliderRecipeBuilder duration(int duration) {
        this.duration = duration;
        return this;
    }

    @Override
    public ColliderRecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        this.advancementBuilder.unlockedBy(name, criterion);
        return this;
    }

    @Override
    public ColliderRecipeBuilder group(@Nullable String group) {
        return this;
    }

    @Override
    public ResourceKey<Recipe<?>> defaultId() {
        return RecipeBuilder.getDefaultRecipeId(this.output);
    }

    @Override
    public void save(RecipeOutput output, ResourceKey<Recipe<?>> id) {
        ColliderRecipe recipe = new ColliderRecipe(
                this.inputItem,
                this.output,
                this.energyPerTick,
                this.duration
        );
        output.accept(id, recipe, this.advancementBuilder.build(output, id, this.category));
    }

    public void save(RecipeOutput output, String modId, String name) {
        ResourceKey<Recipe<?>> key = ResourceKey.create(
                Registries.RECIPE,
                Identifier.fromNamespaceAndPath(modId, name)
        );
        this.save(output, key);
    }
}
