package net.princesssj.firstmod.recipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.recipe.custom.ColliderRecipe;
import net.princesssj.firstmod.recipe.custom.CrystallizerRecipe;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, FirstMod.MOD_ID);
    public static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, FirstMod.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<CrystallizerRecipe>> CRYSTALLIZER_SERIALIZER =
            SERIALIZERS.register("crystallizing", () -> new RecipeSerializer<>(CrystallizerRecipe.CODEC, CrystallizerRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeType<?>, RecipeType<CrystallizerRecipe>> CRYSTALLIZER_TYPE =
            TYPES.register("crystallizing", () -> new RecipeType<CrystallizerRecipe>() {
                @Override
                public String toString() {
                    return "crystallizing";
                }
            });

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ColliderRecipe>> COLLIDER_SERIALIZER =
            SERIALIZERS.register("colliding", () -> new RecipeSerializer<>(ColliderRecipe.CODEC, ColliderRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeType<?>, RecipeType<ColliderRecipe>> COLLIDER_TYPE =
            TYPES.register("colliding", () -> new RecipeType<ColliderRecipe>() {
                @Override
                public String toString() {
                    return "colliding";
                }
            });

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
        TYPES.register(eventBus);
    }
}
