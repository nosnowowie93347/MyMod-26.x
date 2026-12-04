package net.princesssj.firstmod.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.data.ItemTagsProvider;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.item.ModItems;
import net.princesssj.firstmod.tags.ModTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, FirstMod.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(ModTags.Items.TRANSFORMABLE_ITEMS)
                .add(Items.IRON_INGOT)
                .add(Items.REDSTONE)
                .add(Items.COPPER_INGOT)
                .add(ModItems.AZURITE.get());

        tag(ModTags.Items.DRIFTWOOD_LOGS)
                .add(ModBlocks.DRIFTWOOD_LOG.get().asItem())
                .add(ModBlocks.DRIFTWOOD_WOOD.get().asItem())
                .add(ModBlocks.STRIPPED_DRIFTWOOD_LOG.get().asItem())
                .add(ModBlocks.STRIPPED_DRIFTWOOD_WOOD.get().asItem());

        tag(ItemTags.LOGS_THAT_BURN)
                .addTag(ModTags.Items.DRIFTWOOD_LOGS);

        tag(ModTags.Items.AZURITE_REPAIRABLE)
                .add(ModItems.AZURITE.get());

        tag(ItemTags.SWORDS).add(ModItems.AZURITE_SWORD.get());
        tag(ItemTags.PICKAXES).add(ModItems.AZURITE_PICKAXE.get());
        tag(ItemTags.SHOVELS).add(ModItems.AZURITE_SHOVEL.get());
        tag(ItemTags.AXES).add(ModItems.AZURITE_AXE.get());
        tag(ItemTags.HOES).add(ModItems.AZURITE_HOE.get());
        tag(ItemTags.SPEARS).add(ModItems.AZURITE_SPEAR.get());

        tag(ItemTags.HEAD_ARMOR).add(ModItems.AZURITE_HELMET.get());
        tag(ItemTags.CHEST_ARMOR).add(ModItems.AZURITE_CHESTPLATE.get());
        tag(ItemTags.LEG_ARMOR).add(ModItems.AZURITE_LEGGINGS.get());
        tag(ItemTags.FOOT_ARMOR).add(ModItems.AZURITE_BOOTS.get());

        tag(ItemTags.BOW_ENCHANTABLE).add(ModItems.AZURITE_BOW.get());

        tag(ItemTags.CREEPER_DROP_MUSIC_DISCS).add(ModItems.BAR_BRAWL_MUSIC_DISC.get());


    }
}