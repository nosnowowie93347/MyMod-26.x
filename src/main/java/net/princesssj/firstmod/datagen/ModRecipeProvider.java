package net.princesssj.firstmod.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.datagen.recipe.CrystallizerRecipeBuilder;
import net.princesssj.firstmod.item.ModItems;
import net.princesssj.firstmod.tags.ModTags;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
            super(packOutput, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "FirstMod Recipes";
        }
    }

    @Override
    protected void buildRecipes() {

        ColliderRecipeBuilder.colliding(Items.NETHER_STAR, ModItems.SINGULARITY.get())
                .energyPerTick(100_000L)
                .duration(400)
                .unlockedBy("has_nether_star", has(Items.NETHER_STAR))
                .save(this.output, FirstMod.MOD_ID, "singularity_from_colliding");

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.AZURITE_BLOCK.get())
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.AZURITE.get())
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.MISC, ModBlocks.ENERGY_CABLE.get(), 6)
                .pattern("CCC")
                .pattern("RAR")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('R', Items.REDSTONE)
                .define('A', ModItems.AZURITE.get())
                .unlockedBy("has_azurite", has(ModItems.AZURITE.get()))
                .save(output);

        shaped(RecipeCategory.MISC, ModBlocks.COAL_GENERATOR.get())
                .pattern("III")
                .pattern("IFI")
                .pattern("RAR")
                .define('I', Items.IRON_INGOT)
                .define('F', Items.FURNACE)
                .define('R', Items.REDSTONE)
                .define('A', ModItems.AZURITE.get())
                .unlockedBy("has_furnace", has(Items.FURNACE))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.CRYSTALLIZER.get())
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModBlocks.AZURITE_BLOCK.get())
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite")
                .save(output);

        shapeless(RecipeCategory.MISC, ModItems.AZURITE.get(), 9)
                .requires(ModBlocks.AZURITE_BLOCK)
                .unlockedBy(getHasName(ModBlocks.AZURITE_BLOCK.get()), has(ModBlocks.AZURITE_BLOCK))
                .group("azurite")
                .save(output);

        shapeless(RecipeCategory.MISC, ModItems.AZURITE.get(), 18)
                .requires(ModBlocks.AZURITE_BLOCK)
                .requires(Items.BLAZE_POWDER)
                .unlockedBy(getHasName(ModBlocks.AZURITE_BLOCK.get()), has(ModBlocks.AZURITE_BLOCK))
                .group("azurite")
                .save(output, "firstmod:azurite_from_blaze_powder");
        shaped(RecipeCategory.MISC, ModItems.METAL_DETECTOR.get())
                .pattern("  S")
                .pattern("ASS")
                .pattern("SSS")
                .define('S', Items.STICK)
                .define('A', ModItems.AZURITE.get())
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite")
                .save(output);

        List<ItemLike> AZURITE_SMELTABLES = List.of(ModItems.RAW_AZURITE, ModBlocks.AZURITE_ORE,
                ModBlocks.AZURITE_DEEPSLATE_ORE, ModBlocks.AZURITE_NETHER_ORE, ModBlocks.AZURITE_END_ORE);

        oreSmelting(AZURITE_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, ModItems.AZURITE.get(), 0.25f, 200, "azurite");
        oreBlasting(AZURITE_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.MISC, ModItems.AZURITE.get(), 0.25f, 100, "azurite");

        stairBuilder(ModBlocks.AZURITE_STAIRS.get(), Ingredient.of(ModBlocks.AZURITE_BLOCK))
                .unlockedBy(getHasName(ModBlocks.AZURITE_BLOCK.get()), has(ModBlocks.AZURITE_BLOCK))
                .group("azurite").save(output);
        slab(RecipeCategory.BUILDING_BLOCKS, ModBlocks.AZURITE_SLAB.get(), ModBlocks.AZURITE_BLOCK.get());

        buttonBuilder(ModBlocks.AZURITE_BUTTON.get(), Ingredient.of(ModItems.AZURITE.get()))
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite").save(output);
        pressurePlate(ModBlocks.AZURITE_PRESSURE_PLATE.get(), ModItems.AZURITE.get());

        fenceBuilder(ModBlocks.AZURITE_FENCE.get(), Ingredient.of(ModItems.AZURITE.get()))
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite").save(output);
        fenceGateBuilder(ModBlocks.AZURITE_FENCE_GATE.get(), Ingredient.of(ModItems.AZURITE.get()))
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite").save(output);
        wall(RecipeCategory.BUILDING_BLOCKS, ModBlocks.AZURITE_WALL.get(), ModBlocks.AZURITE_BLOCK.get());

        doorBuilder(ModBlocks.AZURITE_DOOR.get(), Ingredient.of(ModItems.AZURITE.get()))
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite").save(output);
        trapdoorBuilder(ModBlocks.AZURITE_TRAPDOOR.get(), Ingredient.of(ModItems.AZURITE.get()))
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite").save(output);

        shaped(RecipeCategory.COMBAT, ModItems.AZURITE_SWORD.get())
                .pattern("A")
                .pattern("A")
                .pattern("S")
                .define('A', ModItems.AZURITE.get())
                .define('S', Items.STICK)
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.AZURITE_PICKAXE.get())
                .pattern("AAA")
                .pattern(" S ")
                .pattern(" S ")
                .define('A', ModItems.AZURITE.get())
                .define('S', Items.STICK)
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.AZURITE_SHOVEL.get())
                .pattern("A")
                .pattern("S")
                .pattern("S")
                .define('A', ModItems.AZURITE.get())
                .define('S', Items.STICK)
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.AZURITE_AXE.get())
                .pattern("AA")
                .pattern("SA")
                .pattern("S ")
                .define('A', ModItems.AZURITE.get())
                .define('S', Items.STICK)
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.AZURITE_HOE.get())
                .pattern("AA")
                .pattern("S ")
                .pattern("S ")
                .define('A', ModItems.AZURITE.get())
                .define('S', Items.STICK)
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.AZURITE_SPEAR.get())
                .pattern("  A")
                .pattern(" S ")
                .pattern("S  ")
                .define('A', ModItems.AZURITE.get())
                .define('S', Items.STICK)
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.AZURITE_HELMET.get())
                .pattern("AAA")
                .pattern("A A")
                .define('A', ModItems.AZURITE.get())
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.AZURITE_CHESTPLATE.get())
                .pattern("A A")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', ModItems.AZURITE.get())
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.AZURITE_LEGGINGS.get())
                .pattern("AAA")
                .pattern("A A")
                .pattern("A A")
                .define('A', ModItems.AZURITE.get())
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite")
                .save(output);

        shaped(RecipeCategory.COMBAT, ModItems.AZURITE_BOOTS.get())
                .pattern("A A")
                .pattern("A A")
                .define('A', ModItems.AZURITE.get())
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("azurite")
                .save(output);

        CrystallizerRecipeBuilder.crystallizerRecipe(RecipeCategory.MISC, Ingredient.of(Items.STICK), Items.END_ROD, 2)
                .energyCost(350)
                .unlockedBy(getHasName(Items.STICK), has(Items.STICK))
                .save(output, "firstmod:end_rod_from_crystallizing");

        CrystallizerRecipeBuilder.crystallizerRecipe(RecipeCategory.MISC, Ingredient.of(Blocks.DIRT), Items.NETHER_STAR)
                .energyCost(500)
                .unlockedBy(getHasName(Blocks.DIRT), has(Blocks.DIRT))
                .save(output, "firstmod:nether_star_from_crystallizing");
        CrystallizerRecipeBuilder.crystallizerRecipe(RecipeCategory.MISC, Ingredient.of(ModItems.RAW_AZURITE), ModItems.AZURITE, 3)
                .unlockedBy(getHasName(ModItems.RAW_AZURITE), has(ModItems.RAW_AZURITE))
                .save(output, "firstmod:azurite_from_crystallizing");

        CrystallizerRecipeBuilder.crystallizerRecipe(RecipeCategory.MISC, Ingredient.of(Items.REDSTONE), ModItems.DATA_TABLET)
                .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                .save(output, "firstmod:datatablet_from_crystallizing");

        woodFromLogs(ModBlocks.DRIFTWOOD_WOOD, ModBlocks.DRIFTWOOD_LOG);
        woodFromLogs(ModBlocks.STRIPPED_DRIFTWOOD_WOOD, ModBlocks.STRIPPED_DRIFTWOOD_LOG);
        planksFromLog(ModBlocks.DRIFTWOOD_PLANKS, ModTags.Items.DRIFTWOOD_LOGS, 4);

        /* ENERGY MATRIX */
        shaped(RecipeCategory.MISC, ModBlocks.MATRIX_CASING.get(), 4)
                .pattern("IAI")
                .pattern("A A")
                .pattern("IAI")
                .define('I', Items.IRON_INGOT)
                .define('A', ModItems.AZURITE.get())
                .unlockedBy(getHasName(ModItems.AZURITE.get()), has(ModItems.AZURITE))
                .group("energy_matrix")
                .save(output);

        shaped(RecipeCategory.MISC, ModBlocks.MATRIX_GLASS.get(), 4)
                .pattern(" C ")
                .pattern("CGC")
                .pattern(" C ")
                .define('C', ModBlocks.MATRIX_CASING.get())
                .define('G', Items.GLASS)
                .unlockedBy(getHasName(ModBlocks.MATRIX_CASING.get()), has(ModBlocks.MATRIX_CASING))
                .group("energy_matrix")
                .save(output);

        shaped(RecipeCategory.MISC, ModBlocks.MATRIX_CONTROLLER.get())
                .pattern("CRC")
                .pattern("AGA")
                .pattern("CRC")
                .define('C', ModBlocks.MATRIX_CASING.get())
                .define('R', Items.REDSTONE)
                .define('A', ModItems.AZURITE.get())
                .define('G', Items.COMPARATOR)
                .unlockedBy(getHasName(ModBlocks.MATRIX_CASING.get()), has(ModBlocks.MATRIX_CASING))
                .group("energy_matrix")
                .save(output);

        shaped(RecipeCategory.MISC, ModBlocks.MATRIX_PORT.get(), 2)
                .pattern(" C ")
                .pattern("EAE")
                .pattern(" C ")
                .define('C', ModBlocks.MATRIX_CASING.get())
                .define('E', ModBlocks.ENERGY_CABLE.get())
                .define('A', ModItems.AZURITE.get())
                .unlockedBy(getHasName(ModBlocks.MATRIX_CASING.get()), has(ModBlocks.MATRIX_CASING))
                .group("energy_matrix")
                .save(output);

        shaped(RecipeCategory.MISC, ModBlocks.MATRIX_ENERGY_CELL.get())
                .pattern("ARA")
                .pattern("RBR")
                .pattern("ARA")
                .define('A', ModItems.AZURITE.get())
                .define('R', Items.REDSTONE_BLOCK)
                .define('B', ModBlocks.AZURITE_BLOCK.get())
                .unlockedBy(getHasName(ModBlocks.MATRIX_CASING.get()), has(ModBlocks.MATRIX_CASING))
                .group("energy_matrix")
                .save(output);

        shaped(RecipeCategory.MISC, ModBlocks.MATRIX_ENERGY_PROVIDER.get())
                .pattern("GEG")
                .pattern("ECE")
                .pattern("GEG")
                .define('G', Items.GOLD_INGOT)
                .define('E', ModBlocks.ENERGY_CABLE.get())
                .define('C', ModBlocks.MATRIX_CASING.get())
                .unlockedBy(getHasName(ModBlocks.MATRIX_CASING.get()), has(ModBlocks.MATRIX_CASING))
                .group("energy_matrix")
                .save(output);

    }

    @Override
    protected <T extends AbstractCookingRecipe> void oreCooking(AbstractCookingRecipe.Factory<T> factory, List<ItemLike> smeltables,
                                                                RecipeCategory craftingCategory, CookingBookCategory cookingCategory, ItemLike result,
                                                                float experience, int cookingTime, String group, String fromDesc) {
        for(ItemLike itemlike : smeltables) {
            SimpleCookingRecipeBuilder.generic(Ingredient.of(itemlike), craftingCategory, cookingCategory, result, experience, cookingTime, factory).group(group).unlockedBy(getHasName(itemlike), has(itemlike))
                    .save(output, FirstMod.MOD_ID + ":" + getItemName(result) + fromDesc + "_" + getItemName(itemlike));
        }
    }
}