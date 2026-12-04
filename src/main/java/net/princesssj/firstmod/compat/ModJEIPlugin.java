package net.princesssj.firstmod.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.menu.ModMenuTypes;
import net.princesssj.firstmod.menu.custom.CrystallizerMenu;
import net.princesssj.firstmod.menu.custom.CrystallizerScreen;
import net.princesssj.firstmod.recipe.ModRecipes;
import net.princesssj.firstmod.recipe.custom.CrystallizerRecipe;

import java.util.List;

@JeiPlugin
public class ModJEIPlugin implements IModPlugin {
    private static RecipeMap syncedRecipes = RecipeMap.EMPTY;

    public static final IRecipeType<RecipeHolder<CrystallizerRecipe>> CRYSTALLIZER = createRecipeHolderType("crystallizing");

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "jei_plugin");
    }


    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CrystallizerRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(CRYSTALLIZER, this.getRecipes(syncedRecipes, ModRecipes.CRYSTALLIZER_TYPE.get()));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(
                CrystallizerScreen.class,
                73, // x position of the arrow relative to GUI top-left
                35, // y position of the arrow relative to GUI top-left
                24, // width of the arrow
                16, // height of the arrow
                CRYSTALLIZER // your IRecipeType<RecipeHolder<CrystallizerRecipe>>
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(CRYSTALLIZER, new ItemStack(ModBlocks.CRYSTALLIZER.get()));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(
                CrystallizerMenu.class,
                ModMenuTypes.CRYSTALLIZER_MENU.get(),
                CRYSTALLIZER,
                36, // recipeSlotStart: slot index 36 is your Crystallizer's input slot (0-8 hotbar, 9-35 player inv)
                1,  // recipeSlotCount: 1 input slot
                0,  // inventorySlotStart: slot index 0 starts the player's hotbar + main inventory
                36  // inventorySlotCount: 36 total player slots (9 hotbar + 27 main inventory)
        );
    }

    // From Occultism
    // Under MIT License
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
                    ModRecipes.CRYSTALLIZER_TYPE.get()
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