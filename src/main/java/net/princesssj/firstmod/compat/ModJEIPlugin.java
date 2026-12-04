package net.princesssj.firstmod.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.FuelValues;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.menu.ModMenuTypes;
import net.princesssj.firstmod.menu.custom.CoalGeneratorScreen;
import net.princesssj.firstmod.menu.custom.ColliderControllerMenu;
import net.princesssj.firstmod.menu.custom.ColliderControllerScreen;
import net.princesssj.firstmod.menu.custom.CrystallizerMenu;
import net.princesssj.firstmod.menu.custom.CrystallizerScreen;
import net.princesssj.firstmod.recipe.ModRecipes;
import net.princesssj.firstmod.recipe.custom.ColliderRecipe;
import net.princesssj.firstmod.recipe.custom.CrystallizerRecipe;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@JeiPlugin
public class ModJEIPlugin implements IModPlugin {
    private static RecipeMap syncedRecipes = RecipeMap.EMPTY;

    public static final IRecipeType<RecipeHolder<CrystallizerRecipe>> CRYSTALLIZER = createRecipeHolderType("crystallizing");
    public static final IRecipeType<RecipeHolder<ColliderRecipe>> COLLIDER = createRecipeHolderType("colliding");
    public static final IRecipeType<CoalGeneratorFuelRecipe> COAL_GENERATOR =
            IRecipeType.create(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "coal_generating"), CoalGeneratorFuelRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new CrystallizerRecipeCategory(guiHelper));
        registration.addRecipeCategories(new CoalGeneratorRecipeCategory(guiHelper));
        registration.addRecipeCategories(new ColliderRecipeCategory(guiHelper));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(CRYSTALLIZER, this.getRecipes(syncedRecipes, ModRecipes.CRYSTALLIZER_TYPE.get()));
        registration.addRecipes(COAL_GENERATOR, getCoalGeneratorFuelRecipes());
        registration.addRecipes(COLLIDER, this.getRecipes(syncedRecipes, ModRecipes.COLLIDER_TYPE.get()));
    }

    private List<CoalGeneratorFuelRecipe> getCoalGeneratorFuelRecipes() {
        List<CoalGeneratorFuelRecipe> recipes = new ArrayList<>();
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return recipes;
        }

        FuelValues fuelValues = level.fuelValues();
        for (Item fuelItem : fuelValues.fuelItems()) {
            ItemStack stack = new ItemStack(fuelItem);
            int burnTime = fuelValues.burnDuration(stack);
            if (burnTime > 0) {
                recipes.add(new CoalGeneratorFuelRecipe(List.of(stack), burnTime));
            }
        }

        recipes.sort(Comparator.comparingInt(CoalGeneratorFuelRecipe::totalEnergy));
        return recipes;
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(
                CrystallizerScreen.class,
                73,
                35,
                24,
                16,
                CRYSTALLIZER
        );

        registration.addRecipeClickArea(
                CoalGeneratorScreen.class,
                81,
                55,
                14,
                14,
                COAL_GENERATOR
        );

        registration.addRecipeClickArea(
                ColliderControllerScreen.class,
                78,
                42,
                32,
                8,
                COLLIDER
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(CRYSTALLIZER, new ItemStack(ModBlocks.CRYSTALLIZER.get()));
        registration.addCraftingStation(COAL_GENERATOR, new ItemStack(ModBlocks.COAL_GENERATOR.get()));
        registration.addCraftingStation(COLLIDER, new ItemStack(ModBlocks.COLLIDER_CONTROLLER.get()));
        registration.addCraftingStation(COLLIDER, new ItemStack(ModBlocks.COLLIDER_ITEM_PORT.get()));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(
                CrystallizerMenu.class,
                ModMenuTypes.CRYSTALLIZER_MENU.get(),
                CRYSTALLIZER,
                36,
                1,
                0,
                36
        );

        registration.addRecipeTransferHandler(
                ColliderControllerMenu.class,
                ModMenuTypes.COLLIDER_CONTROLLER_MENU.get(),
                COLLIDER,
                36,
                1,
                0,
                36
        );
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> getRecipes(RecipeMap recipeMap, RecipeType<T> type) {
        return (List) recipeMap.byType(type);
    }

    @SuppressWarnings("unchecked")
    public static <T> IRecipeType<T> createRecipeHolderType(String path) {
        return (IRecipeType<T>) IRecipeType.create(Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, path), RecipeHolder.class);
    }

    @EventBusSubscriber(modid = FirstMod.MOD_ID)
    public static class ServerRecipeSync {
        @SubscribeEvent
        public static void onDatapackSync(OnDatapackSyncEvent event) {
            event.sendRecipes(
                    ModRecipes.CRYSTALLIZER_TYPE.get(),
                    ModRecipes.COLLIDER_TYPE.get()
            );
        }
    }

    @EventBusSubscriber(modid = FirstMod.MOD_ID, value = Dist.CLIENT)
    public static class ClientRecipeSync {
        @SubscribeEvent
        public static void onRecipeReceived(RecipesReceivedEvent event) {
            syncedRecipes = event.getRecipeMap();
        }
    }
}
