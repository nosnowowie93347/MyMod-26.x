package net.princesssj.firstmod.datagen;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.criterion.LocationPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.princesssj.firstmod.FirstMod;
import net.princesssj.firstmod.block.ModBlocks;
import net.princesssj.firstmod.item.ModItems;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import static net.minecraft.advancements.criterion.ItemUsedOnLocationTrigger.TriggerInstance.placedBlock;

public class ModAdvancements extends AdvancementProvider {
    public ModAdvancements(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, List.of(new FirstModAdvancements()));
    }

    public static class FirstModAdvancements implements AdvancementSubProvider {
        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> output) {
            var items = registries.lookupOrThrow(Registries.ITEM);

            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            ModItems.AZURITE,
                            Component.translatable("advancements.firstmod.root.title"),
                            Component.translatable("advancements.firstmod.root.description"),
                            Identifier.withDefaultNamespace("gui/advancements/backgrounds/adventure"),
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("has_azurite", InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items, ModItems.AZURITE.asItem())))
                    .save(output, Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "firstmod/root"));

            AdvancementHolder plantSeed = Advancement.Builder.advancement()
                    .parent(root)
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .addCriterion("onion", placedBlock(ModBlocks.ONION_CROP.get()))
                    .display(
                            ModItems.ONION,
                            Component.translatable("advancements.firstmod.plant_custom.title"),
                            Component.translatable("advancements.firstmod.plant_custom.description"),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .save(output, Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "firstmod/plant_seed"));

            AdvancementHolder metalDetector = Advancement.Builder.advancement()
                    .parent(plantSeed)
                    .display(
                            ModItems.METAL_DETECTOR,
                            Component.translatable("advancements.firstmod.metal_detector.title"),
                            Component.translatable("advancements.firstmod.metal_detector.description"),
                            null,
                            AdvancementType.TASK,
                            true,
                            true,
                            false
                    )
                    .addCriterion("metal_detector", ItemUsedOnLocationTrigger.TriggerInstance.itemUsedOnBlock(LocationPredicate.Builder.location().setCanSeeSky(true),
                            ItemPredicate.Builder.item().of(items, ModItems.METAL_DETECTOR.asItem())))
                    .save(output, Identifier.fromNamespaceAndPath(FirstMod.MOD_ID, "firstmod/metal_detector"));

        }
    }
}