package net.princesssj.firstmod.datagen;

import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.block.custom.OnionCropBlock;
import net.princesssj.firstmod.item.ModItems;

import java.util.Set;

public class ModBlockLootTableProvider extends BlockLootSubProvider {
    public ModBlockLootTableProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.AZURITE_BLOCK.get());
        dropSelf(ModBlocks.RAW_AZURITE_BLOCK.get());

        add(ModBlocks.AZURITE_ORE.get(),
                createOreDrop(ModBlocks.AZURITE_ORE.get(), ModItems.RAW_AZURITE.get()));
        add(ModBlocks.AZURITE_DEEPSLATE_ORE.get(),
                createOreDrop(ModBlocks.AZURITE_DEEPSLATE_ORE.get(), ModItems.RAW_AZURITE.get()));

        add(ModBlocks.AZURITE_NETHER_ORE.get(),
                createMultipleOreDrops(ModBlocks.AZURITE_NETHER_ORE.get(), ModItems.RAW_AZURITE.get(), 4, 7));
        add(ModBlocks.AZURITE_END_ORE.get(),
                createMultipleOreDrops(ModBlocks.AZURITE_END_ORE.get(), ModItems.RAW_AZURITE.get(), 5, 9));

        dropSelf(ModBlocks.MAGIC_BLOCK.get());
        dropSelf(ModBlocks.AZURITE_STAIRS.get());
        add(ModBlocks.AZURITE_SLAB.get(), this::createSlabItemTable);

        dropSelf(ModBlocks.AZURITE_PRESSURE_PLATE.get());
        dropSelf(ModBlocks.AZURITE_BUTTON.get());
        dropSelf(ModBlocks.AZURITE_FENCE.get());
        dropSelf(ModBlocks.AZURITE_FENCE_GATE.get());
        dropSelf(ModBlocks.AZURITE_WALL.get());
        dropSelf(ModBlocks.AZURITE_TRAPDOOR.get());

        add(ModBlocks.AZURITE_DOOR.get(), this::createDoorTable);

        dropSelf(ModBlocks.AZURITE_LAMP.get());
        dropSelf(ModBlocks.CRYSTALLIZER.get());
        dropSelf(ModBlocks.CREATIVE_ENERGY_SOURCE.get());
        dropSelf(ModBlocks.COAL_GENERATOR.get());
        dropSelf(ModBlocks.ENERGY_CABLE.get());

        add(ModBlocks.ONION_CROP.get(), createCropDrops(ModBlocks.ONION_CROP.get(),
                ModItems.ONION.get(), ModItems.ONION_SEEDS.get(), LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.ONION_CROP.get())
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(OnionCropBlock.AGE, 3))));

        dropSelf(ModBlocks.DRIFTWOOD_LOG.get());
        dropSelf(ModBlocks.DRIFTWOOD_WOOD.get());
        dropSelf(ModBlocks.STRIPPED_DRIFTWOOD_LOG.get());
        dropSelf(ModBlocks.STRIPPED_DRIFTWOOD_WOOD.get());
        dropSelf(ModBlocks.DRIFTWOOD_PLANKS.get());
        dropSelf(ModBlocks.DRIFTWOOD_SAPLING.get());

        add(ModBlocks.DRIFTWOOD_LEAVES.get(), block -> createLeavesDrops(block, ModBlocks.DRIFTWOOD_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        add(ModBlocks.POTTED_DRIFTWOOD_SAPLING.get(), createPotFlowerItemTable(ModBlocks.DRIFTWOOD_SAPLING));

        dropSelf(ModBlocks.KAUPEN_PORTAL.get());

        dropSelf(ModBlocks.MATRIX_CASING.get());
        dropSelf(ModBlocks.MATRIX_GLASS.get());
        dropSelf(ModBlocks.MATRIX_CONTROLLER.get());
        dropSelf(ModBlocks.MATRIX_PORT.get());
        dropSelf(ModBlocks.MATRIX_ENERGY_CELL.get());
        dropSelf(ModBlocks.MATRIX_ENERGY_PROVIDER.get());

        dropSelf(ModBlocks.COLLIDER_CASING.get());
        dropSelf(ModBlocks.COLLIDER_GLASS.get());
        dropSelf(ModBlocks.MAGNETIC_COIL.get());
        dropSelf(ModBlocks.SINGULARITY_CORE.get());
        dropSelf(ModBlocks.COLLIDER_CONTROLLER.get());
        dropSelf(ModBlocks.COLLIDER_POWER_PORT.get());
        dropSelf(ModBlocks.COLLIDER_ITEM_PORT.get());


    }

    protected LootTable.Builder createMultipleOreDrops(Block block, Item item, float minDrops, float maxDrops) {
        HolderLookup.RegistryLookup<Enchantment> enchantments = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(block, this.applyExplosionDecay(block,
                LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(minDrops, maxDrops)))
                        .apply(ApplyBonusCount.addOreBonusCount(enchantments.getOrThrow(Enchantments.FORTUNE)))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}