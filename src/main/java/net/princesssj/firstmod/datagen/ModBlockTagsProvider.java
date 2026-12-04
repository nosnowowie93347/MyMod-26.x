package net.princesssj.firstmod.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.tags.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, FirstMod.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.AZURITE_BLOCK.get())
                .add(ModBlocks.RAW_AZURITE_BLOCK.get())
                .add(ModBlocks.AZURITE_ORE.get())
                .add(ModBlocks.AZURITE_DEEPSLATE_ORE.get())
                .add(ModBlocks.AZURITE_NETHER_ORE.get())
                .add(ModBlocks.AZURITE_END_ORE.get())
                .add(ModBlocks.MAGIC_BLOCK.get())
                .add(ModBlocks.AZURITE_STAIRS.get())
                .add(ModBlocks.AZURITE_SLAB.get())
                .add(ModBlocks.AZURITE_PRESSURE_PLATE.get())
                .add(ModBlocks.AZURITE_BUTTON.get())
                .add(ModBlocks.AZURITE_LAMP.get())
                .add(ModBlocks.CRYSTALLIZER.get())
                .add(ModBlocks.COAL_GENERATOR.get())
                .add(ModBlocks.ENERGY_CABLE.get())
                .add(ModBlocks.CREATIVE_ENERGY_SOURCE.get())
                .add(ModBlocks.COLLIDER_CASING.get())
                .add(ModBlocks.COLLIDER_GLASS.get())
                .add(ModBlocks.MAGNETIC_COIL.get())
                .add(ModBlocks.SINGULARITY_CORE.get())
                .add(ModBlocks.COLLIDER_CONTROLLER.get())
                .add(ModBlocks.COLLIDER_POWER_PORT.get())
                .add(ModBlocks.COLLIDER_ITEM_PORT.get())
                .add(ModBlocks.MATRIX_CASING.get())
                .add(ModBlocks.MATRIX_GLASS.get())
                .add(ModBlocks.MATRIX_CONTROLLER.get())
                .add(ModBlocks.MATRIX_PORT.get())
                .add(ModBlocks.MATRIX_ENERGY_CELL.get())
                .add(ModBlocks.MATRIX_ENERGY_PROVIDER.get());

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.AZURITE_BLOCK.get())
                .add(ModBlocks.AZURITE_DOOR.get())
                .add(ModBlocks.AZURITE_TRAPDOOR.get())
                .add(ModBlocks.DRIFTWOOD_LOG.get())
                .add(ModBlocks.DRIFTWOOD_WOOD.get());

        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.AZURITE_DEEPSLATE_ORE.get())
                .add(ModBlocks.MATRIX_CASING.get())
                .add(ModBlocks.MATRIX_GLASS.get())
                .add(ModBlocks.MATRIX_CONTROLLER.get())
                .add(ModBlocks.MATRIX_PORT.get())
                .add(ModBlocks.MATRIX_ENERGY_CELL.get())
                .add(ModBlocks.MATRIX_ENERGY_PROVIDER.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(ModBlocks.AZURITE_NETHER_ORE.get());
        tag(Tags.Blocks.NEEDS_NETHERITE_TOOL)
                .add(ModBlocks.AZURITE_END_ORE.get());

        tag(ModTags.Blocks.METAL_DETECTABLES)
                .addTag(Tags.Blocks.ORES);

        tag(BlockTags.STAIRS)
                .add(ModBlocks.AZURITE_STAIRS.get());
        tag(BlockTags.SLABS)
                .add(ModBlocks.AZURITE_SLAB.get());
        tag(BlockTags.PRESSURE_PLATES)
                .add(ModBlocks.AZURITE_PRESSURE_PLATE.get());
        tag(BlockTags.BUTTONS)
                .add(ModBlocks.AZURITE_BUTTON.get());

        tag(BlockTags.FENCES).add(ModBlocks.AZURITE_FENCE.get());
        tag(BlockTags.FENCE_GATES).add(ModBlocks.AZURITE_FENCE_GATE.get());
        tag(BlockTags.WALLS).add(ModBlocks.AZURITE_WALL.get());

        tag(BlockTags.DOORS).add(ModBlocks.AZURITE_DOOR.get());
        tag(BlockTags.TRAPDOORS).add(ModBlocks.AZURITE_TRAPDOOR.get());

        tag(ModTags.Blocks.NEEDS_AZURITE_TOOL)
                .add(ModBlocks.MAGIC_BLOCK.get())
                .addTag(BlockTags.NEEDS_IRON_TOOL);

        tag(ModTags.Blocks.INCORRECT_FOR_AZURITE_TOOL)
                .addTag(BlockTags.INCORRECT_FOR_IRON_TOOL)
                .remove(ModTags.Blocks.NEEDS_AZURITE_TOOL);

        tag(BlockTags.CROPS)
                .add(ModBlocks.ONION_CROP.get());

        tag(BlockTags.LEAVES)
                .add(ModBlocks.DRIFTWOOD_LEAVES.get());
        tag(BlockTags.PLANKS)
                .add(ModBlocks.DRIFTWOOD_PLANKS.get());
        tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.DRIFTWOOD_LOG.get())
                .add(ModBlocks.DRIFTWOOD_WOOD.get())
                .add(ModBlocks.STRIPPED_DRIFTWOOD_LOG.get())
                .add(ModBlocks.STRIPPED_DRIFTWOOD_WOOD.get());

        tag(BlockTags.FLOWER_POTS)
                .add(ModBlocks.POTTED_DRIFTWOOD_SAPLING.get());
    }
}