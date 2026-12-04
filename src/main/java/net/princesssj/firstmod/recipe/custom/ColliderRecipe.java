package net.princesssj.firstmod.recipe.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.princesssj.firstmod.recipe.ModRecipes;

public record ColliderRecipe(
        Ingredient inputItem,
        ItemStackTemplate output,
        long energyPerTick,
        int duration
) implements Recipe<ColliderRecipeInput> {

    public static final MapCodec<ColliderRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(ColliderRecipe::inputItem),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(ColliderRecipe::output),
            Codec.LONG.optionalFieldOf("energy_per_tick", 100_000L).forGetter(ColliderRecipe::energyPerTick),
            Codec.INT.optionalFieldOf("duration", 400).forGetter(ColliderRecipe::duration)
    ).apply(inst, ColliderRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ColliderRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, ColliderRecipe::inputItem,
                    ItemStackTemplate.STREAM_CODEC, ColliderRecipe::output,
                    ByteBufCodecs.VAR_LONG, ColliderRecipe::energyPerTick,
                    ByteBufCodecs.VAR_INT, ColliderRecipe::duration,
                    ColliderRecipe::new
            );

    @Override
    public boolean matches(ColliderRecipeInput input, Level level) {
        if (level.isClientSide()) return false;
        return inputItem.test(input.getItem(0));
    }

    @Override
    public ItemStack assemble(ColliderRecipeInput input) {
        return output.create();
    }

    @Override
    public RecipeSerializer<? extends Recipe<ColliderRecipeInput>> getSerializer() {
        return ModRecipes.COLLIDER_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<ColliderRecipeInput>> getType() {
        return ModRecipes.COLLIDER_TYPE.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(inputItem);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

}
